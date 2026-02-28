package com.example.myapplication;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.BatteryManager;

import androidx.core.app.NotificationCompat;

public class BatteryReceiver extends BroadcastReceiver {

    public static boolean isPlaying = false;
    public static boolean chargingNotificationShown = false;
    public static MediaPlayer player;

    @Override
    public void onReceive(Context context, Intent intent) {

        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;

        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int batteryPercent = level * 100 / scale;

        int target = Prefs.getTriggerLevel(context);
        if (target == -1) return;

        boolean musicStoppedByUser = Prefs.isMusicStopped(context);

        // Charging notification
        if (isCharging && !chargingNotificationShown) {
            chargingNotificationShown = true;
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "battery_alarm_channel")
                    .setContentTitle("Phone Plugged In")
                    .setContentText("Current: " + batteryPercent + "%, Target: " + target + "%")
                    .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            nm.notify(2, builder.build());
        }

        // Trigger music if battery >= target and user has not stopped
        if (batteryPercent >= target && !isPlaying && !musicStoppedByUser) {
            isPlaying = true;

            String songUri = Prefs.getSongUri(context);
            if (songUri != null) {
                player = MediaPlayer.create(context, Uri.parse(songUri));
            } else {
                player = MediaPlayer.create(context, R.raw.alarm_sound);
            }
            player.setLooping(true);
            player.start();

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "battery_alarm_channel")
                    .setContentTitle("Battery Alarm Triggered!")
                    .setContentText("Battery: " + batteryPercent + "%, Target: " + target + "%")
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);

            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            nm.notify(3, builder.build());
        }

        if (!isCharging) chargingNotificationShown = false;

        // Stop music if battery < target
        if (batteryPercent < target && isPlaying) {
            isPlaying = false;
            if (player != null) {
                player.stop();
                player.release();
                player = null;
            }
        }
    }
}