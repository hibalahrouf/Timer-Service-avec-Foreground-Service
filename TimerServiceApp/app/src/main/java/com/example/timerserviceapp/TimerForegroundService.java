package com.example.timerserviceapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TimerForegroundService extends Service {

    private final IBinder serviceBinder = new TimerBinder();

    private int elapsedSeconds = 0;
    private boolean timerActive = false;

    private ScheduledExecutorService timerExecutor;
    private NotificationManager notifManager;

    private static final int TIMER_NOTIFICATION_ID = 2025;
    private static final String CHANNEL_ID = "timer_service_channel";

    public class TimerBinder extends Binder {
        public TimerForegroundService getService() {
            return TimerForegroundService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        notifManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        createTimerChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        String action = intent != null ? intent.getAction() : null;

        if ("ACTION_STOP_TIMER".equals(action)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if (!timerActive) {
            timerActive = true;
            startForeground(TIMER_NOTIFICATION_ID, buildTimerNotification());
            startTimerLoop();
        }

        return START_STICKY;
    }

    private void startTimerLoop() {
        timerExecutor = Executors.newSingleThreadScheduledExecutor();

        timerExecutor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                elapsedSeconds++;
                refreshNotification();
            }
        }, 0, 1, TimeUnit.SECONDS);
    }

    private void createTimerChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Timer Background Service",
                    NotificationManager.IMPORTANCE_LOW
            );

            notifManager.createNotificationChannel(channel);
        }
    }

    private Notification buildTimerNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Timer is running")
                .setContentText("Elapsed time: " + formatElapsedTime(elapsedSeconds))
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void refreshNotification() {
        notifManager.notify(TIMER_NOTIFICATION_ID, buildTimerNotification());
    }

    private String formatElapsedTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        return String.format("%02d:%02d", minutes, seconds);
    }

    public String getCurrentTime() {
        return formatElapsedTime(elapsedSeconds);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return serviceBinder;
    }

    @Override
    public void onDestroy() {
        timerActive = false;

        if (timerExecutor != null) {
            timerExecutor.shutdown();
        }

        stopForeground(true);
        super.onDestroy();
    }
}