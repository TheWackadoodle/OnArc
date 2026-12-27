package com.onarc.app.engine;

import com.onarc.app.data.ArcEntity;
import java.util.List;

public final class NowFinder {

     private NowFinder() {
     }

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