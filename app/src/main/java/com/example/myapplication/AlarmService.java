package com.example.myapplication;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

public class AlarmService extends Service {

    private BatteryReceiver receiver;
    private static final String CHANNEL_ID = "battery_alarm_channel";

    private BroadcastReceiver updateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int newTarget = intent.getIntExtra("target", 50);
            updateForegroundNotification(newTarget);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();

        int target = Prefs.getTriggerLevel(this);
        if (target == -1) target = 50;
        updateForegroundNotification(target);

        receiver = new BatteryReceiver();
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(receiver, filter);

        registerReceiver(updateReceiver, new IntentFilter("com.example.myapplication.UPDATE_TARGET"));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try { unregisterReceiver(receiver); } catch (Exception ignored) {}
        try { unregisterReceiver(updateReceiver); } catch (Exception ignored) {}
        if (BatteryReceiver.isPlaying && BatteryReceiver.player != null) {
            BatteryReceiver.player.stop();
            BatteryReceiver.player.release();
            BatteryReceiver.player = null;
            BatteryReceiver.isPlaying = false;
        }
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Battery Alarm Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }
    }

    private void updateForegroundNotification(int target) {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Battery Alarm Active")
                .setContentText("Service running. Target: " + target + "%")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setOngoing(true)
                .build();
        startForeground(1, notification);
    }
}