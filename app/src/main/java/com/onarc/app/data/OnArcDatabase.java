package com.onarc.app.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


@Database(entities = {ArcEntity.class, DialEntity.class, WeekdayEntity.class, DateEntity.class}, version = 7, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class OnArcDatabase extends RoomDatabase {
     private static OnArcDatabase instance;

     public static synchronized OnArcDatabase getInstance(Context context) {
          if (instance == null) {
               instance = Room.databaseBuilder(context.getApplicationContext(),
                                   OnArcDatabase.class, "onarc_database")
                         .fallbackToDestructiveMigration(true)
                         .addCallback(new RoomDatabase.Callback() {
                              @Override
                              public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                   super.onCreate(db);
                                   seedDefaults();
                              }

                              @Override
                              public void onDestructiveMigration(@NonNull SupportSQLiteDatabase db) {
                                   super.onDestructiveMigration(db);
                                   seedDefaults();
                              }

                              private void seedDefaults() {
                                   ExecutorService seedExecutor = Executors.newSingleThreadExecutor();
                                   seedExecutor.execute(() -> {
                                        DialEntity defaultDial = new DialEntity();
                                        defaultDial.setName("Default");
                                        defaultDial.setDefault(true);
                                        long dialId = instance.dialDao().insert(defaultDial);

                                        for (int day = 1; day <= 7; day++) {
                                             WeekdayEntity weekday = new WeekdayEntity();
                                             weekday.setWeekdayId(day);
                                             weekday.setDialId(dialId);
                                             instance.weekdayDao().insert(weekday);
                                        }
                                   });
                                   seedExecutor.shutdown();
                              }
                         })
                         .build();
          }
          return instance;
     }

     public abstract ArcDao arcDao();

     public abstract DialDao dialDao();

     public abstract WeekdayDao weekdayDao();

     public abstract DateDao dateDao();
}