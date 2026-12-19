package com.onarc.app.engine;

public class TrayPreset {
     private final String name;
     private final String emoji;
     private final int color;
     private final int durationMinutes;

     public TrayPreset(String name, String emoji, int color, int durationMinutes) {
          this.name = name;
          this.emoji = emoji;
          this.color = color;
          this.durationMinutes = durationMinutes;
     }

     public String getName() {
          return name;
     }

     public String getEmoji() {
          return emoji;
     }

     public int getColor() {
          return color;
     }

     public int getDurationMinutes() {
          return durationMinutes;
     }
}