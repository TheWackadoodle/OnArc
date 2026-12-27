# 🗺️ OnArc Scope Map: everything left to build

**📍 Status (2026-12-26)**
- ✅ Done: project skeleton, Phase 1 (weekdays), Phase 2 (dates), Phase 3 (default Dial + tray), Phase 4 (time engine) and Phase 7 (settings). The Room database is at v7.
- ⬜ To do: Phase 5 (transitions), Phase 6 (JSON), then Phase 8 and below
- ⚠️ Loose end: `AppInfo` has placeholder text *(Step 7.4)*

**Legend for each step**
- 🎯 **Goal**: what it's for, in plain words
- 🔍 **Discover**: facts, shapes and pointers to find it yourself
- ✅ **Check**: how you know it's right
- 🌐 **Google**: what to look up

**Phases**
1. Weekday assignments
2. Date assignments
3. Default Dial + tray presets
4. Time engine
5. Transitions *(done / skipped / extended)*
6. JSON
7. Settings
8. Flutter + Pigeon setup
9. Ugly test screen
10. The dial + screens
11. Nudges *(after the first draft)*
12. Polish
13. Watch *(Kotlin)*
14. Manual checks
15. Release
16. *(Optional)* CI

> 🧪 **Tests are the assistant's job** (on hold for now). They aren't in this map. The assistant writes them as each phase lands, and you just run them.

---
---

# Phase 1 · 📅 Weekday Assignments

**📍 Status:** Steps 1.1–1.8 ✅

**The rule (README):** each weekday has a Dial assigned. A Dial can sit on 0–7 weekdays. Deleting an assigned Dial warns the user; if confirmed, `ForeignKey.SET_NULL` keeps the weekday row with `dialId = null` until reassigned.

**New files, all in `data/`:** `WeekdayEntity.java` · `WeekdayDao.java` · `WeekdayRep.java` *(all 3 done)*

**On disk now**
- `WeekdayEntity`: `weekdays` table, manual `int weekdayId` primary key, boxed `Long dialId`, `@ForeignKey` to `DialEntity` (`SET_NULL`), `@Index` on `dialId`, empty constructor, and all 4 getters/setters.
- `WeekdayDao`: `@Dao` interface with `@Insert`, `@Update`, `getWeekdayById(int)`, `getAllWeekdays()`, `getWeekdaysByDialId(Long)`, `getWeekdayByIdSync(int)` and `updateUnassignedWeekdays(Long)` *(nothing calls that last one yet)*.
- `WeekdayRep`: background executor writes (`insert`, `update`) and `LiveData` read passthroughs.
- `OnArcDatabase`: `WeekdayEntity.class` registered, `weekdayDao()` declared, and the 7 starting rows filled in on first launch.
- `DialRep`: `SQLiteConstraintException` caught in `insert()` and reported as `false` via `InsertCallback`.
- `ArcRep`: the same exception is caught in `insert()` and `update()` and reported as `DB_FOREIGN_KEY_FAILED`.

---

## Step 1.1: Make `WeekdayEntity` ✅

**🎯 Goal**
A table called `weekdays` with one row per weekday. Each row says which Dial that day uses.

**🔍 Discover**
- **Start by copying the shape of `DialEntity.java`:** the `@Entity` line, the fields, the empty constructor, then the getters and setters.
- **It only needs 2 fields:**
  - `[the weekday]`, the **primary key**
  - `[the Dial it uses]`, the same name and type as `dialId` in `ArcEntity`
- **Facts to apply:**
  - Store the weekday as an `int` from **1 to 7**. It's the same numbering `java.time.DayOfWeek` uses, where **1 = Monday** and **7 = Sunday**.
  - Room **doesn't** generate this key. You pick it (1–7), so the `@PrimaryKey` line is different from `DialEntity`'s.
- **Spot the difference:** look at `@PrimaryKey(autoGenerate = true)` in `DialEntity`. When *you* choose the ID, one part of that line goes away.

**✅ Check**
It builds, and the class has 2 fields, an empty constructor and 4 getters/setters.

**🌐 Google**
- `Room PrimaryKey without autoGenerate`
- `java.time.DayOfWeek getValue`
- `Room entity empty constructor`

---

## Step 1.2: Link it to `dials` ✅

**🎯 Goal**
A weekday's `dialId` has to point at a Dial that really exists.

**🔍 Discover**
- **This is the same `@ForeignKey` you wrote in `ArcEntity`.** Copy that shape over: parent class, parent column, child column, delete rule.
- **The delete rule is the one thing that changes.** A weekday can **never** be left without a Dial. Pick the option that matches that:

  | Option | What happens to the Monday row when Monday's Dial gets deleted |
  |---|---|
  | `CASCADE` | The Monday row is deleted, so Monday has no Dial |
  | `SET_NULL` | Monday's `dialId` becomes empty *(and a `long` can't even be empty)* |
  | `RESTRICT` | The database refuses to delete that Dial |
  | `NO_ACTION` | Nothing checks it, so it's left pointing at a Dial that's gone |

**✅ Check**
Your choice keeps every weekday holding a real Dial, no matter what gets deleted.

**🌐 Google**
- `SQLite ON DELETE RESTRICT`
- `RESTRICT vs NO_ACTION SQLite`

---

## Step 1.3: Index `dialId` ✅

**🎯 Goal**
The same reason as on `arcs`: any foreign key column needs an index.

**🔍 Discover**
- **Copy your `indices = { ... }` block from `ArcEntity`.** It's the same column name.

**✅ Check**
The build gives no Room warning about `dialId`.

**🌐 Google**
- `Room index foreign key column`

---

## Step 1.4: Register it in the database ✅

**🎯 Goal**
Room only knows about tables that are listed in `OnArcDatabase`.

**🔍 Discover**
- **3 changes, all in `OnArcDatabase.java`:**
  - `entities = { ... }`: add the new class next to the other two
  - `version`: it goes up by one
  - **Under `dialDao()`:** add a matching line for the new DAO *(this goes red until Step 1.5 exists)*
- **Spot the difference:** `arcDao()` and `dialDao()` are the pattern. Your new line matches them.

**✅ Check**
After Step 1.5 it builds, and the app launches with no schema or version crash.

**🌐 Google**
- `Room @Database entities multiple`
- `Room abstract dao method`

---

## Step 1.5: Write `WeekdayDao` ✅

**🎯 Goal**
The list of things you can ask the `weekdays` table for, or tell it to do.

**🔍 Discover**
- **Copy the shape of `DialDao.java`:** `@Dao`, `public interface`, then the methods.
- **It needs 3 methods, plus 1 optional:**

  | Method | Annotation | Returns |
  |---|---|---|
  | Put a row in *(for the 7 starting rows)* | `@Insert` | nothing |
  | Change which Dial a weekday uses | `@Update` **or** a `@Query` with `UPDATE` | nothing |
  | Get the row for one weekday | `@Query` with `SELECT` | `LiveData<...>` |
  | *(Optional)* Get all 7 rows, for the week strip | `@Query` with `SELECT` | `LiveData<List<...>>` |

- **Fact:** `getDialById` in `DialDao` already does "find one row by its ID." Your weekday lookup is the same idea. Only the table and the column name change.

**✅ Check**
It builds, and every `@Query` uses the table name from Step 1.1.

**🌐 Google**
- `Room @Query UPDATE`
- `Room @Update vs @Query update`
- `Room LiveData query`

---

## Step 1.6: Write `WeekdayRep` ✅

**🎯 Goal**
The UI talks to the Rep and never to the DAO directly. That's the same rule as `DialRep`.

**🔍 Discover**
- **Copy the skeleton of `DialRep.java`:**
  - the `executor` field
  - the DAO field
  - the constructor that grabs the DAO from `OnArcDatabase`
- **Reads** *(LiveData)* return straight from the DAO, like `getDialById`.
- **Writes** *(insert, assign)* go inside `executor.execute(() -> ...)`, like `update`.
- **Spot the difference:** `DialRep.insert` counts the Dials and uses `InsertCallback`, because of the 99 limit. Weekdays are always exactly 7 rows, so leave the limit check and the callback **out**.

**✅ Check**
It builds, and no method on it calls the DAO outside the executor *(LiveData reads are the exception)*.

**🌐 Google**
- `Android repository pattern Room Java`
- `ExecutorService execute lambda`

---

## Step 1.7: Catch database refusals in the Reps ✅

**🎯 Goal**
Two refusals would currently **crash** the app:
- deleting a Dial that's on a weekday *(the Step 1.2 delete rule says no)*
- saving an arc whose `dialId` doesn't exist *(the arc foreign key says no)*

**🔍 Discover**
- **Fact:** when the database refuses, it **throws** a `SQLiteConstraintException`. Uncaught, that crashes the app.
- **Lines to change:**
  - `delete` at the bottom of `DialRep.java`
  - the `arcDao.insert(arc)` line inside `ArcRep.insert`
- **The shape:**
  ```
  [try] the database call
  [catch] the constraint exception → tell the caller "didn't happen"
  ```
- **For "tell the caller":** `InsertCallback` already does "report back true or false."
  - `ArcRep.insert` already has one, so send `false` from the catch.
  - `DialRep.delete` needs its own callback for deleting, built the same way.

**✅ Check**
Deleting a Dial that's on a weekday gives you `false` back, and the app keeps running.

**🌐 Google**
- `Java try catch exception`
- `SQLiteConstraintException Room`
- `Java callback interface`

---

## Step 1.8: Fill in the 7 starting rows ✅

**🎯 Goal**
On first launch, all 7 weekdays point at the default Dial.

**On disk now**
Done together with **Step 3.3**, in the `onCreate` callback in `OnArcDatabase`.

**🌐 Google** *(for later)*
- `Room prepopulate database callback`
- `RoomDatabase.Callback onCreate`

---

## 🧰 Toolbox: Phase 1

### Concepts

**The table**
- Entity
- Primary key
- Manual primary key (no autoGenerate)
- Fields / getters / setters
- Empty constructor

**The link**
- Foreign key
- Parent table / child table
- `RESTRICT` · `CASCADE` · `SET_NULL` · `NO_ACTION`
- Database index

**Weekdays**
- `DayOfWeek`
- `getValue()` / `DayOfWeek.of()`
- ISO weekday numbering

**Talking to the table**
- DAO
- Interface
- `@Insert` · `@Update` · `@Query`
- SQL `SELECT` · `UPDATE` · `WHERE`
- LiveData

**Rep layer**
- Repository pattern
- `ExecutorService`
- Background thread
- Lambda `() ->`

**Errors**
- Exceptions
- `try` / `catch`
- Constraint violation
- Callback interface

### Imports

**Entity**
- `androidx.room.Entity`
- `androidx.room.PrimaryKey`
- `androidx.room.ForeignKey`
- `androidx.room.Index`
- `androidx.room.ColumnInfo`

