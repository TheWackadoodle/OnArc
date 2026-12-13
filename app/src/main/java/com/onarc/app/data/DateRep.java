package com.onarc.app.data;

import android.content.Context;
import androidx.lifecycle.LiveData;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.database.sqlite.SQLiteConstraintException;


public class DateRep {
     private final ExecutorService executor =
               Executors.newSingleThreadExecutor();
     private final DateDao dateDao;

     public DateRep(Context context) {
          dateDao = OnArcDatabase.getInstance(context).dateDao();
     }

     public LiveData<List<DateEntity>> getDatesForDial(long dialId) {
          return dateDao.getDatesForDial(dialId);
     }

     public LiveData<DateEntity> getDateByDate(LocalDate date) {
          return dateDao.getDateByDate(date);
     }

     public interface InsertCallback {
          void done(boolean saved);
     }

     public void insert(DateEntity date, InsertCallback callback) {
          executor.execute(() -> {
               try {
                    dateDao.insert(date);
                    if (callback != null)
                         callback.done(true);
               } catch (SQLiteConstraintException e) {
                    if (callback != null)
                         callback.done(false);
               }
          });
     }

     public void delete(DateEntity date) {
          executor.execute(() -> dateDao.delete(date));
     }
}