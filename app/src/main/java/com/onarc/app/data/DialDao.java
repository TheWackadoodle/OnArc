package com.onarc.app.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.time.LocalDate;
import java.util.List;

@Dao
public interface DialDao {

     @Insert
     long insert(DialEntity dial);

     @Update
     void update(DialEntity dial);

     @Delete
     void delete(DialEntity dial);

     // Returns all Dials alphabetized by name for selection lists.
     @Query("SELECT * FROM dials ORDER BY name ASC")
     LiveData<List<DialEntity>> getAllDials();

     // Fetches a single Dial by ID for loading into the editor.
     @Query("SELECT * FROM dials WHERE dialId = :dialId LIMIT 1")
     LiveData<DialEntity> getDialById(Long dialId);

     @Query("SELECT * FROM dates WHERE date = :date LIMIT 1")
     DateEntity getDateByDateSync(LocalDate date);

     // Gets the shipped default Dial used when no date or weekday Dial is assigned.
     @Query("SELECT * FROM dials WHERE isDefault = 1 LIMIT 1")
     LiveData<DialEntity> getDefaultDial();

     // Fetches all arcs belonging to a Dial, ordered chronologically by start minute.
     @Query("SELECT * FROM arcs WHERE dialId = :dialId ORDER BY startMinute ASC")
     LiveData<List<ArcEntity>> getArcsForDial(Long dialId);

     // Counts total Dials to enforce the 99 Dial limit before inserting.
     @Query("SELECT COUNT(dialId) FROM dials")
     int getDialCount();
}