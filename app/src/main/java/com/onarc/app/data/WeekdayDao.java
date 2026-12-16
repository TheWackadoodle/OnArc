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

    @Query("SELECT  * FROM weekdays WHERE weekdayId = :weekdayId LIMIT 1")
    LiveData<WeekdayEntity> getWeekdayById(int weekdayId);

    @Query("SELECT  * FROM weekdays")
    LiveData<List<WeekdayEntity>> getAllWeekdays();

    @Query("SELECT  * FROM weekdays WHERE dialId = :dialId")
    LiveData<List<WeekdayEntity>> getWeekdaysByDialId(Long dialId);
}