**DAO**
- `androidx.room.Dao`
- `androidx.room.Insert`
- `androidx.room.Update`
- `androidx.room.Query`
- `androidx.room.OnConflictStrategy`
- `androidx.lifecycle.LiveData`
- `java.util.List`

**Rep**
- `android.content.Context`
- `java.util.concurrent.ExecutorService`
- `java.util.concurrent.Executors`

**Weekdays**
- `java.time.DayOfWeek`

**Errors**
- `android.database.sqlite.SQLiteConstraintException`

---
---

# Phase 2 · 📆 Date Assignments

**📍 Status:** Steps 2.1–2.7 ✅

**The rules (README):**
- A Dial can be assigned to a **specific date** ahead of time.
- A date assignment **always beats** that date's weekday Dial.
- The user gets **warned** before deleting or editing a Dial that's assigned to a date.
- One-off Dials **stay in the catalog** after their date passes.

**New files, all in `data/`:** `Converters.java` · `DateEntity.java` · `DateDao.java` · `DateRep.java`

**On disk now**
- `Converters`: `LocalDate` ↔ `Long` (epoch day), null-safe both ways, hooked up in `OnArcDatabase`.
- `DateEntity`: `dates` table, the date is the primary key, `CASCADE` on `dialId`, and an index.
- `DateDao`: insert (with `REPLACE`), delete, dates for a Dial, one date (LiveData and sync), and the count.
- `DateRep`: `hasDateAssignments` answers `true` / `false` on the main thread. `insert` reports back with `InsertCallbackOutcomes`.
- `OnArcDatabase`: `DateEntity.class` registered, `version = 7`.

---

## Step 2.1: Teach Room to store a date ✅

**🎯 Goal**
Room can store `int`, `long`, `String` and `boolean`, but **not** `LocalDate`. A converter translates between the two.

**🔍 Discover**
- **Fact:** `LocalDate` can turn into a `long` (the number of days since 1 Jan 1970) and back again. Look on `LocalDate` for a method with **"epoch day"** in its name, going both ways.
- **The shape of `Converters.java`:**
  ```
  [class Converters]
       [@TypeConverter]  LocalDate → long
       [@TypeConverter]  long → LocalDate
  ```
- **Hooking it up:** `OnArcDatabase` gets one extra annotation, on the line **above or below `@Database`**, that names `Converters.class`.
- **Null-safety fact:** if either side comes in as `null`, send `null` back out, so you need `Long` (capital L), not `long`.

**✅ Check**
It builds, and Room doesn't complain "cannot figure out how to save this field."

**🌐 Google**
- `Room TypeConverter LocalDate Java`
- `LocalDate toEpochDay ofEpochDay`
- `Room @TypeConverters database`

---

## Step 2.2: Make `DateEntity` ✅

**🎯 Goal**
A table called `dates` where each row is "this date uses this Dial."

**🔍 Discover**
- **Copy the shape of your `WeekdayEntity`.** It's almost the same thing:

  | | `WeekdayEntity` | `DateEntity` |
  |---|---|---|
  | Primary key | the weekday (`int`) | the date (`LocalDate`) |
  | Other field | `dialId` | `dialId` |
  | Who picks the key | you | you |

- **Fact:** one date can only have one Dial, so the date itself **is** the primary key. That stops two rows for 25 Dec.

**✅ Check**
It builds, using the converter from Step 2.1.

**🌐 Google**
- `Room entity LocalDate primary key`

---

## Step 2.3: Link it to `dials` + index ✅

**🎯 Goal**
Every date's `dialId` points at a real Dial, with a delete rule that matches the README.

**🔍 Discover**
- **Copy the `@ForeignKey` and `indices` blocks from `WeekdayEntity`.**
- **The delete rule is different again.** The README's flow is: warn the user, then they confirm, then the Dial is deleted. After that, the date falls back to its weekday Dial.

  | Option | After the user confirms and the Dial is deleted |
  |---|---|
  | `CASCADE` | The date row goes too, so that date falls back to its weekday Dial |
  | `RESTRICT` | The delete is refused, even though the user said yes |
  | `NO_ACTION` | The date row is left pointing at a Dial that's gone |

**✅ Check**
You can describe what happens to Christmas Day when its Dial gets deleted.

**🌐 Google**
- `foreign key cascade vs restrict when to use`

---

## Step 2.4: Register it in the database ✅

**🎯 Goal**
The same as Step 1.4, for the new table.

**🔍 Discover**
- The same 3 changes in `OnArcDatabase.java`: the entities list, the version, and a DAO method line.

**✅ Check**
The app launches with no schema or version crash.

**🌐 Google**
- `Room version bump new entity`

---

## Step 2.5: Write `DateDao` ✅

**🎯 Goal**
Everything the app needs to ask the `dates` table.

**🔍 Discover**

| Method | What it's for | Returns |
|---|---|---|
| Put a row in, **or replace it** if that date already has one | Assigning a Dial to a date | nothing |
| Delete the row for a date | "Use the weekday Dial again" | nothing |
| Get the row for one date | Which Dial a date gets *(Phase 4)* | `LiveData<...>` |
| Count the rows with this `dialId` | The README warning *(Step 2.7)* | `int` |
| *(Optional)* All rows from today onward | Showing upcoming special days | `LiveData<List<...>>` |

- **Fact:** `@Insert` can take an `onConflict` setting. One of its options turns "insert" into "insert, or replace whatever's there."
- **Fact:** `getArcCount` in `ArcDao` already does "count the rows where `dialId` matches." Copy its shape.

**✅ Check**
It builds, and assigning the same date twice leaves **one** row, not two.

**🌐 Google**
- `Room OnConflictStrategy REPLACE`
- `Room query count where`
- `Room query LocalDate greater than`

---

## Step 2.6: Write `DateRep` ✅

**🎯 Goal**
The same job as `WeekdayRep`, for dates.

**🔍 Discover**
- **Copy the skeleton of `WeekdayRep`.**
- Writes go in the executor, and reads return LiveData.
- Wrap the insert in the same `try` / `catch` as Step 1.7, because a date can be handed a `dialId` that doesn't exist.

**✅ Check**
It builds, and it has no DAO writes outside the executor.

**🌐 Google**
- `Android repository pattern Room Java`

---

## Step 2.7: The "this Dial is on a date" warning ✅

**🎯 Goal**
Before the user deletes or edits a Dial, the app finds out whether that Dial is assigned to any dates, so the UI can warn them.

**🔍 Discover**
- **It lives in a Rep** *(the rule is logic, and logic goes in Java)*. The UI only shows the warning.
- **It uses the count method from Step 2.5.**
- **Fact:** a count has to run on the executor, **off the main thread**, so the answer comes back through a callback, like `InsertCallback`.
- **Shape:**
  ```
  [method] hasDateAssignments(dialId, [callback])
       [on executor] count → [callback] true if count > 0
  ```

**✅ Check**
A Dial on 1 date reports `true`. A Dial on 0 dates reports `false`.

**🌐 Google**
- `Room cannot access database on the main thread`
- `Java callback interface boolean`

---

## 🧰 Toolbox: Phase 2

### Concepts

**Storing dates**
- Type converter
- Epoch day
- `LocalDate`
- Boxed types (`Long` vs `long`)
- Null handling

**The table**
- Natural primary key
- One-to-one per date
- Foreign key
- `CASCADE` · `RESTRICT` · `NO_ACTION`
- Index

**Talking to the table**
- `OnConflictStrategy`
- Upsert
- `COUNT(*)`
- SQL `>=` comparisons
- LiveData
- Callback interface

### Imports

**Converters**
- `androidx.room.TypeConverter`
- `androidx.room.TypeConverters`
- `java.time.LocalDate`

**Entity / DAO**
- `androidx.room.Entity`
- `androidx.room.PrimaryKey`
- `androidx.room.ForeignKey`
- `androidx.room.Index`
- `androidx.room.Dao`
- `androidx.room.Insert`
- `androidx.room.OnConflictStrategy`
- `androidx.room.Delete`
- `androidx.room.Query`
- `androidx.room.Upsert`
- `androidx.lifecycle.LiveData`

**Errors**
- `android.database.sqlite.SQLiteConstraintException`

---
---

# Phase 3 · 🎁 Default Dial + Tray Presets

**📍 Status:** Steps 3.1–3.4 ✅

**The rules (README):**
- The app ships with **one default Dial** (`isDefault = true`).
- The Dial editor has a **tray of 8 default arcs**, each with a preset colour and emoji, **1 hour** long.
- Tray arcs are **presets, not stored arcs**. Placing one creates a brand-new arc.

**New files, in `engine/`:** `TrayPreset.java` · `TrayPresets.java`

**On disk now**
- `TrayPreset`: 4 `final` fields, getters only, plus `createArcEntity(preset, dialId, startMinute)`.
- `TrayPresets`: Sleep, Gym, Chores, Work, Commute, Shopping, Relationship and Food, all 60 minutes.
- `OnArcDatabase`: on first launch, inserts a Dial named "Default" (`isDefault = true`), then 7 weekday rows that point at it.

---

## Step 3.1: Make `TrayPreset` ✅

**🎯 Goal**
A tiny class that holds **one** tray arc's look: name, emoji, colour, length.

**🔍 Discover**
- **This is NOT an entity.** No `@Entity` and no Room. It's a plain Java class.
- **It needs 4 fields:** `[name]` · `[emoji]` · `[colour]` · `[length in minutes]`
- **Fact:** a preset never changes once it's made, so the fields can be `final`, set once in the constructor, with **getters only**.
- **Match the types to `ArcEntity`:** look at how `ArcEntity` stores `name`, `emoji` and `color`, and use the same types.

**✅ Check**
It builds. You can make one with `new`, but you can't change it afterwards.

**🌐 Google**
- `Java final fields constructor`
- `Java immutable class`
- `Android color int ARGB`

---

## Step 3.2: Make the list of 8 ✅

**🎯 Goal**
One place in the code that holds the 8 presets in order.

**🔍 Discover**
- **Shape of `TrayPresets.java`:**
  ```
  [class TrayPresets]
       [a constant list of 8 TrayPreset]
       [a method that returns that list, unchangeable]
  ```
- **Fact:** "constant" in Java is `static final`.
- **Fact:** `List.of(...)` makes a list that **can't** be changed. Android's build tools make it work on your minSdk 26.
- **The 8 names, emoji and colours are your call.** Keep in mind README Polish: a calm palette, with enough contrast between neighbours.

**✅ Check**
Calling the method gives you 8 presets, and trying to add a 9th throws an error.

**🌐 Google**
- `Java static final List`
- `Java List.of immutable`
- `Java constants class`

---

## Step 3.3: Create the default Dial on first launch ✅

