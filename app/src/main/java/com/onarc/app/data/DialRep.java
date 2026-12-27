package com.onarc.app.data;

import android.content.Context;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Handler;
import android.os.Looper;

public class DialRep {

     private final ExecutorService executor =
               Executors.newSingleThreadExecutor();
     private final Handler mainHandler =
               new Handler(Looper.getMainLooper());
     private final DialDao dialDao;

     public DialRep(Context context) {
          dialDao = OnArcDatabase.getInstance(context).dialDao();
     }

     private void postResult(InsertCallback callback, boolean saved) {
          if (callback != null) {
               mainHandler.post(() -> callback.done(saved));
          }
     }

     public LiveData<List<DialEntity>> getAllDials() {
          return dialDao.getAllDials();
     }

     public LiveData<DialEntity> getDialById(Long dialId) {
          return dialDao.getDialById(dialId);
     }

     public LiveData<DialEntity> getDefaultDial() {
          return dialDao.getDefaultDial();
     }

     public LiveData<List<ArcEntity>> getArcsForDial(Long dialId) {
          return dialDao.getArcsForDial(dialId);
     }

     public interface InsertCallback {
          void done(boolean saved);
     }

     public void insert(DialEntity dial, InsertCallback callback) {
          executor.execute(() -> {
               int avalDials = dialDao.getDialCount();
               if (avalDials < 99) {
                    try {
                         dialDao.insert(dial);
                         postResult(callback, true);
                    } catch (SQLiteConstraintException e) {
                         postResult(callback, false);
                    }
               } else {
                    postResult(callback, false);
               }
          });
     }

     public void update(DialEntity dial) {
          executor.execute(() -> {
               dialDao.update(dial);
          });
     }

     public void delete(DialEntity dial) {
          executor.execute(() -> dialDao.delete(dial));
     }
}