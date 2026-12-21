package com.onarc.app.engine;

import androidx.annotation.NonNull;

import java.time.LocalTime;

public class TimeGrid {
     public static final int GRID_STEP = 5;
     public static final int MINUTES_IN_DAY = 1440;
     public static final int MIN_ARC_MINUTES = 5;
     public static final int MAX_ARC_MINUTES = 1440;

     private TimeGrid() {
     }

     public static boolean isOnGrid(int minutes) {
          return minutes % GRID_STEP == 0;
     }

     public static int snapToGrid(int minutes) {
          minutes += GRID_STEP / 2;
          minutes /= GRID_STEP;
          minutes *= GRID_STEP;
          return minutes;
     }

     public static int toMinuteOfDay(@NonNull LocalTime time) {
          return time.toSecondOfDay() / 60;
     }

     public static LocalTime toLocalTime(int minute) {
          // 1440 = end-of-day midnight (LocalTime has no 24:00)
          if (minute == MINUTES_IN_DAY) {
               return LocalTime.MIDNIGHT;
          }
          return LocalTime.ofSecondOfDay(minute * 60L);
     }
}