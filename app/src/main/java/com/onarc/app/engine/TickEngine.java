package com.onarc.app.engine;

import android.os.Handler;
import android.os.Looper;
import java.time.LocalDate;
import java.time.LocalTime;

public class TickEngine {

     public interface TickListener {
          void onTick(int nowMinute, LocalDate today);
          void onDateChanged(LocalDate newDate);
     }

     private final Handler handler = new Handler(Looper.getMainLooper());
     private final long intervalMs;
     private final TickListener listener;

     private LocalDate lastDate;
     private boolean running = false;

     private final Runnable tickRunnable = new Runnable() {
          @Override
          public void run() {
               LocalDate today = LocalDate.now();
               int nowMinute = TimeGrid.toMinuteOfDay(LocalTime.now());

               if (lastDate != null && !today.equals(lastDate)) {
                    lastDate = today;
                    if (listener != null) {
                         listener.onDateChanged(today);
                    }
               }

               if (listener != null) {
                    listener.onTick(nowMinute, today);
               }

               if (running) {
                    handler.postDelayed(this, intervalMs);
               }
          }
     };

     public TickEngine(long intervalMs, TickListener listener) {
          this.intervalMs = intervalMs;
          this.listener = listener;
     }

     public void start() {
          if (running) {
               return;
          }
          running = true;
          lastDate = LocalDate.now();
          handler.post(tickRunnable);
     }

     public void stop() {
          running = false;
          handler.removeCallbacks(tickRunnable);
     }
}