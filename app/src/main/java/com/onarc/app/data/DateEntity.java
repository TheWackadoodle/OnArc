package com.onarc.app.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;
import java.time.LocalDate;

@Entity(tableName = "dates",
     foreignKeys = @ForeignKey(
               entity = DialEntity.class,
               parentColumns = {
                         "dialId",
               },
               childColumns = {
                         "dialId",
               },
               onDelete = ForeignKey.CASCADE
     ),
     indices = {
          @Index(value = {
               "dialId"})
     }
)

public class DateEntity {
    @PrimaryKey
    @NonNull
    private LocalDate date;
    private long dialId;

    public DateEntity() {
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public long getDialId() {
        return dialId;
    }

    public void setDialId(long dialId) {
        this.dialId = dialId;
    }
}
