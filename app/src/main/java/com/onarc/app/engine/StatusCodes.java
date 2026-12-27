package com.onarc.app.engine;

public final class StatusCodes {
     // 1xx — Success
     public static final int OK = 100;


     // 2xx — Arc Validation (ArcValidator)

     // 20x Missing / Identity
     public static final int ARC_NULL = 200;
     public static final int ARC_NAME_NULL = 201;
     public static final int ARC_NAME_BLANK = 202;

     // 21x Day Bounds & Order
     public static final int ARC_START_NEGATIVE = 210;
     public static final int ARC_END_PAST_MIDNIGHT = 211;
     public static final int ARC_ZERO_LENGTH = 212;
     public static final int ARC_CROSSES_MIDNIGHT = 213;

     // 22x Grid & Duration
     public static final int ARC_START_OFF_GRID = 220;
     public static final int ARC_END_OFF_GRID = 221;
     public static final int ARC_TOO_SHORT = 222;
     public static final int ARC_TOO_LONG = 223;

     // 23x Collisions
     public static final int ARC_OVERLAPS = 230;


     // 3xx — Dials & Limits

     // 30x Identity
     public static final int DIAL_NULL = 300;
     public static final int DIAL_NAME_BLANK = 301;
     public static final int DIAL_NOT_FOUND = 302;

     // 31x Capacity Caps
     public static final int DIAL_LIMIT_REACHED = 310;
     public static final int ARC_LIMIT_REACHED = 311;

     // 32x Protection
     public static final int DIAL_DEFAULT_PROTECTED = 320;


     // 4xx — Weekdays & Date Assignments

     // 40x Weekdays
     public static final int WEEKDAY_OUT_OF_RANGE = 400;
     public static final int WEEKDAY_UNASSIGNED = 401;

     // 41x Dates
     public static final int DATE_ENTITY_NULL = 410;
     public static final int DATE_VALUE_NULL = 411;
     public static final int DATE_INVALID_DIAL_ID = 412;

     // 42x Warnings
     public static final int DATE_ASSIGNMENTS_EXIST = 420;


     // 5xx — Database & SQLite (Room)

     // 50x SQLite Failures
     public static final int DB_SQLITE_ERROR = 500;
     public static final int DB_FOREIGN_KEY_FAILED = 501;
     public static final int DB_UNIQUE_CONFLICT = 502;

     // 51x Threading
     public static final int DB_MAIN_THREAD_BLOCKED = 510;


     // 6xx — Presets, Transitions & JSON

     // 60x Presets
     public static final int PRESET_NULL = 600;

     // 61x Transitions (Done / Skip / +5 min)
     public static final int TRANSITION_NO_ACTIVE_ARC = 610;
     public static final int TRANSITION_EXTEND_OVERLAPS = 611;
     public static final int TRANSITION_EXTEND_PAST_MIDNIGHT = 612;

     // 62x JSON
     public static final int JSON_ENCODE_FAILED = 620;
     public static final int JSON_DECODE_FAILED = 621;


     // 7xx — Settings, Permissions & Nudges

     // 70x Settings
     public static final int SETTING_INVALID_WEEK_START = 700;
     public static final int SETTING_INVALID_TOGGLE = 701;
     public static final int SETTING_INVALID_NUDGE_MINUTES = 702;
     public static final int SETTING_INVALID_CHOICE = 703;

     // 71x Android Permissions
     public static final int PERM_NOTIFICATIONS_DENIED = 710;
     public static final int PERM_EXACT_ALARM_DENIED = 711;

     // 72x Alarms
     public static final int NUDGE_SCHEDULE_FAILED = 720;


     // 8xx — Pigeon Bridge & Wear OS Watch

     // 80x Bridge
     public static final int BRIDGE_INVALID_ARGS = 800;

     // 81x Watch
     public static final int WATCH_NOT_CONNECTED = 810;
     public static final int WATCH_SYNC_FAILED = 811;


     // 9xx — Catch-All
     public static final int UNKNOWN_ERROR = 900;
}
