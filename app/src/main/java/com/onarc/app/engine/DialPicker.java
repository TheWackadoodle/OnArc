package com.onarc.app.engine;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.onarc.app.data.DateDao;
import com.onarc.app.data.DateEntity;
import com.onarc.app.data.DialDao;
import com.onarc.app.data.DialEntity;
import com.onarc.app.data.OnArcDatabase;
import com.onarc.app.data.WeekdayDao;
import com.onarc.app.data.WeekdayEntity;
import java.time.LocalDate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DialPicker {

     private final ExecutorService executor =
               Executors.newSingleThreadExecutor();
     private final Handler mainHandler =
               new Handler(Looper.getMainLooper());
     private final DateDao dateDao;
     private final WeekdayDao weekdayDao;
     private final DialDao dialDao;

     public interface DialCallback {
          void onResult(Long dialId);
     }

     public DialPicker(Context context) {
          OnArcDatabase db = OnArcDatabase.getInstance(context);
          dateDao = db.dateDao();
          weekdayDao = db.weekdayDao();
          dialDao = db.dialDao();
     }

     private void postResult(DialCallback callback, Long dialId) {
          if (callback != null) {
               mainHandler.post(() -> callback.onResult(dialId));
          }
     }

     public void getDialIdForDate(LocalDate date, DialCallback callback) {
          executor.execute(() -> {
               if (date == null) {
                    postResult(callback, null);
                    return;
               }

               DateEntity dateRow = dateDao.getDateByDateSync(date);
               if (dateRow != null) {
                    postResult(callback, dateRow.getDialId());
                    return;
               }

               int weekdayId = date.getDayOfWeek().getValue();
               WeekdayEntity weekdayRow = weekdayDao.getWeekdayByIdSync(weekdayId);
               Long dialId = (weekdayRow != null) ? weekdayRow.getDialId() : null;
               if (dialId == null) {
                    DialEntity defaultDial = dialDao.getDefaultDialSync();
                    if (defaultDial != null) {
                         dialId = defaultDial.getDialId();
                    }
               }
               postResult(callback, dialId);
          });
     }
}