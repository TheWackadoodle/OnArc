package com.onarc.app.data;

import android.content.Context;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeekdayRep {
     private final ExecutorService executor =
               Executors.newSingleThreadExecutor();
     private final WeekdayDao weekdayDao;

     public WeekdayRep(Context context) {
          weekdayDao = OnArcDatabase.getInstance(context).weekdayDao();
     }

     public LiveData<List<WeekdayEntity>> getAllWeekdays() {
          return weekdayDao.getAllWeekdays();
     }

     public LiveData<WeekdayEntity> getWeekdayById(int weekdayId) {
          return weekdayDao.getWeekdayById(weekdayId);
     }

     public LiveData<List<WeekdayEntity>> getWeekdaysByDialId(Long dialId) {
          return weekdayDao.getWeekdaysByDialId(dialId);
     }

     public void insert(WeekdayEntity weekday) {
          executor.execute(() -> weekdayDao.insert(weekday));
     }

     public void update(WeekdayEntity weekday) {
          executor.execute(() -> weekdayDao.update(weekday));
     }


}
