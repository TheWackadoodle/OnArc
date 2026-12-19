package com.onarc.app.engine;

public class TrayPreset {
     private final String name;
     private final String emoji;
     private static int color;
     private static int durationMinutes = 60;

     public TrayPreset(String name, String emoji, int color, int iconColor) {
          this.name = name;
          this.emoji = emoji;
          this.color = color;
     }

     public String getName() {
          return name;
     }

     public int getColor() {
          return color;
     }

     public static int getIconColor() {
          return color;
     }

     public static String getEmoji(String s) {
          return s;
     }

     public static int getDurationMinutes() {
          return durationMinutes;
     }
}
