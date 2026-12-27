package com.onarc.app.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.onarc.app.engine.StatusCodes;
import java.time.DateTimeException;
import java.time.ZoneId;

public class SettingsRep {

     private static final String PREFS_NAME = "onarc_settings";

     // Keys: the name each setting is saved under
     private static final String KEY_TIME_FORMAT = "timeFormat";
     private static final String KEY_WEEKDAY_START = "weekdayStart";
     private static final String KEY_TIME_ZONE = "timeZone";
     private static final String KEY_AM_PM = "amPmToggle";
     private static final String KEY_SOUND = "soundToggle";
     private static final String KEY_HAPTIC = "hapticToggle";
     private static final String KEY_WEEK_NUMBERS = "weekNumbers";
     private static final String KEY_APP_LOCK = "appLockToggle";
     private static final String KEY_FONT_STYLE = "fontStyle";
     private static final String KEY_DATE_FORMAT = "dateFormat";
     private static final String KEY_NUDGE = "nudgeToggle";
     private static final String KEY_NUDGE_SOUND_TOGGLE = "nudgeSoundToggle";
     private static final String KEY_NUDGE_VIBRATION_TOGGLE = "nudgeVibrationToggle";
     private static final String KEY_NUDGE_MINUTES = "nudgeMinutesBefore";
     private static final String KEY_NUDGE_PATTERN = "nudgeVibrationPattern";
     private static final String KEY_NUDGE_SOUND = "nudgeSound";

     private final SharedPreferences prefs;

     public SettingsRep(Context context) {
          prefs = context.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
     }

     // --- Loading: anything not saved yet keeps its default ---

     public Settings getSettings() {
          Settings settings = new Settings();
          settings.setTimeFormat(prefs.getBoolean(KEY_TIME_FORMAT, settings.isTimeFormat()));
          settings.setWeekdayStart(prefs.getInt(KEY_WEEKDAY_START, settings.getWeekdayStart()));
          settings.setTimeZone(prefs.getString(KEY_TIME_ZONE, settings.getTimeZone()));
          settings.setAmPmToggle(prefs.getInt(KEY_AM_PM, settings.getAmPmToggle()));
          settings.setSoundToggle(prefs.getInt(KEY_SOUND, settings.getSoundToggle()));
          settings.setHapticToggle(prefs.getInt(KEY_HAPTIC, settings.getHapticToggle()));
          settings.setWeekNumbers(prefs.getInt(KEY_WEEK_NUMBERS, settings.getWeekNumbers()));
          settings.setAppLockToggle(prefs.getInt(KEY_APP_LOCK, settings.getAppLockToggle()));
          settings.setFontStyle(prefs.getInt(KEY_FONT_STYLE, settings.getFontStyle()));
          settings.setDateFormat(prefs.getInt(KEY_DATE_FORMAT, settings.getDateFormat()));
          return settings;
     }

     public NudgeSettings getNudgeSettings() {
          NudgeSettings nudges = new NudgeSettings();
          nudges.setNudgeToggle(prefs.getInt(KEY_NUDGE, nudges.getNudgeToggle()));
          nudges.setNudgeSoundToggle(prefs.getInt(KEY_NUDGE_SOUND_TOGGLE, nudges.getNudgeSoundToggle()));
          nudges.setNudgeVibrationToggle(prefs.getInt(KEY_NUDGE_VIBRATION_TOGGLE, nudges.getNudgeVibrationToggle()));
          nudges.setNudgeMinutesBefore(prefs.getInt(KEY_NUDGE_MINUTES, nudges.getNudgeMinutesBefore()));
          nudges.setNudgeVibrationPattern(prefs.getInt(KEY_NUDGE_PATTERN, nudges.getNudgeVibrationPattern()));
          nudges.setNudgeSound(prefs.getString(KEY_NUDGE_SOUND, nudges.getNudgeSound()));
          return nudges;
     }

     // --- Saving: app settings ---

     public int saveTimeFormat(boolean timeFormat) {
          prefs.edit().putBoolean(KEY_TIME_FORMAT, timeFormat).apply();
          return StatusCodes.OK;
     }

