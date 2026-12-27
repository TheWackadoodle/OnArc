package com.onarc.app.data;

public class NudgeSettings {
     public static final int MAX_MINUTES_BEFORE = 60;         // Longest lead time allowed
     public static final int MAX_VIBRATION_PATTERN = 3;       // Highest pattern number below

     private int nudgeToggle = 1;                // Master switch for all nudges, 0 = off, 1 = on
     private int nudgeSoundToggle = 1;           // Toggles sound for nudges, 0 = off, 1 = on
     private int nudgeVibrationToggle = 1;       // Toggles vibration for nudges, 0 = off, 1 = on
     private int nudgeMinutesBefore = 5;         // Default lead time in minutes, 0 to 60

     /*Vibration pattern, from Android's built-in effects,
     0 = click
     1 = double click
     2 = heavy click
     3 = tick*/
     private int nudgeVibrationPattern = 0;

     // Address of the Android sound the user picked, "" = the phone's default notification sound
     private String nudgeSound = "";

     // --- Getters & Setters ---

     public int getNudgeToggle() {
          return nudgeToggle;
     }

     public void setNudgeToggle(int nudgeToggle) {
          this.nudgeToggle = nudgeToggle;
     }

     public int getNudgeSoundToggle() {
          return nudgeSoundToggle;
     }

     public void setNudgeSoundToggle(int nudgeSoundToggle) {
          this.nudgeSoundToggle = nudgeSoundToggle;
     }

     public int getNudgeVibrationToggle() {
          return nudgeVibrationToggle;
     }

     public void setNudgeVibrationToggle(int nudgeVibrationToggle) {
          this.nudgeVibrationToggle = nudgeVibrationToggle;
     }

     public int getNudgeMinutesBefore() {
          return nudgeMinutesBefore;
     }

     public void setNudgeMinutesBefore(int nudgeMinutesBefore) {
          this.nudgeMinutesBefore = nudgeMinutesBefore;
     }

     public int getNudgeVibrationPattern() {
          return nudgeVibrationPattern;
     }

     public void setNudgeVibrationPattern(int nudgeVibrationPattern) {
          this.nudgeVibrationPattern = nudgeVibrationPattern;
     }

     public String getNudgeSound() {
          return nudgeSound;
     }

     public void setNudgeSound(String nudgeSound) {
          this.nudgeSound = nudgeSound;
     }
}