**🎯 Goal**
The very first time the database is created, it saves the default Dial and then fills in the 7 weekday rows *(this unblocks Step 1.8)*.

**🔍 Discover**
- **Fact:** `Room.databaseBuilder(...)` in `OnArcDatabase` can take a **callback** with an `onCreate` method. It runs **once**, the first time the database file is made.
- **Where it goes:** in the builder chain in `getInstance`, next to `.fallbackToDestructiveMigration(true)`.
- **Order matters, because of your foreign keys:**
  1. Insert the default Dial
  2. Get its new `dialId` back
  3. Insert 7 weekday rows using that ID
- **Fact:** an `@Insert` method can **return a `long`**, which is the new row's ID. Change `DialDao.insert` to use that.
- **Fact:** `onCreate` runs on a database thread, but use the executor for the DAO calls anyway, the same as the Reps.
- **Testing fact:** `onCreate` only runs on a **fresh** database. Uninstall the app from the emulator to see it run again.

**✅ Check**
On a fresh install, there's 1 Dial with `isDefault = true`, and there are 7 weekday rows that all point at it.

**🌐 Google**
- `RoomDatabase.Callback onCreate Java`
- `Room prepopulate data on create`
- `Room @Insert return rowId long`
- `Room onDestructiveMigration`

---

## Step 3.4: Turn a preset into a real arc ✅

**🎯 Goal**
When the user drops a tray preset on the dial, Java builds a brand-new `ArcEntity` from it.

**🔍 Discover**
- **Shape:**
  ```
  [method] createArcEntity(preset, dialId, startMinute) → ArcEntity
       copy name, emoji, colour from the preset
       endMinute = startMinute + preset length
       isDefault = false
  ```
- **Where it lives:** next to the presets, or in `ArcRep`. Either way it's Java, not Dart.
- **The new arc isn't saved yet.** `ArcRep.insert` runs it through `ArcCheck.ArcValidator()` *(Phase 4)* before saving.

**✅ Check**
A 1-hour preset dropped at minute 540 *(9:00)* gives an arc from 540 to 600.

**🌐 Google**
- `Java factory method`
- `Java static method returns new object`

---

## 🧰 Toolbox: Phase 3

### Concepts

**Presets**
- Plain Java class (POJO)
- `final` fields
- Immutable object
- Constants (`static final`)
- Immutable list
- Factory method

**Seeding**
- Database callback
- `onCreate`
- Prepopulating
- Insert returning ID
- Insert order and foreign keys
- Fresh install vs upgrade

**Colour**
- ARGB colour int
- Hex colour `0xFF......`

### Imports

**Presets**
- `java.util.List`
- `java.util.Collections`
- `android.graphics.Color`

**Seeding**
- `androidx.room.RoomDatabase`
- `androidx.sqlite.db.SupportSQLiteDatabase`
- `java.util.concurrent.Executors`
- `androidx.annotation.NonNull`

---
---

# Phase 4 · ⏱️ Time Engine

**📍 Status:** Steps 4.1–4.8 ✅

**The rules (README):**
- A **5-minute grid**, fixed in code.
- Arc edges sit on the grid. An arc is **5 minutes to 24 hours** long. A full day ends at minute **1440**.
- Arcs **don't overlap** and **never cross midnight**.
- All the rules are checked in **one place**, `ArcCheck.ArcValidator()`, before saving.
- A date assignment beats the weekday Dial. A weekday with no Dial uses the default Dial.

**New package:** `com.onarc.app.engine`
**New files:** `TimeGrid.java` · `StatusCodes.java` · `ArcCheck.java` · `WeekDates.java` · `DialPicker.java` · `NowFinder.java` · `TickEngine.java`

**On disk now**
- `TimeGrid`: the 4 constants, `isOnGrid`, `snapToGrid`, `toMinuteOfDay`, and `toLocalTime` *(1440 becomes midnight)*.
- `StatusCodes`: every result code in the app, as numbers grouped by hundreds *(100 = OK, 2xx = arcs, 3xx = Dials and so on)*.
- `ArcCheck`: the validator lives here, as `ArcValidator(arc, existingArcs)`. It returns a `StatusCodes` number.
- `ArcRep`: `insert` and `update` both run the validator and answer through `StatusCallback`, on the main thread.
- `WeekDates`: `thisWeek(today, weekStartDay)`.
- `DialPicker`: `getDialIdForDate(date, callback)` checks the date, then the weekday, then the default Dial.
- `NowFinder`: `findCurrent`, `findNext`, `minutesLeft` and `minutesUntil`. The arcs have to be sorted by start time.
- `TickEngine`: Step 4.8.

> **Fact:** most of this phase is **plain Java**: no Room, no Android *(`DialPicker` and `TickEngine` are the exceptions)*. That makes it the easiest code to test, and the most important to get right.

---

## Step 4.1: Make `TimeGrid` ✅

**🎯 Goal**
One home for the grid numbers, plus small helpers that every other part uses.

**🔍 Discover**
- **Constants:**
  - `[grid step]` = 5
  - `[minutes in a day]` = 1440
  - `[shortest arc]` = 5
  - `[longest arc]` = 1440
- **Helpers:**

  | Helper | In | Out |
  |---|---|---|
  | Is this minute on the grid? | `int` | `boolean` |
  | Snap a minute to the nearest grid line | `int` | `int` |
  | `LocalTime` → minute of the day | `LocalTime` | `int` |
  | Minute of the day → `LocalTime` | `int` | `LocalTime` |

- **Fact:** "on the grid" means the minute divides evenly by 5. Java's **remainder operator** is `%`.
- **Fact:** `LocalTime` has no 24:00, so minute **1440 can't become a `LocalTime`**. That's exactly why arcs store **ints**. Decide what your helper does with 1440 (send back midnight, or throw), and write a comment saying which.
- **Fact:** `LocalTime` has a method that gives the seconds since midnight. Divide by 60.
- **The class is all `static`.** Nobody ever needs to make a `new TimeGrid()`.

**✅ Check**
- 545 is on the grid, 547 isn't
- 547 snaps to 545, and 548 snaps to 550
- 9:05 gives 545

**🌐 Google**
- `Java modulo operator`
- `Java Math.round integer`
- `LocalTime toSecondOfDay`
- `LocalTime ofSecondOfDay`
- `Java utility class private constructor`

---

## Step 4.2: Make `StatusCodes` (the validator's answers) ✅

**🎯 Goal**
When an arc fails a rule, the app needs to know **which** rule, so the UI can say why.

**🔍 Discover**
- **What was built:** one class of `public static final int` codes for the whole app, not an `enum`.
- **The groups:** 1xx success · 2xx arcs · 3xx Dials · 4xx weekdays and dates · 5xx database · 6xx presets, transitions and JSON · 7xx settings, permissions and nudges · 8xx bridge and watch · 9xx catch-all.
- **A new problem gets a new number in its group.** Never reuse or renumber an old one.

**✅ Check**
`StatusCodes.OK` works from another file.

**🌐 Google**
- `Java constants class`
- `Java static final int`

---

## Step 4.3: Make `ArcCheck` ✅

**🎯 Goal**
**One** method that takes an arc and the Dial's other arcs and sends back a status code.

**🔍 Discover**
- **Shape:**
  ```
  [static method] ArcValidator(arc, existingArcs) → int
       rule 1 fails? → return that reason
       rule 2 fails? → return that reason
       ...
       return OK
  ```
- **Check the cheap rules first** (grid, length, range, name), and the overlap loop last.
- **The overlap rule, as a fact:** two arcs overlap when
  `A.start < B.end` **and** `B.start < A.end`.
  Back-to-back arcs *(one ends at 600 and the next starts at 600)* **don't** overlap.
- **The editing rule:** when you edit an arc, it's already in the list. **Skip any arc with the same `arcId`** as the one you're checking, or it clashes with itself.
- **Blank name fact:** `String` has a method that's `true` for `""` and for `"   "`.
- **Use `TimeGrid` constants**, not bare `5` or `1440`.

**✅ Check**
- 9:00–10:00 next to 10:00–11:00 → `OK`
- 9:00–10:30 next to 10:00–11:00 → overlap
- 23:00 to 01:00 → ends before it starts
- 9:00–9:03 → not on the grid

**🌐 Google**
- `Java for each loop list`
- `Java String isBlank`
- `interval overlap condition`
- `Java early return guard clause`

---

## Step 4.4: Use the validator before saving ✅

**🎯 Goal**
`ArcRep.insert` and `ArcRep.update` refuse anything `ArcCheck.ArcValidator()` says no to.

