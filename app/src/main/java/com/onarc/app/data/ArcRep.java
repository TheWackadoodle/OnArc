package com.onarc.app.data;

import java.util.List;
import android.content.Context;
import androidx.lifecycle.LiveData;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import android.database.sqlite.SQLiteConstraintException;

public class ArcRep {

     private final ExecutorService executor =
               Executors.newSingleThreadExecutor();
     private final ArcDao arcDao;

     public ArcRep(Context context) {
          arcDao = OnArcDatabase.getInstance(context).arcDao();
     }

     public LiveData<List<ArcEntity>> getAllArcs() {
          return arcDao.getAllArcs();
     }

     public void insert(ArcEntity arc, DialRep.InsertCallback callback) {
          executor.execute(() -> {
          int avalArcs = arcDao.getArcCount(arc.getDialId());
          if (avalArcs < 288) {
               try {
                    arcDao.insert(arc);
                    if (callback != null)
                         callback.done(true);
               } catch (SQLiteConstraintException e) {
                    if (callback != null)
                         callback.done(false);
               }
          } else if (callback != null)
               callback.done(false);
          });
     }

     public LiveData<ArcEntity> getArcById(Long arcId) {
          return arcDao.getArcById(arcId);
     }

     public void update(ArcEntity arc) {
          executor.execute(() -> arcDao.update(arc));
     }

     public void delete(ArcEntity arc) {
          executor.execute(() -> arcDao.delete(arc));
     }
}