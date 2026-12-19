package com.onarc.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import androidx.lifecycle.LiveData;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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

     public void hasDateAssignments(
               long dialId,
               java.util.function.Consumer<Boolean> callback) {
          android.os.Handler mainHandler =
                    new android.os.Handler(android.os.Looper.getMainLooper());

          executor.execute(() -> {
               int count = dateDao.getDateCountForDial(dialId);
               boolean hasAssignments = count > 0;

               if (callback != null) {
                    mainHandler.post(() -> callback.accept(hasAssignments));
               }
          });
     }

     private enum InsertCallbackOutcomes {
          SUCCESS,
          FAILURE,
          INVALID_DATE,
          DUPLICATE,
          MISSING_DATA,
          UNKNOWN
     }

     public void insert(
               DateEntity date,
               java.util.function.Consumer<InsertCallbackOutcomes> callback) {
          android.os.Handler mainHandler =
                    new android.os.Handler(android.os.Looper.getMainLooper());

          executor.execute(() -> {
               InsertCallbackOutcomes outcome;

               if (date == null
                         || date.getDialId() <= 0
                         || date.getDate() == null) {
                    outcome = InsertCallbackOutcomes.MISSING_DATA;
               } else {
                    try {
                         dateDao.insert(date);
                         outcome = InsertCallbackOutcomes.SUCCESS;
                    } catch (DateTimeParseException e) {
                         outcome = InsertCallbackOutcomes.INVALID_DATE;
                    } catch (SQLiteConstraintException e) {
                         outcome = InsertCallbackOutcomes.DUPLICATE;
                    } catch (android.database.sqlite.SQLiteException e) {
                         outcome = InsertCallbackOutcomes.FAILURE;
                    } catch (Exception e) {
                         outcome = InsertCallbackOutcomes.UNKNOWN;
                    }
               }

               if (callback != null) {
                    InsertCallbackOutcomes finalOutcome = outcome;
                    mainHandler.post(() -> callback.accept(finalOutcome));
               }
          });
     }

     public void delete(DateEntity date) {
          executor.execute(() -> dateDao.delete(date));
     }
}