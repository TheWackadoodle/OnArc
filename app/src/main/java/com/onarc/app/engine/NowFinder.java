package com.onarc.app.engine;

import com.onarc.app.data.ArcEntity;
import java.util.List;

public final class NowFinder {

     private NowFinder() {
     }

     // Returns the arc happening right now, or null if you're in a gap.
     public static ArcEntity findCurrent(List<ArcEntity> arcs, int nowMinute) {
          if (arcs == null) {
               return null;
          }
          for (ArcEntity arc : arcs) {
               if (arc.getStartMinute() <= nowMinute && nowMinute < arc.getEndMinute()) {
                    return arc;
               }
          }
          return null;
     }

     // Returns the next upcoming arc (assumes arcs are sorted by startMinute ASC), or null if none left today.
     public static ArcEntity findNext(List<ArcEntity> arcs, int nowMinute) {
          if (arcs == null) {
               return null;
          }
          for (ArcEntity arc : arcs) {
               if (arc.getStartMinute() > nowMinute) {
                    return arc;
               }
          }
          return null;
     }

     public static int minutesLeft(ArcEntity current, int nowMinute) {
          if (current == null) {
               return 0;
          }
          return current.getEndMinute() - nowMinute;
     }

     public static int minutesUntil(ArcEntity next, int nowMinute) {
          if (next == null) {
               return 0;
          }
          return next.getStartMinute() - nowMinute;
     }
}