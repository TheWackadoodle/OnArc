package com.onarc.app.engine;

import java.util.List;

public class TrayPresets {
     private static final List<TrayPreset> PRESETS = List.of(
               new TrayPreset("Sleep", "😴", 0xFF3F51B5, 60),
               new TrayPreset("Gym", "🏋️", 0xFF4CAF50, 60),
               new TrayPreset("Chores", "🧹", 0xFFFFD700, 120),
               new TrayPreset("Work", "💼", 0xFF1E90FF, 90),
               new TrayPreset("Commute", "🚗", 0xFF7CFC00, 30),
               new TrayPreset("Shopping", "🛍️", 0xFFFFE4B5, 60),
               new TrayPreset("Relationship", "💕", 0xFFFF69B4, 60),
               new TrayPreset("Food", "🍽️", 0xFFFFA500, 60)
     );

     public static List<TrayPreset> getPresets() {
          return PRESETS;
     }
}