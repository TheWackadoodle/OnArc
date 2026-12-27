package com.onarc.app.data;

import java.time.ZoneId;


public class Settings {
     public static final int MAX_FONT_STYLE = 5;      // Highest font style number below
     public static final int MAX_DATE_FORMAT = 3;     // Highest date format number below

     private boolean timeFormat;                                                      // true = 12-hour format, false = 24-hour format
     private int WeekdayStart = 1;                                                       //Days of the week, Monday = 1 ... Sunday = 7
     private String timeZone = ZoneId.systemDefault().getId();    //Time zone set based on the system's timezone
     private int amPmToggle = 0;                                                       // Shows "AM" or "PM" on Dial when relevant, 0 = off, 1 = on
     private int soundToggle = 1;                                                         // Toggles app sounds, 0 = off, 1 = on
     private int hapticToggle = 1;                                                         // Toggles haptic feedback, 0 = off, 1 = on
     private int weekNumbers = 1;                                                      // Toggles week numbers, 0 = off, 1 = on
     private int appLockToggle = 0;                                                     // Toggles app lock, 0 = off, 1 = on

     /*Toggles font style,
     0 = system default
     1 = Android Roboto
     2 = Atkinson Hyperlegible
      3 = D-Din
      4 = Lexend
      5 = Open Dyslexic*/
     private int fontStyle = 1;

     /*Toggles date format,
     0 = 12/26/2026
     1 = 26/12/2026
     2 = 2026-12-26
     3 = Dec 26, 2026*/
     private int dateFormat = 0;

     // --- Getters & Setters ---

     public boolean isTimeFormat() {
          return timeFormat;
     }

     public void setTimeFormat(boolean timeFormat) {
          this.timeFormat = timeFormat;
     }

     public int getWeekdayStart() {
          return WeekdayStart;
     }

     public void setWeekdayStart(int weekdayStart) {
          this.WeekdayStart = weekdayStart;
     }

     public String getTimeZone() {
          return timeZone;
     }

     public void setTimeZone(String timeZone) {
          this.timeZone = timeZone;
     }

     public int getAmPmToggle() {
          return amPmToggle;
     }

     public void setAmPmToggle(int amPmToggle) {
          this.amPmToggle = amPmToggle;
     }

     public int getSoundToggle() {
          return soundToggle;
     }

     public void setSoundToggle(int soundToggle) {
          this.soundToggle = soundToggle;
     }

     public int getHapticToggle() {
          return hapticToggle;
     }

     public void setHapticToggle(int hapticToggle) {
          this.hapticToggle = hapticToggle;
     }

     public int getWeekNumbers() {
          return weekNumbers;
     }

     public void setWeekNumbers(int weekNumbers) {
          this.weekNumbers = weekNumbers;
     }

     public int getAppLockToggle() {
          return appLockToggle;
     }

     public void setAppLockToggle(int appLockToggle) {
          this.appLockToggle = appLockToggle;
     }

     public int getFontStyle() {
          return fontStyle;
     }

     public void setFontStyle(int fontStyle) {
          this.fontStyle = fontStyle;
     }

     public int getDateFormat() {
          return dateFormat;
     }

     public void setDateFormat(int dateFormat) {
          this.dateFormat = dateFormat;
     }
}
