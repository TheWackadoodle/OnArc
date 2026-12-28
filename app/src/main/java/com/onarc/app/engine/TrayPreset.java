package com.onarc.app.engine;

import com.onarc.app.data.ArcEntity;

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

     public static ArcEntity createArcEntity(TrayPreset preset, long dialId, int startMinute) {
          ArcEntity arc = new ArcEntity();
          arc.setDialId(dialId);
          arc.setName(preset.getName());
          arc.setEmoji(preset.getEmoji());
          arc.setColor(preset.getColor());
          arc.setStartMinute(startMinute);
          arc.setEndMinute(Math.min(startMinute + preset.getDurationMinutes(), TimeGrid.MINUTES_IN_DAY));
          arc.setDefault(false);
          return arc;
     }
}