package com.example.myapplication;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class ChargerReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "battery_alarm_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_POWER_CONNECTED.equals(intent.getAction())) {

            int target = Prefs.getTriggerLevel(context);
            if (target == -1) target = 50;

            // Get current battery % using BatteryManager
            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            int batteryPercent = bm != null ? bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) : 0;

            // Show notification: charging started + current % + target %
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
                    .setContentTitle("Charging Started")
                    .setContentText("Current: " + batteryPercent + "%, Target: " + target + "%")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);

            NotificationManagerCompat nm = NotificationManagerCompat.from(context);
            nm.notify(3, builder.build());

            // Start AlarmService automatically if not running
            Intent serviceIntent = new Intent(context, AlarmService.class);
            context.startForegroundService(serviceIntent);
        }
    }
}