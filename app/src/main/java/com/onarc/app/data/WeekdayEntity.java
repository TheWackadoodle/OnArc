package com.onarc.app.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "weekdays",
     foreignKeys = @ForeignKey(
               entity = DialEntity.class,
               parentColumns = {
                         "dialId",
               },
               childColumns = {
                         "dialId",
               },
               onDelete = ForeignKey.SET_NULL
     ),
     indices = {
          @Index(value = {
               "dialId"})
     }
)

public class WeekdayEntity {
    @PrimaryKey
    private int weekdayId;
    private Long dialId;

    public WeekdayEntity() {
    }

    public int getWeekdayId() {
        return weekdayId;
    }

     public void setWeekdayId(int weekdayId) {
          this.weekdayId = weekdayId;
     }

     public Long getDialId() {
          return dialId;
     }

     public void setDialId(Long dialId) {
          this.dialId = dialId;
     }
}