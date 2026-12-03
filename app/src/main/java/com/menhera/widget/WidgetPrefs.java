package com.menhera.widget;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 小组件配置存取（SharedPreferences）。
 * 键名与反编译产物保持一致，覆盖安装后旧配置可直接沿用。
 */
final class WidgetPrefs {

    static final int COLOR_WHITE = 0;
    static final int COLOR_BLACK = 1;

    private static final String PREFS = "MenheraWidgetPrefs";
    private static final String K_IDX = "idx_";
    private static final String K_SHOW = "showTime_";
    private static final String K_COLOR = "timeColor_";
    private static final String K_CFG = "cfg_";
    private static final String K_RANDOM = "click_rand";
    private static final String K_CYCLE_ON = "cycle_on";
    private static final String K_CYCLE_MIN = "cycle_min";
    private static final String K_EDIT_BTN = "edit_btn_on";
    private static final String K_LAST_CYCLE = "last_cycle_at";
    private static final String K_HOUR24 = "hour24";

    private final SharedPreferences sp;

    WidgetPrefs(Context ctx) {
        sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---- per-widget ----

    int getIndex(int appWidgetId, int total) {
        int idx = sp.getInt(K_IDX + appWidgetId, 0);
        if (total > 0 && idx >= 0 && idx < total) return idx;
        return 0;
    }

    void setIndex(int appWidgetId, int index) {
        sp.edit().putInt(K_IDX + appWidgetId, index).apply();
    }

    boolean getShowTime(int appWidgetId, boolean def) {
        return sp.getBoolean(K_SHOW + appWidgetId, def);
    }

    void setShowTime(int appWidgetId, boolean show) {
        sp.edit().putBoolean(K_SHOW + appWidgetId, show).apply();
    }

    int getTimeColor(int appWidgetId) {
        return sp.getInt(K_COLOR + appWidgetId, COLOR_WHITE);
    }

    void setTimeColor(int appWidgetId, int color) {
        sp.edit().putInt(K_COLOR + appWidgetId, color).apply();
    }

    boolean isConfigured(int appWidgetId) {
        return sp.getBoolean(K_CFG + appWidgetId, false);
    }

    void setConfigured(int appWidgetId, boolean configured) {
        sp.edit().putBoolean(K_CFG + appWidgetId, configured).apply();
    }

    // ---- global ----

    boolean isRandom() {
        return sp.getBoolean(K_RANDOM, false);
    }

    void setRandom(boolean random) {
        sp.edit().putBoolean(K_RANDOM, random).apply();
    }

    boolean isCycleEnabled() {
        return sp.getBoolean(K_CYCLE_ON, false);
    }

    void setCycleEnabled(boolean enabled) {
        sp.edit().putBoolean(K_CYCLE_ON, enabled).apply();
    }

    int getCycleIntervalMin() {
        return sp.getInt(K_CYCLE_MIN, 30);
    }

    void setCycleIntervalMin(int minutes) {
        sp.edit().putInt(K_CYCLE_MIN, minutes).apply();
    }

    boolean isEditButtonEnabled() {
        return sp.getBoolean(K_EDIT_BTN, false);
    }

    void setEditButtonEnabled(boolean enabled) {
        sp.edit().putBoolean(K_EDIT_BTN, enabled).apply();
    }

    long getLastCycleAt() {
        return sp.getLong(K_LAST_CYCLE, 0L);
    }

    void setLastCycleAt(long timeMs) {
        sp.edit().putLong(K_LAST_CYCLE, timeMs).apply();
    }

    boolean is24Hour() {
        return sp.getBoolean(K_HOUR24, true);
    }

    void set24Hour(boolean hour24) {
        sp.edit().putBoolean(K_HOUR24, hour24).apply();
    }
}
