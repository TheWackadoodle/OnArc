package com.onarc.app.engine;

import java.util.List;
import java.util.ArrayList;

public class TrayPresets {
     private static final List<TrayPreset> PRESETS = List.of(
               "Sleep",
               "Gym",
               "Chores",
               "Work",
               "Commute",
               "Shopping",
               "Relationship",
               "Food");

     public static List<TrayPreset> getPresets() {
          return new ArrayList<>(PRESETS);
     }
}