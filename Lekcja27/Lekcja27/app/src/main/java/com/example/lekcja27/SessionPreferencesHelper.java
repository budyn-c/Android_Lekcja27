package com.example.lekcja27;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SessionPreferencesHelper {
    private static final String PREFS_NAME = "study_prefs";
    private static final String KEY_MINUTES = "session_minutes";
    private static final String KEY_REMINDERS = "reminders_enabled";
    private static final String KEY_ADAPTIVE = "adaptive_break";
    private static final String KEY_HISTORY = "session_history";

    private final SharedPreferences prefs;

    public SessionPreferencesHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSessionMinutes(int minutes) {
        prefs.edit().putInt(KEY_MINUTES, minutes).apply();
    }

    public int loadSessionMinutes() {
        return prefs.getInt(KEY_MINUTES, 45);
    }

    public void saveRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMINDERS, enabled).apply();
    }

    public boolean loadRemindersEnabled() {
        return prefs.getBoolean(KEY_REMINDERS, false);
    }

    public void saveAdaptiveBreak(boolean enabled) {
        prefs.edit().putBoolean(KEY_ADAPTIVE, enabled).apply();
    }

    public boolean loadAdaptiveBreak() {
        return prefs.getBoolean(KEY_ADAPTIVE, false);
    }

    public void addToHistory(int minutes) {
        String historyStr = prefs.getString(KEY_HISTORY, "");
        List<String> list = new ArrayList<>();
        if (!historyStr.isEmpty()) {
            list.addAll(Arrays.asList(historyStr.split(",")));
        }

        list.add(String.valueOf(minutes));
        if (list.size() > 5) list.remove(0);

        prefs.edit().putString(KEY_HISTORY, TextUtils.join(",", list)).apply();
    }

    public double getAverageHistory() {
        String historyStr = prefs.getString(KEY_HISTORY, "");
        if (historyStr.isEmpty()) return 0.0;

        String[] parts = historyStr.split(",");
        double sum = 0;
        for (String s : parts) sum += Integer.parseInt(s);
        return sum / parts.length;
    }
}