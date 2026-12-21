package com.onarc.app.engine;

import java.time.LocalTime;

public class TimeGrid {
     public static final int GRID_STEP = 5;
     public static final int MINUTES_IN_DAY = 1440;
     public static final int MIN_ARC_MINUTES = 5;
     public static final int MAX_ARC_MINUTES = 1440;
     public static int angleMinutes;

     private TimeGrid() {}

     public static boolean isOnGrid(int minutes) {
          return minutes % GRID_STEP == 0;
     }

     public static int arcToMinutes(int minutes) {
          minutes += GRID_STEP / 2;
          minutes /= GRID_STEP;
          minutes *= GRID_STEP;
          return minutes;
     }
}