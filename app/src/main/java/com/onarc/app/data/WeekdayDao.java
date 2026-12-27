package com.onarc.app.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface WeekdayDao {

     @Insert
     void insert(WeekdayEntity weekday);

     @Update
     void update(WeekdayEntity weekday);

     // Fetches the Dial assignment for a specific day of the week (1=Mon ... 7=Sun).
     @Query("SELECT  * FROM weekdays WHERE weekdayId = :weekdayId LIMIT 1")
     LiveData<WeekdayEntity> getWeekdayById(int weekdayId);

     // Returns all 7 weekday assignments for the weekly overview.
     @Query("SELECT  * FROM weekdays")
     LiveData<List<WeekdayEntity>> getAllWeekdays();

     // Fetches all weekdays currently assigned to a specific Dial.
     @Query("SELECT  * FROM weekdays WHERE dialId = :dialId")
     LiveData<List<WeekdayEntity>> getWeekdaysByDialId(Long dialId);

     @Query("SELECT * FROM weekdays WHERE weekdayId = :weekdayId LIMIT 1")
     WeekdayEntity getWeekdayByIdSync(int weekdayId);

     @Query("UPDATE weekdays SET dialId = :dialId WHERE dialId IS NULL")
     void updateUnassignedWeekdays(Long dialId);
}