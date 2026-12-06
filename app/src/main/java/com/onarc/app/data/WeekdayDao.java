package com.onarc.app.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

public interface WeekdayDao {
    @Insert
    void insert(WeekdayEntity weekday);

    @Update
    void update(WeekdayEntity weekday);

    @Delete
    void delete(WeekdayEntity weekday);

    @Query("SELECT * FROM weekdays")
    LiveData<List<WeekdayEntity>> getAllWeekdays();

    @Query("SELECT * FROM weekdays WHERE dialId = :dialId")
    LiveData<List<WeekdayEntity>> getWeekdaysByDialId(Long dialId);
}