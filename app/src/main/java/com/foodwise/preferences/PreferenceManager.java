package com.foodwise.preferences;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME = "foodwise_preferences";

    private static final String KEY_DARK_THEME = "dark_theme";
    private static final String KEY_NOTIFY_DAYS = "notify_days";

    public static void saveDarkTheme(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply();
    }

    public static boolean isDarkThemeEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_DARK_THEME, false);
    }

    public static void saveNotifyDays(Context context, int days) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_NOTIFY_DAYS, days).apply();
    }

    public static int getNotifyDays(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_NOTIFY_DAYS, 7);
    }
}