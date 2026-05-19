package com.example.timerserviceapp;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView textTimer;
    private Button buttonStartTimer, buttonStopTimer;

    private TimerForegroundService timerService;
    private boolean serviceConnected = false;

    private Handler uiHandler = new Handler();
    private Runnable timerUpdater;

    private final ServiceConnection timerConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TimerForegroundService.TimerBinder binder =
                    (TimerForegroundService.TimerBinder) service;

            timerService = binder.getService();
            serviceConnected = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            serviceConnected = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textTimer = findViewById(R.id.textTimer);
        buttonStartTimer = findViewById(R.id.buttonStartTimer);
        buttonStopTimer = findViewById(R.id.buttonStopTimer);

        buttonStartTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimerService();
            }
        });

        buttonStopTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimerService();
            }
        });

        timerUpdater = new Runnable() {
            @Override
            public void run() {
                if (serviceConnected && timerService != null) {
                    textTimer.setText(timerService.getCurrentTime());
                }

                uiHandler.postDelayed(this, 1000);
            }
        };

        uiHandler.post(timerUpdater);
    }

    private void startTimerService() {
        Intent intent = new Intent(this, TimerForegroundService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }

        bindService(intent, timerConnection, Context.BIND_AUTO_CREATE);
    }

    private void stopTimerService() {
        Intent intent = new Intent(this, TimerForegroundService.class);
        intent.setAction("ACTION_STOP_TIMER");

        stopService(intent);

        if (serviceConnected) {
            unbindService(timerConnection);
            serviceConnected = false;
        }

        textTimer.setText("00:00");
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacks(timerUpdater);

        if (serviceConnected) {
            unbindService(timerConnection);
        }

        super.onDestroy();
    }
}