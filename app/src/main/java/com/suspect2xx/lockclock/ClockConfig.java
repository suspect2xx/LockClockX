package com.suspect2xx.lockclock;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import de.robv.android.xposed.XSharedPreferences;

public final class ClockConfig {

    public static final String PACKAGE_NAME = "com.suspect2xx.lockclock";
    public static final String PREFS_NAME = "lock_clock_prefs";

    public static final String STYLE_IOS = "ios_bold";
    public static final String STYLE_NOTHING = "nothing_dot";
    public static final String STYLE_STACKED = "stacked";
    public static final String STYLE_MINIMAL = "minimal_line";

    public static final String ALIGN_CENTER = "center";
    public static final String ALIGN_LEFT = "left";

    public static final String KEY_STYLE = "style";
    public static final String KEY_ALIGN = "align";
    public static final String KEY_COLOR = "accent_color";
    public static final String KEY_SCALE = "scale_percent";
    public static final String KEY_STRETCH = "stretch_percent";
    public static final String KEY_IS_24H = "is_24h";
    public static final String KEY_SHOW_DATE = "show_date";
    public static final String KEY_SHOW_BATTERY = "show_battery";
    public static final String KEY_AOD_BURN_IN = "aod_burn_in";
    public static final String KEY_USE_BUNDLED_FONT = "use_bundled_font";
    public static final String KEY_CUSTOM_TAG = "custom_tag";

    public String style = "oneplus_tall";
    public String align = ALIGN_CENTER;
    public int accentColor = Color.WHITE;
    public int scalePercent = 100;
    public int stretchPercent = 100;
    public boolean is24h = true;
    public boolean showDate = true;
    public boolean showBattery = true;
    public boolean aodBurnInShift = true;
    public boolean useBundledFont = true;
    public String customTag = "";

    public static ClockConfig loadFromXposed() {
        ClockConfig c = new ClockConfig();
        try {
            XSharedPreferences prefs = new XSharedPreferences(PACKAGE_NAME, PREFS_NAME);
            prefs.reload();
            c.style = prefs.getString(KEY_STYLE, STYLE_NOTHING);
            c.align = prefs.getString(KEY_ALIGN, ALIGN_CENTER);
            c.accentColor = prefs.getInt(KEY_COLOR, Color.WHITE);
            c.scalePercent = prefs.getInt(KEY_SCALE, 100);
            c.stretchPercent = prefs.getInt(KEY_STRETCH, 100);
            c.is24h = prefs.getBoolean(KEY_IS_24H, true);
            c.showDate = prefs.getBoolean(KEY_SHOW_DATE, true);
            c.showBattery = prefs.getBoolean(KEY_SHOW_BATTERY, true);
            c.aodBurnInShift = prefs.getBoolean(KEY_AOD_BURN_IN, true);
            c.useBundledFont = prefs.getBoolean(KEY_USE_BUNDLED_FONT, true);
            c.customTag = prefs.getString(KEY_CUSTOM_TAG, "");
        } catch (Throwable ignored) {
        }
        return c;
    }

    @SuppressLint("WorldReadableFiles")
    @SuppressWarnings("deprecation")
    public static SharedPreferences openPrefs(Context context) {
        try {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
        } catch (SecurityException ignored) {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static ClockConfig loadFromContext(Context context) {
        ClockConfig c = new ClockConfig();
        SharedPreferences prefs = openPrefs(context);
        c.style = prefs.getString(KEY_STYLE, STYLE_NOTHING);
        c.align = prefs.getString(KEY_ALIGN, ALIGN_CENTER);
        c.accentColor = prefs.getInt(KEY_COLOR, Color.WHITE);
        c.scalePercent = prefs.getInt(KEY_SCALE, 100);
        c.stretchPercent = prefs.getInt(KEY_STRETCH, 100);
        c.is24h = prefs.getBoolean(KEY_IS_24H, true);
        c.showDate = prefs.getBoolean(KEY_SHOW_DATE, true);
        c.showBattery = prefs.getBoolean(KEY_SHOW_BATTERY, true);
        c.aodBurnInShift = prefs.getBoolean(KEY_AOD_BURN_IN, true);
        c.useBundledFont = prefs.getBoolean(KEY_USE_BUNDLED_FONT, true);
        c.customTag = prefs.getString(KEY_CUSTOM_TAG, "");
        return c;
    }

    public void saveToContext(Context context) {
        openPrefs(context).edit()
                .putString(KEY_STYLE, style)
                .putString(KEY_ALIGN, align)
                .putInt(KEY_COLOR, accentColor)
                .putInt(KEY_SCALE, scalePercent)
                .putInt(KEY_STRETCH, stretchPercent)
                .putBoolean(KEY_IS_24H, is24h)
                .putBoolean(KEY_SHOW_DATE, showDate)
                .putBoolean(KEY_SHOW_BATTERY, showBattery)
                .putBoolean(KEY_AOD_BURN_IN, aodBurnInShift)
                .putBoolean(KEY_USE_BUNDLED_FONT, useBundledFont)
                .putString(KEY_CUSTOM_TAG, customTag != null ? customTag : "")
                .apply();
    }
}
