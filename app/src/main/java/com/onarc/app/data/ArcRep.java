package com.onarc.app.data;

import java.util.List;
import android.content.Context;
import androidx.lifecycle.LiveData;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Handler;
import android.os.Looper;
import com.onarc.app.engine.ArcCheck;
import com.onarc.app.engine.StatusCodes;

public class ArcRep {

     private final ExecutorService executor =
               Executors.newSingleThreadExecutor();

     private final Handler mainHandler =
               new Handler(Looper.getMainLooper());

     public interface StatusCallback {
          void onResult(int statusCode);
     }

     private final ArcDao arcDao;

     public ArcRep(Context context) {
          arcDao = OnArcDatabase.getInstance(context).arcDao();
     }

     private void postResult(StatusCallback callback, int statusCode) {
          if (callback != null) {
               mainHandler.post(() -> callback.onResult(statusCode));
          }
     }

     public LiveData<List<ArcEntity>> getAllArcs() {
          return arcDao.getAllArcs();
     }

     public void insert(ArcEntity arc, StatusCallback callback) {
          executor.execute(() -> {
               if (arc == null) {
                    postResult(callback, StatusCodes.ARC_NULL);
                    return;
               }
               if (arc.getDialId() == null) {
                    postResult(callback, StatusCodes.DIAL_NOT_FOUND);
                    return;
               }

               List<ArcEntity> existingArcs = arcDao.getArcsForDialSync(arc.getDialId());
               int result = ArcCheck.ArcValidator(arc, existingArcs);
               if (result != StatusCodes.OK) {
                    postResult(callback, result);
                    return;
               }

               try {
                    arcDao.insert(arc);
                    postResult(callback, StatusCodes.OK);
               } catch (SQLiteConstraintException e) {
                    postResult(callback, StatusCodes.DB_FOREIGN_KEY_FAILED);
               }
          });
     }

     public void update(ArcEntity arc, StatusCallback callback) {
          executor.execute(() -> {
               if (arc == null) {
                    postResult(callback, StatusCodes.ARC_NULL);
                    return;
               }
               if (arc.getDialId() == null) {
                    postResult(callback, StatusCodes.DIAL_NOT_FOUND);
                    return;
               }

               List<ArcEntity> existingArcs = arcDao.getArcsForDialSync(arc.getDialId());
               int result = ArcCheck.ArcValidator(arc, existingArcs);
               if (result != StatusCodes.OK) {
                    postResult(callback, result);
                    return;
               }

               try {
                    arcDao.update(arc);
                    postResult(callback, StatusCodes.OK);
               } catch (SQLiteConstraintException e) {
                    postResult(callback, StatusCodes.DB_FOREIGN_KEY_FAILED);
               }
          });
     }

//     public void insert(ArcEntity arc, DialRep.InsertCallback callback) {
//          executor.execute(() -> {
//          int avalArcs = arcDao.getArcCount(arc.getDialId());
//          if (avalArcs < 288) {
//               try {
//                    arcDao.insert(arc);
//                    if (callback != null)
//                         callback.done(true);
//               } catch (SQLiteConstraintException e) {
//                    if (callback != null)
//                         callback.done(false);
//               }
//          } else if (callback != null)
//               callback.done(false);
//          });
//     }

     public LiveData<ArcEntity> getArcById(Long arcId) {
          return arcDao.getArcById(arcId);
     }

     public void delete(ArcEntity arc) {
          executor.execute(() -> arcDao.delete(arc));
     }
}