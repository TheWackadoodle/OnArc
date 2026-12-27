package com.onarc.app.data;

import java.time.ZoneId;


public class Settings {
     private boolean timeFormat;                                                      // true = 12-hour format, false = 24-hour format
     private int WeekdayStart = 1;                                                       //Days of the week, Monday = 1 ... Sunday = 7
     private String timeZone = ZoneId.systemDefault().getId();    //Time zone set based on the system's timezone
     private int amPmToggle = 0;                                                       // Shows "AM" or "PM" on Dial when relevant, 0 = off, 1 = on
     private int soundToggle = 1;                                                         // Toggles app sounds, 0 = off, 1 = on
     private int hapticToggle = 1;                                                         // Toggles haptic feedback, 0 = off, 1 = on
     private int weekNumbers = 1;                                                      // Toggles week numbers, 0 = off, 1 = on
     private int appLockToggle = 1;                                                     // Toggles app lock, 0 = off, 1 = on

     /*Toggles font style,
     0 = system default
     1 = Android Roboto
     2 = Atkinson Hyperlegible
      3 = D-Din
      4 = Lexend
      5 = Open Dyslexic*/
     private int fontStyle = 1;
     //Moth-balled Time and Date formats
}