**🔍 Discover**
- **The validator needs the Dial's other arcs as a plain `List`**, right now, on the executor. LiveData won't do, because it answers *later*.
- **Add a DAO method:** the same query as `getArcsForDial` in `DialDao`, but it returns `List<ArcEntity>` instead of `LiveData<...>`. Put it in `ArcDao`.
- **Where:** inside `executor.execute` in `ArcRep.insert`, **before** the insert. *(The count check is gone: 5-minute arcs that can't overlap never go past 288.)*
- **The callback now needs more than true/false.** Change it, or add a new callback, so it can hand back the status code. *(Built as `StatusCallback`.)*
- **`update` gets the same treatment.**

**✅ Check**
Inserting an overlapping arc doesn't save it, and the callback tells you `ARC_OVERLAPS`.

**🌐 Google**
- `Room query return List vs LiveData`
- `Room synchronous query background thread`
- `Java callback with enum parameter`

---

## Step 4.5: Make `WeekDates` ("this week's" dates) ✅

**🎯 Goal**
Given today and the week start day, get the **7 dates** of this week, in order.

**🔍 Discover**
- **Shape:**
  ```
  [static method] thisWeek(today, weekStartDay) → List<LocalDate> (7 dates)
  ```
- **Fact:** `java.time` has **adjusters**. One of them goes back to the most recent given weekday, **or stays put if today already is that day**. Its name is a big hint.
- **Fact:** `LocalDate` has `plusDays(...)`.
- **The README says** days that have already passed **stay on screen** until the week ends. Starting from the week's start day (not from today) does that for you.

**✅ Check**
With the week starting on Monday and today being Wednesday 25 Nov 2026, you get Monday the 23rd through Sunday the 29th.

**🌐 Google**
- `TemporalAdjusters previousOrSame`
- `LocalDate plusDays`
- `LocalDate with TemporalAdjuster`

---

## Step 4.6: Make `DialPicker` (which Dial a date gets) ✅

**🎯 Goal**
For any date, find the Dial it uses. The date assignment comes first, and the weekday's Dial is the fallback.

**🔍 Discover**
- **Shape:**
  ```
  [method] getDialIdForDate(date, [callback])
       a date row for this date? → its dialId
       otherwise → the weekday row for date's weekday → its dialId
       that's empty → the default Dial's dialId
  ```
- **This one needs the database**, so it runs on the executor, and the answer comes back through a callback or LiveData.
- **Add plain (non-LiveData) lookups** to `DateDao` and `WeekdayDao`, the same idea as Step 4.4.
- **Fact:** `LocalDate` has `getDayOfWeek()`, and `DayOfWeek` has `getValue()`. That gives you 1–7, the same as your weekday key.
- **Fact:** a Room query that finds no row sends back `null`. That's how you know there's no date assignment.

**✅ Check**
- Christmas has a date row → that Dial
- A normal Tuesday → the Tuesday weekday Dial

**🌐 Google**
- `LocalDate getDayOfWeek`
- `Room query returns null no rows`
- `Android MediatorLiveData Java` *(if you go the LiveData way)*

---

## Step 4.7: Make `NowFinder` (current arc, next arc, time left) ✅

**🎯 Goal**
Given a Dial's arcs and the current minute, find what's happening now, what's next, and how long until each.

**🔍 Discover**

| Method | Rule as a fact | Nothing found |
|---|---|---|
| Current arc | `start <= now` **and** `now < end` | `null` *(you're in a gap)* |
| Next arc | the **earliest** start that's **strictly after** now | `null` *(nothing left today)* |
| Minutes left in current | `current.end - now` | — |
| Minutes until next | `next.start - now` | — |

- **Gaps are allowed** (a locked rule), so "no current arc" is normal, not an error.
- **Plain Java:** it takes a `List<ArcEntity>` and an `int`, with no Room.
- **Fact:** if the list is already sorted by `startMinute` *(your DAO queries do that)*, the first arc starting after now **is** the next one.

**✅ Check**
With arcs at 9–10 and 11–12:
- now = 9:30 → current is 9–10, next is 11–12, 30 min left
- now = 10:15 → current is `null`, next is 11–12
- now = 12:30 → both are `null`

**🌐 Google**
- `Java find first in list loop`
- `Java return null vs Optional`
- `java.util.Optional basics`

---

## Step 4.8: Make `TickEngine` (the clock) ✅

**🎯 Goal**
Something that says "time moved" on its own, so the "now" hand and the current arc stay right.

**🔍 Discover**
- **What was built:** `TickEngine(intervalMs, listener)` with `start()` and `stop()`.
- **It calls the listener:** `onTick(nowMinute, today)` on every tick, and `onDateChanged(newDate)` when the day rolls over.
- **Fact:** it uses the phone's own time zone, not the one saved in `Settings`.

**✅ Check**
After `start()`, `onTick` fires right away and then again every `intervalMs`. After `stop()`, it goes quiet.

**🌐 Google**
- `Android Handler postDelayed`
- `Android Handler removeCallbacks`

---

## 🧰 Toolbox: Phase 4

### Concepts

**Grid maths**
- Minute of day
- Modulo `%`
- Integer division
- Rounding to a step
- Constants
- Static utility class
- Private constructor

**Rules**
- Validation
- Guard clauses / early return
- Enum
- Interval overlap
- Half-open interval `[start, end)`
- Excluding self on edit

**Dates**
- `LocalDate` · `LocalTime` · `DayOfWeek`
- Temporal adjusters
- Week start day

**Lookups**
- Fallback logic
- `null` checks
- `Optional`
- Synchronous vs async queries
- LiveData vs `List`
- `MediatorLiveData` / `Transformations`

**Design**
- Pure functions
- Single source of truth
- Separation of logic and storage

### Imports

**Time**
- `java.time.LocalTime`
- `java.time.LocalDate`
- `java.time.DayOfWeek`
- `java.time.temporal.TemporalAdjusters`
- `java.time.Duration`

**Collections**
- `java.util.List`
- `java.util.ArrayList`
- `java.util.Optional`
- `java.util.Collections`
- `java.util.Comparator`

**LiveData**
- `androidx.lifecycle.LiveData`
- `androidx.lifecycle.MediatorLiveData`
- `androidx.lifecycle.Transformations`

---
---

# Phase 5 · 🔁 Transitions (done / skipped / extended)

**📍 Status:** Steps 5.1–5.4 ⬜

**The rules so far (README + locked):**
- An arc can be **completed**, **skipped** or **extended**.
- **Overrun is the user's problem.** Nothing auto-shifts.
- Stats are "Later, not v1" *(careful, they can turn into shame)*.

---

## Step 5.1: Decide what a transition **is** ⬜

**🎯 Goal**
Pin down the design before any code. It goes in the README's **Design (decided)** section.

**🔍 Discover**
- **Decision A: is "done / skipped" saved anywhere?**

  | Option | What it means |
  |---|---|
  | Not saved | It only exists while the app's open, and is gone on restart |
  | Saved for today only | A small table of `[date] [arcId] [status]` that gets cleared out |
  | Saved forever | A history table, which is the start of stats *(README says careful)* |

- **Decision B: what does "extend" change?**

  | Option | What it means |
  |---|---|
  | The saved arc | The arc is longer **every** week that Dial is used |
  | Today only | The arc runs longer just today, stored with the status |

- **Decision C: extending into the next arc**

  | Option | What it means |
  |---|---|
  | Refuse | You can't extend past the next arc's start |
  | Allow, today only | Today's arcs overlap. The saved Dial is untouched |
  | Shrink the next arc | Breaks the "nothing auto-shifts" rule ❌ |

- **Decision D: how much does "extend" add?** The notification button in the README says **+5 min**, which is one grid step.

**✅ Check**
4 decisions written in the README.

**🌐 Google**
- `ADHD planner app skip task design`
- `event sourcing vs state` *(only if you choose "saved")*

---

## Step 5.2: Build the storage for it ⏸️

**🎯 Goal**
Whatever 5.1 decided needs saving gets a table.

**⏸️ Blocked** on Step 5.1.

**🔍 Discover** *(if you chose a table)*
- **Copy the Phase 2 pattern:** entity, foreign key, index, DAO, Rep.
- **Fact:** this table has **2 columns as its key together** (date + arc). Room calls that a **composite primary key**, and it's set on `@Entity`, not on a field.
- **The delete rule:** when an arc is deleted, its status rows should go too.
- **Types it might use:** `enum` for the status needs a type converter, the same idea as Step 2.1.

**✅ Check**
Marking the same arc "done" twice on the same day leaves one row.

**🌐 Google**
- `Room composite primary key`
- `Room TypeConverter enum`

---

## Step 5.3: Build `Transitions` (the actions) ⏸️

**🎯 Goal**
3 Java methods, `complete`, `skip` and `extend`, that the UI and (later) the notification buttons both call.

**⏸️ Blocked** on Step 5.1.

**🔍 Discover**
- **Shape:**
  ```
  [method] complete(date, arcId, [callback])
  [method] skip(date, arcId, [callback])
  [method] extend(date, arcId, minutes, [callback])
  ```
- **`extend` uses `ArcCheck.ArcValidator()`** if 5.1 said "refuse" when it runs into the next arc.
- **The minutes have to stay on the grid:** use `TimeGrid`.

**✅ Check**
Extending an arc that ends at 600 gives 605, and it's refused if the next arc starts at 600 *(when 5.1 picked "Refuse")*.

**🌐 Google**
- `Java service class pattern`

---

## Step 5.4: Make `NowFinder` aware of today's transitions ⏸️

**🎯 Goal**
"Current arc" and "time left" take skips and extensions into account.

**⏸️ Blocked** on Steps 5.1–5.3.

**🔍 Discover**
- A skipped arc **isn't current** anymore.
- An extended arc's end = saved end + today's extra minutes.
- **NowFinder stays plain Java:** hand it today's statuses as a second list or a map.

**✅ Check**
Skip the 9–10 arc at 9:30, and current becomes `null`.

**🌐 Google**
- `Java Map getOrDefault`
- `Java HashMap basics`

---

## 🧰 Toolbox: Phase 5

### Concepts

**Design**
- Design decision record
- Status / state
- Today-only override
- History table

**Storage**
- Composite primary key
- Enum type converter
- Cascade delete

**Logic**
- Service class
- Reusing the validator
- Map lookups

### Imports

- `androidx.room.Entity`
- `androidx.room.TypeConverter`
- `java.time.LocalDate`
- `java.util.Map`
- `java.util.HashMap`

---
---

# Phase 6 · 📦 JSON (backups + the watch)

**📍 Status:** Steps 6.1–6.4 ⬜

**Why (README):** the schedule gets sent to the watch as JSON, and backups use it too. The data model has to **serialize cleanly**.

---

## Step 6.1: Add Gson ⬜

**🎯 Goal**
A library that turns Java objects into JSON text and back again.

**🔍 Discover**
- **2 files, the same way Room was added:**
  - `gradle/libs.versions.toml`: a version under `[versions]`, and a library under `[libraries]`
  - `app/build.gradle.kts`: one `implementation(...)` line *(this one's Kotlin, which is fine for build files)*
- **Copy the Room lines** as your pattern.
- Sync Gradle afterwards *(the elephant icon)*.

**✅ Check**
`import com.google.gson.Gson;` resolves in a Java file.

**🌐 Google**
- `Gson latest version maven`
- `Gradle version catalog add library`

---

## Step 6.2: Decide what goes in the package ⬜

**🎯 Goal**
One object that holds **everything** needed to rebuild a schedule.

**🔍 Discover**

| What | Backup needs it? | Watch needs it? |
|---|---|---|
| All Dials | ✅ | ❌ |
| All arcs | ✅ | ❌ |
| Weekday rows | ✅ | ❌ |
| Date rows | ✅ | ❌ |
| Today's Dial + its arcs | — | ✅ |
| The next few days | — | ✅ *(so nudges work away from the phone)* |
| Settings | ✅ | ❌ |

- **Fact:** that means **2 different shapes**: a full `BackupFile`, and a small `WatchPlan`.
- **Fact:** each one is a plain class whose fields are lists of your entities.

**✅ Check**
Both classes build, with fields only.

**🌐 Google**
- `DTO data transfer object Java`

---

## Step 6.3: Write `JsonPacker` ⬜

**🎯 Goal**
Two directions for each shape: object → JSON text, and JSON text → object.

**🔍 Discover**
- **Fact:** Gson has one method for each direction. The names are close to "to JSON" and "from JSON."
- **Fact:** Gson **can't** handle `LocalDate` by itself either *(same problem as Room)*. It needs a **type adapter**, built on a `GsonBuilder`.
- **Fact:** colours are `int`, so they're fine as they are.

**✅ Check**
Pack a `BackupFile` and unpack it again, and every field matches.

**🌐 Google**
- `Gson toJson fromJson Java`
- `Gson LocalDate TypeAdapter`
- `GsonBuilder registerTypeAdapter`

---

## Step 6.4: Save and load a backup file ⬜

**🎯 Goal**
Export the JSON to a file the user picks, and import it back.

**🔍 Discover**
- **Fact:** Android apps don't pick file paths themselves anymore. The **Storage Access Framework** shows a "Save as" or "Open" screen, and hands back a `Uri`.
- **Import order matters, because of your foreign keys:** Dials first, then arcs, then weekdays and dates.
- **Fact:** Room can run a whole group of inserts as one **transaction**: all in, or nothing.

**✅ Check**
Export, uninstall, reinstall, import, and everything's back.

**🌐 Google**
- `Android Storage Access Framework ACTION_CREATE_DOCUMENT`
- `Android ContentResolver openOutputStream`
- `Room runInTransaction Java`

---

## 🧰 Toolbox: Phase 6

### Concepts

- Serialization
- JSON
- DTO
- Type adapter
- Round trip
- Gradle version catalog
- Storage Access Framework
- `Uri`
- Streams
- Transaction

### Imports

- `com.google.gson.Gson`
- `com.google.gson.GsonBuilder`
- `com.google.gson.TypeAdapter`
- `com.google.gson.stream.JsonReader`
- `com.google.gson.stream.JsonWriter`
- `android.net.Uri`
- `android.content.ContentResolver`
- `java.io.InputStream`
- `java.io.OutputStream`
- `java.nio.charset.StandardCharsets`

---
---

# Phase 7 · ⚙️ Settings

**📍 Status:** Steps 7.1–7.4 ✅ · `AppInfo` still has placeholder text

**The rule (README):** one settings screen holds the app-wide settings, the time and date formats, the nudge settings and the app info. *(The screen itself is Step 10.9.)*

**Files:** `Settings.java` · `NudgeSettings.java` · `SettingsRep.java` · `AppInfo.java` in `data/`, and `TimeDateFormat.java` in `engine/`

---

## Step 7.1: Pick where settings live ✅

**🎯 Goal**
Choose the storage for small "key → value" settings.

**On disk now**
`SharedPreferences`. It's plain Java and needs no database version bump. DataStore is built around Kotlin, and a Room table is heavy for this.

---

## Step 7.2: `Settings`, `NudgeSettings` and `SettingsRep` ✅

**🎯 Goal**
Hold every setting, and get and save them in one place.

**On disk now**
- `Settings`: 10 fields with getters and setters *(12/24-hour, AM/PM, date format, week start, week numbers, time zone, sounds, haptics, app lock, font style)*.
- `NudgeSettings`: 6 fields *(master switch, sound, vibration, lead time, vibration pattern, sound choice)*.
- `SettingsRep`: `getSettings()`, `getNudgeSettings()`, and one save method per setting. A bad value isn't saved, and a 70x status code comes back.
- **Saved but not used yet:** nothing reads these settings yet. App lock has no lock, and nudges wait for Phase 11.

**✅ Check**
Save Sunday, restart the app, and it's still Sunday.

---

## Step 7.3: `TimeDateFormat` ✅

**🎯 Goal**
Turn minutes and dates into the text the user picked.

**On disk now**
- `formatMinute(540, settings)` gives "9:00 AM", "9:00" or "09:00". Minute 1440 shows as midnight.
- `formatDate(date, settings)` gives 12/26/2026, 26/12/2026, 2026-12-26 or Dec 26, 2026.

---

## Step 7.4: `AppInfo` ✅ *(placeholders)*

**🎯 Goal**
Everything the settings screen needs for About Me, contact, feedback, privacy policy and app version.

**On disk now**
- `getVersionName(context)` reads the real version from the installed app.
- `contactIntent()`, `feedbackIntent(context)` and `privacyPolicyIntent()` build the "open this" actions.
- **Still to do:** swap in the real About Me text, 2 emails and privacy policy link.

---

## 🧰 Toolbox: Phase 7

### Concepts

- Key → value storage
- Default values
- `apply` vs `commit`
- Change listener
- Constants for keys
- `Intent`
- Date and time patterns

### Imports

- `android.content.Context`
- `android.content.SharedPreferences`
- `android.content.Intent`
- `android.content.pm.PackageManager`
- `android.net.Uri`
- `java.time.ZoneId`
- `java.time.format.DateTimeFormatter`

---
---

# Phase 8 · 🌉 Flutter + Pigeon Setup

**📍 Status:** Steps 8.1–8.7 ⬜

**The rules (GEMINI.md + README):**
- Java is the backbone, Flutter (Dart) is the UI, and Pigeon is the bridge.
- **No business logic in Dart.**
- The project shape gets decided when UI work starts *(that's now)*.

---

## Step 8.1: Decide how you'll learn Dart ⬜

**🎯 Goal**
GEMINI.md says this isn't decided yet.

**🔍 Discover**

| Option | What it means |
|---|---|
| Teaching mode | Same as Java: you write it, Gemini reviews |
| Just get it done | Gemini writes the Dart, you focus on Java |
| Mixed | Gemini writes the plumbing, you write the screens |

**✅ Check**
Pick one and put it in GEMINI.md.

---

## Step 8.2: Decide the project shape ⬜

**🎯 Goal**
Pick how Flutter and your existing Java app fit together.

**🔍 Discover**

| Option | What it looks like |
|---|---|
| **Flutter project, Java inside `android/`** | `flutter create` makes the project, and your `data/` + `engine/` Java moves into `android/app/src/main/java/com/onarc/app/` |
| **Add-to-app** | Your Android project stays the boss, and Flutter is a module plugged into it |

- **Fact:** `flutter create` can be told to make the Android side in **Java**, not Kotlin. Look for the Android-language flag.
- **Fact:** "Add-to-app" is meant for existing apps that add a Flutter screen or two. OnArc's whole UI is Flutter.

**✅ Check**
Pick one and put it in the README decisions table.

**🌐 Google**
- `flutter create android language java`
- `Flutter add-to-app vs new Flutter project`

---

## Step 8.3: Install Flutter ⬜

**🎯 Goal**
Flutter's tools are installed, and Android Studio knows about them.

**🔍 Discover**
- Install the Flutter SDK, then the **Flutter** and **Dart** plugins in Android Studio.
- `flutter doctor` lists anything that's missing, with fixes.

**✅ Check**
`flutter doctor` shows ✓ for Flutter, Android toolchain and Android Studio.

**🌐 Google**
- `install Flutter Windows`
- `flutter doctor android licenses`

---

## Step 8.4: Move the project over ⏸️

**🎯 Goal**
OnArc builds and runs as a Flutter app, with all your Java still working.

**⏸️ Blocked** on Step 8.2.

**🔍 Discover** *(if you chose "Flutter project")*
- Make the new project with the package `com.onarc.app` *(it's permanent once released)*.
- Copy `data/` and `engine/` into the new Java folder.
- **Copy the Room + Gson lines** from the old `libs.versions.toml` / `build.gradle.kts` into the new `android/` Gradle files.
- **Fact:** `MainActivity` becomes a **`FlutterActivity`**.
- Keep the old project until the new one builds *(git has it either way)*.

**✅ Check**
`flutter run` shows the Flutter starter screen, and the Java compiles.

**🌐 Google**
- `flutter create org com.onarc`
- `FlutterActivity Java MainActivity`
- `Flutter android build.gradle.kts add dependency`

---

## Step 8.5: Define the bridge in Pigeon ⬜

**🎯 Goal**
One Dart file describes every message between Dart and Java. Pigeon writes the Java and Dart code for both sides.

**🔍 Discover**
- **Add Pigeon** as a **dev dependency** in `pubspec.yaml`.
- **Make a folder called `pigeons/`** with one file in it, like `onarc_api.dart`.
- **What goes in it:**

  | Kind | What it's for | OnArc examples |
  |---|---|---|
  | **Data classes** | The shapes that cross the bridge | `DialMsg`, `ArcMsg`, `TrayPresetMsg` |
  | **`@HostApi`** | Dart **calls** Java | get Dials, get arcs for a Dial, insert arc, update arc, delete arc, validate arc, now/next |
  | **`@FlutterApi`** | Java **calls** Dart | "something changed" |

- **Fact:** your Reps answer *later* (executor + callback), so mark those methods **`@async`**.
- **Fact:** `StatusCodes` are plain `int`s, so they cross the bridge as they are.
- **Fact:** a config block at the top of the file says where the generated Java goes (and which package), and where the Dart goes.
- **Run it** with the `dart run pigeon --input ...` command.

**✅ Check**
Pigeon creates 1 Java file and 1 Dart file, and both compile.

**🌐 Google**
- `Flutter Pigeon tutorial Java`
- `Pigeon HostApi FlutterApi`
- `Pigeon @async Java Result`
- `Pigeon ConfigurePigeon javaOut`

---

## Step 8.6: Plug the Java side in ⏸️

**🎯 Goal**
Java answers Dart's calls by asking your Reps.

**⏸️ Blocked** on Step 8.5.

**🔍 Discover**
- **Make `OnArcApiImpl.java`.** It `implements` the generated HostApi interface.
- **Each method:** turn the Msg into an Entity → call the Rep → turn the answer back into a Msg → hand it to `result`.
- **Fact:** converting entity ↔ Msg is a little **mapper** method. Put them together in one place.
- **Register it** in `MainActivity` by overriding `configureFlutterEngine`. The generated code has a `setUp(...)` method that takes the engine's messenger and your impl.
- **Thread fact:** Pigeon replies have to happen on the **main thread**. Your Rep callbacks come from the executor, so hop back with a main-thread `Handler`.

**✅ Check**
A test button in Dart calls "get Dials" and prints the default Dial's name.

**🌐 Google**
- `FlutterActivity configureFlutterEngine Java`
- `Pigeon setUp binaryMessenger Java`
- `Android Handler Looper.getMainLooper`
- `Java implements interface`

---

## Step 8.7: Send "something changed" + choose a Dart state holder ⏸️

**🎯 Goal**
When the database changes, Flutter redraws by itself.

**⏸️ Blocked** on Step 8.6.

**🔍 Discover**
- **Java side:** `observeForever` on your LiveData → call the FlutterApi "changed" method.
- **Dart side, the state holder:**

  | Option | Notes |
  |---|---|
  | **Provider** | Simpler, older, still fine |
  | **Riverpod** | Newer, safer, more to learn |

- **The Dart side only holds what Java sent.** No rules in Dart.

**✅ Check**
Insert an arc from Java, and the Dart screen updates without a restart.

**🌐 Google**
- `LiveData observeForever Java`
- `Flutter Provider vs Riverpod`
- `Flutter ChangeNotifier`

---

## 🧰 Toolbox: Phase 8

### Concepts

**Project**
- Flutter SDK
- `flutter doctor`
- `pubspec.yaml`
- Dev dependency
- `FlutterActivity`
- Flutter engine

**Bridge**
- Platform channels
- Code generation
- `@HostApi` · `@FlutterApi` · `@async`
- Message classes
- Mapper / converter
- `implements`
- Main thread vs background thread
- `Handler` / `Looper`

**Dart state**
- Widgets
- `StatefulWidget` vs `StatelessWidget`
- `ChangeNotifier`
- Provider · Riverpod
- `Future` / `async` / `await`

### Imports

**Java**
- `io.flutter.embedding.android.FlutterActivity`
- `io.flutter.embedding.engine.FlutterEngine`
- `io.flutter.plugin.common.BinaryMessenger`
- `android.os.Handler`
- `android.os.Looper`
- `androidx.lifecycle.Observer`
- `androidx.annotation.NonNull`

**Dart packages**
- `package:pigeon/pigeon.dart`
- `package:flutter/material.dart`
- `package:provider/provider.dart`
- `package:flutter_riverpod/flutter_riverpod.dart`

---
---

# Phase 9 · 🧱 Ugly Test Screen

**📍 Status:** Steps 9.1–9.3 ⬜

**The rule (README):** a plain list of a Dial's arcs, with add, edit and delete, wired to the **real** storage. **Use it for real for a few days.** If the foundation is wrong, fix it here, before the dial.

---

## Step 9.1: List the arcs ⬜

**🎯 Goal**
A Flutter screen that shows today's Dial's arcs: time, emoji, name, colour.

**🔍 Discover**
- **Fact:** `ListView.builder` draws a scrolling list from a list of items.
- **Fact:** `ListTile` gives you leading / title / subtitle slots, which is enough for "emoji · name · 9:00–10:00."
- **Times come from Java:** ask Java for the display text. `TimeDateFormat` already follows the user's settings and knows 1440 = midnight.

**✅ Check**
The default Dial's arcs show up in start-time order.

**🌐 Google**
- `Flutter ListView.builder`
- `Flutter ListTile`

---

## Step 9.2: Add, edit, delete ⬜

**🎯 Goal**
Change arcs from the screen, with every rule checked in Java.

**🔍 Discover**
- **Add:** pick a tray preset + a start time → Java's `createArcEntity` → `insert`.
- **Edit:** a simple form *(name, start, end)* → `update`.
- **Delete:** swipe or a button → `delete`.
- **When Java says no** (any status code that isn't `OK`), show it in a `SnackBar`.

**✅ Check**
Adding an overlapping arc shows "overlaps" and saves nothing.

**🌐 Google**
- `Flutter showTimePicker`
- `Flutter Dismissible swipe to delete`
- `Flutter SnackBar`
- `Flutter TextField controller`

---

## Step 9.3: Use it for a few days ⬜

**🎯 Goal**
Find out what the foundation got wrong while it's still cheap to fix.

**🔍 Discover**
- Keep a list, in a note or a GitHub issue, of everything that felt wrong.
- Anything that changes a **decided** rule gets updated in the README.

**✅ Check**
3+ days of real use, and the list is either worked through or turned into tasks.

---

## 🧰 Toolbox: Phase 9

### Concepts

- `Scaffold` · `AppBar`
- `ListView` · `ListTile`
- Forms
- Time picker
- Dialogs
- `SnackBar`
- Dogfooding

### Imports

- `package:flutter/material.dart`
- `package:flutter/services.dart`

---
---

# Phase 10 · 🎯 The Dial + Screens

**📍 Status:** Steps 10.1–10.10 ⬜

**The rules (README):**
- The dial is drawn in Flutter (`CustomPainter`): arcs, a "now" hand, labels.
- Tap an arc to edit it. Drag its ends to resize it in **5-minute steps**.
- **There's no creation screen.** Arcs are dragged from the tray onto the dial, and the edit screen opens after one is placed.
- **TalkBack** support through `Semantics`.

---

## Step 10.1: Decide 12-hour or 24-hour ⬜

**🎯 Goal**
README decision: **Open. Decide before the dial.**

**🔍 Discover**

| Option | What it means for OnArc |
|---|---|
| **24-hour** | One ring = one whole Dial *(matches "one Dial = one day")*, with each hour a thinner slice |
| **12-hour** | Feels like a normal clock, but a day needs 2 rings or an AM/PM switch |
| **User setting** | Both, which means double the drawing and testing |

**✅ Check**
Pick one, update the README decisions table.

**🌐 Google**
- `24 hour clock face planner app`
- `visual schedule clock ADHD`

---

## Step 10.2: Draw the arcs ⏸️

**🎯 Goal**
A circle with each arc as a coloured slice.

**⏸️ Blocked** on Step 10.1.

**🔍 Discover**
- **Fact:** `CustomPainter` gives you a `Canvas`, and `canvas.drawArc(...)` draws a slice.
- **Fact:** Flutter angles are in **radians**, and **0 is at 3 o'clock**, not 12. Shift by a quarter turn.
- **Minute → angle shape:** `[minute] ÷ [minutes on the dial] × [one full turn] − [quarter turn]`
- **Fact:** one full turn is `2 × pi`. Dart's `pi` lives in `dart:math`.
- **`shouldRepaint`** says when to redraw: when the arcs change.

**✅ Check**
A 6:00–12:00 arc fills the right part of the dial *(a quarter on a 24-hour dial)*.

**🌐 Google**
- `Flutter CustomPainter drawArc`
- `Flutter canvas angle radians start`
- `Flutter shouldRepaint`

---

## Step 10.3: The "now" hand + labels ⏸️

**🎯 Goal**
A hand pointing at the current time, which moves on its own, plus hour labels and arc emoji.

**⏸️ Blocked** on Step 10.2.

**🔍 Discover**
- **Fact:** a Dart `Timer.periodic` can tick once a minute and trigger a repaint.
- **The same minute → angle maths as 10.2.**
- **Text on a canvas:** `TextPainter` lays out text, and `paint` puts it at a spot.
- **Fact:** a point on a circle is `centre + radius × (cos(angle), sin(angle))`.

**✅ Check**
At 9:00 the hand points at 9, and a minute later it has moved.

**🌐 Google**
- `Flutter Timer.periodic`
- `Flutter TextPainter canvas`
- `point on circle cos sin`

---

## Step 10.4: Tap an arc to edit it ⏸️

**🎯 Goal**
A tap on a slice opens that arc's edit screen.

**⏸️ Blocked** on Step 10.2.

**🔍 Discover**
- **Fact:** `GestureDetector` gives you the tap's **position**.
- **Position → minute:** `atan2` turns an x/y into an angle. Then run the 10.2 maths backwards.
- **Minute → which arc:** that's a **rule**, so ask Java *(`NowFinder` already does "which arc covers this minute")*.

**✅ Check**
Tapping the 9–10 slice opens the 9–10 arc, and tapping a gap opens nothing.

**🌐 Google**
- `Flutter GestureDetector onTapDown localPosition`
- `atan2 angle from point`

---

## Step 10.5: Drag the ends to resize ⏸️

**🎯 Goal**
Grab an arc's edge and drag it, snapping in 5-minute steps, with live clash feedback.

**⏸️ Blocked** on Step 10.4.

**🔍 Discover**
- **Fact:** `onPanStart` / `onPanUpdate` / `onPanEnd` track a drag.
- **Snapping is a rule**, and `TimeGrid` has it. Ask Java, or have Java send the step size once and only use it for drawing.
- **Live clash colour:** ask `ArcCheck.ArcValidator()` (through Pigeon) while dragging. A clash turns the slice a warning colour.
- **Save on release** (`onPanEnd`), not on every move.

**✅ Check**
Dragging 10:00 to 10:07 lands on 10:05, and dragging into the next arc shows a clash.

**🌐 Google**
- `Flutter GestureDetector onPanUpdate`
- `Flutter drag handle custom painter`
- `debounce Flutter`

---

## Step 10.6: The Dial editor + tray ⏸️

**🎯 Goal**
The tray of 8 presets sits under the dial. Drag one onto the dial and it becomes a new arc.

**⏸️ Blocked** on Step 10.4.

**🔍 Discover**
- **Fact:** Flutter has `Draggable` (the thing you pick up) and `DragTarget` (where it lands).
- **The drop spot → a start minute** uses the same maths as 10.4.
- **Then Java:** `createArcEntity` → `insert` *(it runs the validator)* → open the edit screen.

**✅ Check**
Dropping the "Work" preset at 9 o'clock makes a 9–10 Work arc and opens its editor.

**🌐 Google**
- `Flutter Draggable DragTarget`
- `Flutter DragTarget onAcceptWithDetails offset`

---

## Step 10.7: The arc editor ⏸️

**🎯 Goal**
Edit an arc's name, emoji, colour, times and notes.

**⏸️ Blocked** on Step 10.4.

**🔍 Discover**
- **Fields on `ArcEntity`:** `name`, `emoji`, `notes`, `startMinute`, `endMinute`, `color` *(the nudge fields wait for Phase 11)*.
- **Save → `update` → show the reason for any status code that isn't `OK`.**
- **Times step by 5:** a picker that only offers grid times.

**✅ Check**
Renaming an arc to blank is refused with "blank name."

**🌐 Google**
- `Flutter form validation`
- `Flutter color picker package`
- `Flutter emoji picker package`

---

## Step 10.8: The week strip + Dial catalog ⏸️

**🎯 Goal**
- **Week strip:** 7 days left to right from the week start day, each showing its Dial.
- **Catalog:** every Dial, so you can make a new one, rename one or delete one.

**⏸️ Blocked** on Phase 8 *(the Java side is done)*.

**🔍 Discover**
- **Week strip dates:** `WeekDates` *(Step 4.5)*.
- **Each day's Dial:** `DialPicker` *(Step 4.6)*, so special dates show up correctly.
- **Assigning:** tap a day → pick a Dial → `WeekdayRep` *(or `DateRep` for a specific date)*.
- **Delete / edit warning:** `hasDateAssignments` *(Step 2.7)* → a confirm dialog.
- **The 99 limit:** `DialRep.insert`'s callback `false` → "You've hit 99 Dials."

**✅ Check**
Assigning a Dial to next Friday's date shows it on Friday instead of Friday's usual Dial.

**🌐 Google**
- `Flutter Row horizontal week view`
- `Flutter showDatePicker`
- `Flutter AlertDialog confirm`

---

## Step 10.9: Settings + onboarding screens ⏸️

**🎯 Goal**
- **Settings:** everything in `Settings`, `NudgeSettings` and `AppInfo` *(Phase 7)*.
- **Onboarding:** a short first-launch intro that ends on the default Dial.

**⏸️ Blocked** on Phase 8 *(the Java side is done)*.

**🔍 Discover**
- **Settings reads and writes go through `SettingsRep`** via Pigeon.
- **Onboarding shows once:** save a "seen it" flag in `SettingsRep`.
- **Gentle wording** *(README Polish)*: no guilt.

**✅ Check**
Onboarding shows on a fresh install, and never again after that.

**🌐 Google**
- `Flutter onboarding PageView`
- `Flutter DropdownButton`

---

## Step 10.10: TalkBack ⏸️

**🎯 Goal**
Someone using a screen reader can hear the dial: each arc's name and times, plus what's now.

**⏸️ Blocked** on Step 10.3.

**🔍 Discover**
- **Fact:** a `CustomPainter` is invisible to TalkBack by default. It has a **`semanticsBuilder`** that describes regions.
- **Fact:** the `Semantics` widget labels anything else.
- **Each arc's label:** "Work, 9 AM to 10 AM." Build the text in Java or a tiny formatter.

**✅ Check**
With TalkBack on, swiping across the dial reads each arc.

**🌐 Google**
- `Flutter CustomPainter semanticsBuilder`
- `Flutter Semantics widget`
- `Android TalkBack enable emulator`

---

## 🧰 Toolbox: Phase 10

### Concepts

**Drawing**
- `CustomPainter` · `Canvas` · `Paint`
- `drawArc` · `drawLine` · `drawCircle`
- Radians · `pi`
- Polar ↔ cartesian
- `atan2` · `cos` · `sin`
- `TextPainter`
- `shouldRepaint`

**Touch**
- `GestureDetector`
- Tap · Pan
- Hit testing
- `Draggable` · `DragTarget`
- Snapping
- Debounce

**Screens**
- Navigation / routes
- `Navigator.push`
- Forms
- Dialogs
- Pickers
- `PageView`

**Accessibility**
- Semantics
- TalkBack
- Screen-reader labels

### Imports

- `package:flutter/material.dart`
- `package:flutter/rendering.dart`
- `package:flutter/semantics.dart`
- `dart:math`
- `dart:async`

---
---

# Phase 11 · 🔔 Nudges *(after the first draft)*

**📍 Status:** Steps 11.1–11.7 ⬜ · shelved until the first draft is done

**The rules (README):** "coming up" and "switch now" nudges, exact alarms, surviving reboots, Done / +5 min / Skip buttons. The watch is just **another place a nudge gets delivered**.

**Fields already on `ArcEntity`:** `nudgeEnabled` · `nudgeMinutesBefore` · `nudgeVibrate` · `nudgeSound`
**Global settings:** `NudgeSettings` *(Phase 7)*. A global "off" beats an arc's own "on".
**Vibration patterns:** Android's built-in effects need API 29 and minSdk is 26, so older phones get a basic buzz.

---

## Step 11.1: Notification channels ⬜

**🎯 Goal**
Two channels: **"Coming up"** and **"Switch now."**

**🔍 Discover**
- **Fact:** since Android 8 *(your minSdk)*, every notification needs a **channel**. The user can mute each channel separately.
- **Make them once, at app start.** Creating a channel that already exists is harmless.
- **Each channel gets** an ID, a name, and an **importance**.

**✅ Check**
Both channels show up in the phone's notification settings for OnArc.

**🌐 Google**
- `Android NotificationChannel Java`
- `NotificationManager createNotificationChannel`
- `notification importance levels`

---

## Step 11.2: Ask for permission ⬜

**🎯 Goal**
On Android 13+, the user has to say yes before **any** notification shows.

**🔍 Discover**
- **Fact:** the permission is `POST_NOTIFICATIONS`. It goes in `AndroidManifest.xml` **and** gets asked for at runtime.
- **Fact:** older Androids don't need the ask, so check the SDK version first.
- **Ask at a moment that makes sense** (when they turn on the first nudge), not at launch.

**✅ Check**
On an Android 13+ emulator, turning on a nudge shows the system prompt once.

**🌐 Google**
- `Android 13 POST_NOTIFICATIONS request Java`
- `Build.VERSION.SDK_INT TIRAMISU`
- `ActivityResultLauncher requestPermission`

---

## Step 11.3: Schedule exact alarms ⬜

**🎯 Goal**
Each nudge fires **on the minute**, even with the screen off.

**🔍 Discover**
- **Fact:** `AlarmManager.setExactAndAllowWhileIdle(...)` fires on time, even in Doze.
- **Fact:** Android 12+ restricts exact alarms. There are 2 permissions, with different Play Store rules:

  | Permission | Notes |
  |---|---|
  | `SCHEDULE_EXACT_ALARM` | The user can switch it off, so check `canScheduleExactAlarms()` |
  | `USE_EXACT_ALARM` | Granted automatically, but Play only allows it for alarm / calendar-type apps *(check the current policy)* |

- **Fact:** an alarm fires a **`PendingIntent`**, usually at a **`BroadcastReceiver`**.
- **What to schedule:** for today *(and maybe tomorrow)*, each arc with `nudgeEnabled` → the start time minus `nudgeMinutesBefore`, plus "switch now" at its start.
- **Which arcs:** `DialPicker` + `NowFinder` already know.

**✅ Check**
A nudge set for 2 minutes from now fires with the screen off.

**🌐 Google**
- `AlarmManager setExactAndAllowWhileIdle Java`
- `canScheduleExactAlarms`
- `SCHEDULE_EXACT_ALARM vs USE_EXACT_ALARM Play policy`
- `PendingIntent FLAG_IMMUTABLE BroadcastReceiver`

---

## Step 11.4: Reschedule when things change ⬜

**🎯 Goal**
Alarms are wiped by a reboot, and wrong after a time or timezone change, so set them again.

**🔍 Discover**
- **One receiver listens for all of these:**
  - phone finished booting
  - time changed
  - timezone changed
  - OnArc got updated
- **Each one goes in the manifest** as an `<intent-filter>` action.
- **Also reschedule** whenever arcs or assignments change, and at midnight for the new day.
- **The boot one needs its own permission** in the manifest.

**✅ Check**
Reboot the emulator, and the next nudge still fires.

**🌐 Google**
- `Android BOOT_COMPLETED receiver Java`
- `ACTION_TIME_CHANGED ACTION_TIMEZONE_CHANGED`
- `ACTION_MY_PACKAGE_REPLACED`
- `RECEIVE_BOOT_COMPLETED permission`

---

## Step 11.5: Done / +5 min / Skip buttons ⬜

**🎯 Goal**
Buttons right on the notification that call Phase 5's `complete` / `extend` / `skip`.

**🔍 Discover**
- **Fact:** `NotificationCompat.Builder` has `addAction(...)`. Each action is a `PendingIntent`.
- **Each button → a receiver → the `Transitions` method.**
- **Put the `arcId` and date in the intent's extras.**

**✅ Check**
Tapping **Skip** marks the arc skipped, and the dial shows it.

**🌐 Google**
- `NotificationCompat addAction Java`
- `Intent putExtra getLongExtra`

---

## Step 11.6: Make delivery swappable for the watch ⬜

**🎯 Goal**
Phone notifications are **one** way a nudge gets delivered, and the watch becomes another one later.

**🔍 Discover**
- **Fact:** an `interface` lets several classes do "the same job, differently."
- **Shape:**
  ```
  [interface] NudgeDelivery
       deliver(nudge)
  [class] PhoneNotificationDelivery implements NudgeDelivery
  [later]  WatchDelivery implements NudgeDelivery
  ```

**✅ Check**
The alarm receiver only talks to `NudgeDelivery`, never to `NotificationManager` directly.

**🌐 Google**
- `Java interface multiple implementations`
- `strategy pattern Java`

---

## Step 11.7: Torture test ⬜

**🎯 Goal**
Prove nudges survive Android's battery savers.

**🔍 Discover**
- **Force Doze:** `adb shell dumpsys deviceidle force-idle`
- **Samsung / Xiaomi** are known for killing alarms, so test on one if you can get one.

**✅ Check**
Nudges fire on time in Doze, after a reboot, and after a timezone change.

**🌐 Google**
- `adb dumpsys deviceidle force-idle`
- `dontkillmyapp`

---

## 🧰 Toolbox: Phase 11

### Concepts

- Notification channels
- Importance
- Runtime permissions
- Manifest permissions
- Exact alarms
- Doze
- `PendingIntent`
- `BroadcastReceiver`
- Intent filters
- Intent extras
- Notification actions
- Interface / strategy pattern

### Imports

- `android.app.NotificationChannel`
- `android.app.NotificationManager`
- `android.app.AlarmManager`
- `android.app.PendingIntent`
- `android.content.BroadcastReceiver`
- `android.content.Intent`
- `android.os.Build`
- `androidx.core.app.NotificationCompat`
- `androidx.core.app.NotificationManagerCompat`
- `androidx.activity.result.ActivityResultLauncher`
- `androidx.activity.result.contract.ActivityResultContracts`
- `android.Manifest`

---
---

# Phase 12 · ✨ Polish

**📍 Status:** Steps 12.1–12.4 ⬜

**The rule (README):** calm, readable, gentle. **The phone app is "done" at the end of this phase.**

---

## Step 12.1: Dark mode, large text, reduced motion ⬜

**🎯 Goal**
The app follows the phone's settings for theme, text size and animations.

**🔍 Discover**
- **Fact:** `MaterialApp` takes a `theme` **and** a `darkTheme`, and switches by itself.
- **Fact:** `MediaQuery` tells you the text scale and whether animations are turned down.
- **The dial's labels** have to grow with the text scale too, because `CustomPainter` doesn't do it for you.

**✅ Check**
Turn on dark mode, the biggest font and "remove animations" on the emulator, and nothing breaks or overlaps.

**🌐 Google**
- `Flutter darkTheme ThemeMode.system`
- `Flutter MediaQuery textScaler`
- `Flutter MediaQuery disableAnimations`

---

## Step 12.2: Calm palette with contrast ⬜

**🎯 Goal**
Neighbouring arcs are easy to tell apart, and text on any arc colour is readable.

**🔍 Discover**
- **Fact:** WCAG contrast ratios measure "readable." **4.5:1** is the usual bar for text.
- **The 8 tray colours** from Step 3.2 get checked in both light and dark.
- **Don't use colour alone:** the emoji already help.

**✅ Check**
Every tray colour passes a contrast checker against its label colour.

**🌐 Google**
- `WCAG contrast checker`
- `calm color palette accessible`
- `colorblind safe palette`

---

## Step 12.3: Gentle wording ⬜

**🎯 Goal**
**Never** make the user feel bad for falling behind.

**🔍 Discover**
- Go through every message string: errors, nudges, empty states.
- **Swap blame for options:** "You're behind" → "Want to skip or push this one?"
- **Keep all the strings in one place** so they're easy to review.

**✅ Check**
Read every string aloud. None of them sound like a disappointed parent.

**🌐 Google**
- `compassionate UX writing`
- `ADHD friendly app language`
- `Flutter localization strings arb`

---

## Step 12.4: Live with it for two weeks ⬜

**🎯 Goal**
Use OnArc as your actual planner before calling it done.

**✅ Check**
Two weeks of use, the problem list is worked through, and the README Phase 7 box is ticked.

---

## 🧰 Toolbox: Phase 12

### Concepts

- `ThemeData` · `ColorScheme`
- Light / dark themes
- `MediaQuery`
- Text scaling
- Reduced motion
- WCAG contrast
- Colour-blind safety
- UX writing
- String resources / localization

### Imports

- `package:flutter/material.dart`
- `package:flutter_localizations/flutter_localizations.dart`

---
---

# Phase 13 · ⌚ Watch *(Kotlin, after the phone is done)*

**📍 Status:** Steps 13.1–13.6 ⬜

**The rules (README):**
- **Same `applicationId` and signing key** as the phone app.
- The phone is the source of truth. The watch shows the plan and sends actions back.
- The watch schedules **its own** haptic alarms, so nudges still work away from the phone.

> Kotlin is fine here (GEMINI.md).

---

## Step 13.1: Add the `wear/` module ⬜

**🎯 Goal**
A Wear OS app inside the same project.

**🔍 Discover**
- **New module → Wear OS** in Android Studio.
- **`applicationId`** = `com.onarc.app`, exactly the same as the phone.
- **minSdk 30** *(Wear OS 3)*.

**✅ Check**
It runs on a Wear OS emulator.

**🌐 Google**
- `Android Studio add Wear OS module`
- `Wear OS same applicationId phone app`

---

## Step 13.2: Sync the plan ⬜

**🎯 Goal**
The phone pushes the `WatchPlan` JSON *(Step 6.2)*, and the watch sends Done / +5 / Skip back.

**🔍 Discover**

| Direction | Tool | Why |
|---|---|---|
| Phone → watch | **DataClient** | It's synced data that sticks around, even if the watch was off |
| Watch → phone | **MessageClient** | Quick one-off messages |

- **Phone side:** push a new plan whenever arcs, assignments or transitions change *(the same moments as Step 11.4)*.
- **Phone side:** `WatchDelivery implements NudgeDelivery` *(Step 11.6)*.

**✅ Check**
Change an arc on the phone, and the watch shows it within seconds.

**🌐 Google**
- `Wear OS DataClient putDataItem`
- `Wear OS MessageClient sendMessage`
- `WearableListenerService`

---

## Step 13.3: Main screen ⬜

**🎯 Goal**
The current arc and the time left, plus what's next, and a mini dial.

**🔍 Discover**
- **Compose for Wear OS** for the UI.
- **The watch needs its own small "now / next" logic** from the synced plan, the same rules as `NowFinder`.
- **The mini dial:** Compose `Canvas` with `drawArc`, the same maths as Step 10.2.

**✅ Check**
The watch shows the same current arc as the phone.

**🌐 Google**
- `Compose for Wear OS getting started`
- `Compose Canvas drawArc`
- `Wear OS round screen layout`

---

## Step 13.4: Haptic alarms on the watch ⬜

**🎯 Goal**
The watch buzzes for nudges by itself, even when the phone's out of range.

**🔍 Discover**
- **The same exact-alarm idea as Step 11.3**, scheduled from the synced plan.
- **Vibration patterns:** one for "coming up," one for "switch now."

**✅ Check**
Turn the phone's Bluetooth off, and the watch still buzzes on time.

**🌐 Google**
- `Wear OS AlarmManager exact alarm`
- `Android VibrationEffect createWaveform`

---

## Step 13.5: Tile + complication ⬜

**🎯 Goal**
OnArc on a watch face *(complication)* and in the swipe-through tiles.

**🔍 Discover**
- **Tile:** "now + next" at a glance.
- **Complication:** the current arc's emoji + the minutes left.

**✅ Check**
Both update when the current arc changes.

**🌐 Google**
- `Wear OS Tiles ProtoLayout`
- `Wear OS complication data source`

---

## Step 13.6: Ambient mode + battery ⬜

**🎯 Goal**
Dim, low-power display, without draining the battery.

**🔍 Discover**
- **Ambient mode:** fewer colours, no animation, update once a minute.
- Keep sync and redraws to a minimum.

**✅ Check**
A full day of wear doesn't flatten the battery.

**🌐 Google**
- `Wear OS ambient mode Compose`
- `AmbientLifecycleObserver`
- `Wear OS battery best practices`

---

## 🧰 Toolbox: Phase 13

### Concepts

- Wear OS module
- Same `applicationId` + signing
- Wearable Data Layer
- `DataClient` · `MessageClient`
- `WearableListenerService`
- Compose for Wear OS
- Compose `Canvas`
- Haptics / `VibrationEffect`
- Tiles · ProtoLayout
- Complications
- Ambient mode

### Imports

- `com.google.android.gms.wearable.DataClient`
- `com.google.android.gms.wearable.MessageClient`
- `com.google.android.gms.wearable.Wearable`
- `com.google.android.gms.wearable.WearableListenerService`
- `androidx.wear.compose.material3.*`
- `androidx.wear.tiles.*`
- `androidx.wear.protolayout.*`
- `androidx.wear.watchface.complications.datasource.*`
- `android.os.VibrationEffect`

---
---

# Phase 14 · ✅ Manual Checks

**📍 Status:** ⬜ *(run these before release, and again after big changes)*

- ⬜ Nudges fire on time with the screen off
- ⬜ Nudges still fire after a reboot
- ⬜ A full 24-hour arc (ending at minute 1440) works
- ⬜ DST changes are handled *(see the DST decision below)*
- ⬜ TalkBack can read the dial

---

## Step 14.1: Decide DST + timezone travel ⬜

**🎯 Goal**
README: **"Still to work out."** Pick the behaviour before the manual checks.

**🔍 Discover**
- **Fact:** on the spring-forward day the clock jumps from 2:00 to 3:00, so that day has **23 hours**. On the fall-back day, it has **25**.
- **Fact:** your arcs store **wall-clock minutes** *(540 = 9:00)*, not moments in time.
- **Fact:** the user's time zone gets saved in `Settings`, but nothing uses it yet. This decision says what it does.

| Question | Option A | Option B |
|---|---|---|
| An arc during the missing hour | It just runs short that day | Move it to after the jump |
| An arc during the doubled hour | It runs once *(the first time)* | It runs long |
| Flying to another timezone | Follow the phone's local time *(9:00 stays 9:00 wherever you are)* | Stay on home time |

**✅ Check**
3 answers written in the README.

**🌐 Google**
- `ZonedDateTime DST gap overlap Java`
- `wall clock time vs instant`
- `ZoneId systemDefault`

---

## 🧰 Toolbox: Phase 14

### Concepts

- DST gap / overlap
- Wall-clock time vs instant
- Time zones
- Manual test checklist

### Imports

- `java.time.ZonedDateTime`
- `java.time.ZoneId`
- `java.time.Instant`

---
---

# Phase 15 · 🚀 Release

**📍 Status:** Steps 15.1–15.6 ⬜

---

## Step 15.1: Make the release signing key ⬜

**🎯 Goal**
The key that proves updates come from you. The phone **and** the watch use it.

**🔍 Discover**
- Android Studio: **Build → Generate Signed App Bundle** walks you through making a keystore.
- **Back it up in 2 places. Never commit it. Never lose it.**
- Add the keystore's file type to `.gitignore`.

**✅ Check**
The keystore is backed up, and `git status` doesn't show it.

**🌐 Google**
- `Android generate upload key keystore`
- `Play upload key vs app signing key`

---

## Step 15.2: Play Console + Play App Signing ⬜

**🎯 Goal**
A developer account ($25), with Google holding the final signing key.

**🔍 Discover**
- **Fact:** with Play App Signing, your key becomes an **upload key**. If you lose it, Google can reset it.

**✅ Check**
The app exists in the Play Console, with Play App Signing turned on.

**🌐 Google**
- `Google Play Console create developer account`
- `Play App Signing enroll`

---

## Step 15.3: Store listing ⬜

**🎯 Goal**
Everything the store page needs.

**🔍 Discover**
- ⬜ Icon
- ⬜ Phone screenshots
- ⬜ Watch screenshots
- ⬜ Short + full description
- ⬜ Privacy policy URL
- ⬜ Data safety form *(v1 is local only, so this is mostly "nothing collected")*

**✅ Check**
The Play Console shows no missing listing items.

**🌐 Google**
- `Play Store data safety form`
- `free privacy policy hosting GitHub Pages`
- `Android adaptive icon`

---

## Step 15.4: Target the required API level ⬜

**🎯 Goal**
Play rejects apps that target an old Android version.

**🔍 Discover**
- **Check Play's current target API rule** against `targetSdk` in the Gradle file.

**✅ Check**
`targetSdk` meets or beats Play's current rule.

**🌐 Google**
- `Google Play target API level requirement`

---

## Step 15.5: Test the release build ⬜

**🎯 Goal**
The release build *(shrunk by R8)* works the same as debug.

**🔍 Discover**
- **Fact:** R8 renames and removes classes it thinks aren't used. Room and Gson find classes **by name**, so they can break.
- **Fact:** **keep rules** in `proguard-rules.pro` protect them.
- **Install the release build** and run every Phase 14 check again.

**✅ Check**
The release build saves, loads, exports JSON and fires nudges.

**🌐 Google**
- `R8 keep rules Room`
- `R8 keep rules Gson`
- `Android test release build locally`

---

## Step 15.6: Closed test → production ⬜

**🎯 Goal**
New accounts have to run a closed test before going public.

**🔍 Discover**
- **Check the current rules** for how many testers you need and for how long.
- Testers join through an opt-in link.

**✅ Check**
The closed test's requirements are met, and the app is released to production. 🎉

**🌐 Google**
- `Google Play closed testing requirement new developer accounts`

---

## 🧰 Toolbox: Phase 15

### Concepts

- Keystore
- Upload key vs app signing key
- App bundle (`.aab`)
- Store listing
- Privacy policy
- Data safety
- Target API level
- R8 / shrinking
- Keep rules
- Closed testing track
- Production track

### Files

- `proguard-rules.pro`
- `.gitignore`
- `app/build.gradle.kts`

---
---

# Phase 16 · 🤖 CI *(optional, any time)*

**📍 Status:** ⬜

## Step 16.1: Build + test on every push ⬜

**🎯 Goal**
GitHub builds OnArc and runs the tests every time you push, so a broken `main` gets caught.

**🔍 Discover**
- **A file at `.github/workflows/build.yml`** describes the steps.
- **Steps:** check out → set up Java → (set up Flutter) → build → test.

**✅ Check**
A green ✓ next to your commit on GitHub.

**🌐 Google**
- `GitHub Actions Android build gradle`
- `GitHub Actions setup-java`
- `subosito flutter-action`

## 🧰 Toolbox: Phase 16

### Concepts

- GitHub Actions
- Workflow YAML
- Jobs · steps
- Runners
