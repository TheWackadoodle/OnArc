package com.onarc.app.engine;

import com.onarc.app.data.Settings;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class TimeDateFormat {

     private TimeDateFormat() {
     }

     // 540 becomes "9:00 AM", "9:00" or "09:00". Minute 1440 shows as midnight.
     public static String formatMinute(int minute, Settings settings) {
          String pattern;
          if (!settings.isTimeFormat()) {
               pattern = "HH:mm";
          } else if (settings.getAmPmToggle() == 1) {
               pattern = "h:mm a";
          } else {
               pattern = "h:mm";
          }
          return TimeGrid.toLocalTime(minute)
                    .format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()));
     }

     public static String formatDate(LocalDate date, Settings settings) {
          String pattern;
          switch (settings.getDateFormat()) {
               case 1:
                    pattern = "dd/MM/yyyy";
                    break;
               case 2:
                    pattern = "yyyy-MM-dd";
                    break;
               case 3:
                    pattern = "MMM d, yyyy";
                    break;
               default:
                    pattern = "MM/dd/yyyy";
                    break;
          }
          return date.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()));
     }
}
