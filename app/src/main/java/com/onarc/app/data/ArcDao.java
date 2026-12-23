package com.onarc.app.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ArcDao {

     @Insert
     void insert(ArcEntity arc);

     @Update
     void update(ArcEntity arc);

     @Delete
     void delete(ArcEntity arc);

     // Returns all arcs ordered chronologically by start minute across all Dials.
     @Query("SELECT * FROM arcs ORDER BY startMinute ASC")
     LiveData<List<ArcEntity>> getAllArcs();

     // Fetches a single arc by ID for editing or inspection.
     @Query("SELECT * FROM arcs WHERE arcId = :arcId LIMIT 1")
     LiveData<ArcEntity> getArcById(Long arcId);

     // Counts total arcs on a specific Dial to enforce the 288 arc limit per Dial.
     @Query("SELECT COUNT(arcId) FROM arcs WHERE dialId = :dialId")
     int getArcCount(long dialId);

     // Fetches all arcs on a specific Dial synchronously for validation on a background thread.
     @Query("SELECT * FROM arcs WHERE dialId = :dialId ORDER BY startMinute ASC")
     List<ArcEntity> getArcsForDialSync(Long dialId);
}