     public int saveWeekdayStart(int weekdayStart) {
          return saveInRange(KEY_WEEKDAY_START, weekdayStart, 1, 7,
                    StatusCodes.SETTING_INVALID_WEEK_START);
     }

     public int saveTimeZone(String timeZone) {
          if (timeZone == null) {
               return StatusCodes.SETTING_INVALID_CHOICE;
          }
          try {
               ZoneId.of(timeZone);     // Throws if the time zone isn't real
          } catch (DateTimeException e) {
               return StatusCodes.SETTING_INVALID_CHOICE;
          }
          prefs.edit().putString(KEY_TIME_ZONE, timeZone).apply();
          return StatusCodes.OK;
     }

     public int saveAmPmToggle(int amPmToggle) {
          return saveToggle(KEY_AM_PM, amPmToggle);
     }

     public int saveSoundToggle(int soundToggle) {
          return saveToggle(KEY_SOUND, soundToggle);
     }

     public int saveHapticToggle(int hapticToggle) {
          return saveToggle(KEY_HAPTIC, hapticToggle);
     }

     public int saveWeekNumbers(int weekNumbers) {
          return saveToggle(KEY_WEEK_NUMBERS, weekNumbers);
     }

     public int saveAppLockToggle(int appLockToggle) {
          return saveToggle(KEY_APP_LOCK, appLockToggle);
     }

     public int saveFontStyle(int fontStyle) {
          return saveInRange(KEY_FONT_STYLE, fontStyle, 0, Settings.MAX_FONT_STYLE,
                    StatusCodes.SETTING_INVALID_CHOICE);
     }

     public int saveDateFormat(int dateFormat) {
          return saveInRange(KEY_DATE_FORMAT, dateFormat, 0, Settings.MAX_DATE_FORMAT,
                    StatusCodes.SETTING_INVALID_CHOICE);
     }

     // --- Saving: nudge settings ---

     public int saveNudgeToggle(int nudgeToggle) {
          return saveToggle(KEY_NUDGE, nudgeToggle);
     }

     public int saveNudgeSoundToggle(int nudgeSoundToggle) {
          return saveToggle(KEY_NUDGE_SOUND_TOGGLE, nudgeSoundToggle);
     }

     public int saveNudgeVibrationToggle(int nudgeVibrationToggle) {
          return saveToggle(KEY_NUDGE_VIBRATION_TOGGLE, nudgeVibrationToggle);
     }

     public int saveNudgeMinutesBefore(int nudgeMinutesBefore) {
          return saveInRange(KEY_NUDGE_MINUTES, nudgeMinutesBefore,
                    0, NudgeSettings.MAX_MINUTES_BEFORE,
                    StatusCodes.SETTING_INVALID_NUDGE_MINUTES);
     }

     public int saveNudgeVibrationPattern(int nudgeVibrationPattern) {
          return saveInRange(KEY_NUDGE_PATTERN, nudgeVibrationPattern, 0, NudgeSettings.MAX_VIBRATION_PATTERN,
                    StatusCodes.SETTING_INVALID_CHOICE);
     }

     // Android's own sounds always have an address that starts with "content://"
     public int saveNudgeSound(String nudgeSound) {
          if (nudgeSound == null
                    || (!nudgeSound.isEmpty() && !nudgeSound.startsWith("content://"))) {
               return StatusCodes.SETTING_INVALID_CHOICE;
          }
          prefs.edit().putString(KEY_NUDGE_SOUND, nudgeSound).apply();
          return StatusCodes.OK;
     }

     // --- Shared checks ---

     private int saveToggle(String key, int value) {
          return saveInRange(key, value, 0, 1, StatusCodes.SETTING_INVALID_TOGGLE);
     }

     private int saveInRange(String key, int value, int min, int max, int errorCode) {
          if (value < min || value > max) {
               return errorCode;
          }
          prefs.edit().putInt(key, value).apply();
          return StatusCodes.OK;
     }
}
