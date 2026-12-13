package com.onarc.app.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {ArcEntity.class, DialEntity.class, WeekdayEntity.class, DateEntity.class}, version = 7, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class OnArcDatabase extends RoomDatabase {
     private static OnArcDatabase instance;

     public static synchronized OnArcDatabase getInstance(Context context) {
          if (instance == null) {
               instance = Room.databaseBuilder(context.getApplicationContext(),
                    OnArcDatabase.class, "onarc_database")
                    .fallbackToDestructiveMigration(true)
                    .build();
          }
          return instance;
     }

     public abstract ArcDao arcDao();

     public abstract DialDao dialDao();

     public abstract WeekdayDao weekdayDao();

     public abstract DateDao dateDao();
}