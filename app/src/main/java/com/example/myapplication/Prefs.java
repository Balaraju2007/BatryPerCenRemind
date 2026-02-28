package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    private static final String PREF_NAME = "BatteryAlarmPrefs";
    private static final String KEY_LEVEL = "trigger_level";
    private static final String KEY_SONG_URI = "song_uri";
    private static final String KEY_MUSIC_STOPPED = "musicStoppedByUser";

    public static void saveTriggerLevel(Context context, int level) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_LEVEL, level)
                .apply();
    }

    public static int getTriggerLevel(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_LEVEL, -1);
    }

    public static void saveSongUri(Context context, String uri) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SONG_URI, uri)
                .apply();
    }

    public static String getSongUri(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_SONG_URI, null);
    }

    public static void setMusicStopped(Context context, boolean stopped) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_MUSIC_STOPPED, stopped)
                .apply();
    }

    public static boolean isMusicStopped(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_MUSIC_STOPPED, false);
    }
}