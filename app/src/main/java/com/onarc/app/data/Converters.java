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
}