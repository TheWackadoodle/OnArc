package com.onarc.app.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {ArcEntity.class, DialEntity.class, WeekdayEntity.class}, version = 6, exportSchema = false)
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
}