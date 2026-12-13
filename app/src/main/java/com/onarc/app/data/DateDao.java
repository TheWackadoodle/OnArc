package com.onarc.app.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.time.LocalDate;
import java.util.List;

@Dao
public interface DateDao {
     @Insert(onConflict = OnConflictStrategy.REPLACE)
     void insert(DateEntity date);

     @Delete
     void delete(DateEntity date);

     @Query("SELECT * FROM dates WHERE dialId = :dialId")
     LiveData<List<DateEntity>> getDatesForDial(long dialId);

     @Query("SELECT * FROM dates WHERE date = :date")
     LiveData<DateEntity> getDateByDate(LocalDate date);

     @Query("SELECT COUNT(*) FROM dates WHERE dialId = :dialId")
     int getDateCountForDial(long dialId);
}