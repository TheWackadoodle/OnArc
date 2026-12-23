package com.onarc.app.engine;

import com.onarc.app.data.ArcEntity;
import java.util.List;
import java.util.Objects;

public class ArcCheck {

     private ArcCheck() {
     }

     public static int ArcValidator(ArcEntity arc, List<ArcEntity> existingArcs) {
          if (arc == null) {
               return StatusCodes.ARC_NULL;
          } else if (arc.getName() == null) {
               return StatusCodes.ARC_NAME_NULL;
          } else if (arc.getName().isBlank()) {
               return StatusCodes.ARC_NAME_BLANK;
          } else if (arc.getStartMinute() < 0) {
               return StatusCodes.ARC_START_NEGATIVE;
          } else if (arc.getEndMinute() > TimeGrid.MINUTES_IN_DAY) {
               return StatusCodes.ARC_END_PAST_MIDNIGHT;
          } else if (arc.getEndMinute() == arc.getStartMinute()) {
               return StatusCodes.ARC_ZERO_LENGTH;
          } else if (arc.getEndMinute() < arc.getStartMinute()) {
               return StatusCodes.ARC_CROSSES_MIDNIGHT;
          } else if (!TimeGrid.isOnGrid(arc.getStartMinute())) {
               return StatusCodes.ARC_START_OFF_GRID;
          } else if (!TimeGrid.isOnGrid(arc.getEndMinute())) {
               return StatusCodes.ARC_END_OFF_GRID;
          } else if (arc.getEndMinute() - arc.getStartMinute() < TimeGrid.MIN_ARC_MINUTES) {
               return StatusCodes.ARC_TOO_SHORT;
          } else if (arc.getEndMinute() - arc.getStartMinute() > TimeGrid.MAX_ARC_MINUTES) {
               return StatusCodes.ARC_TOO_LONG;
          } else if (existingArcs != null) {
               for (ArcEntity existingArc : existingArcs) {
                    if ((arc.getArcId() == null || !arc.getArcId().equals(existingArc.getArcId()))
                              && Objects.equals(existingArc.getDialId(), arc.getDialId())) {
                         if (existingArc.getStartMinute() < arc.getEndMinute()
                                   && existingArc.getEndMinute() > arc.getStartMinute()) {
                              return StatusCodes.ARC_OVERLAPS;
                         }
                    }
               }
          }
          return StatusCodes.OK;
     }
}