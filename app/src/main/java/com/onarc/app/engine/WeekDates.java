package com.onarc.app.engine;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

public final class WeekDates {

     private WeekDates() {
     }

     public static List<LocalDate> thisWeek(LocalDate today, DayOfWeek weekStartDay) {
          LocalDate start = today.with(TemporalAdjusters.previousOrSame(weekStartDay));
          List<LocalDate> days = new ArrayList<>();

          for (int i = 0; i < 7; i++) {
               days.add(start.plusDays(i));
          }

          return days;
     }
}