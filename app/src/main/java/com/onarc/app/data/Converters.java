package com.onarc.app.data;

import androidx.room.TypeConverter;
import java.time.LocalDate;

public class Converters {
     @TypeConverter
     public static Long fromLocalDate(LocalDate date) {
          if (date == null) {
               return null;
          }
          return date.toEpochDay();
     }

     @TypeConverter
     public static LocalDate toLocalDate(Long epochDay) {
          if (epochDay == null) {
               return null;
          }
          return LocalDate.ofEpochDay(epochDay);
     }
}