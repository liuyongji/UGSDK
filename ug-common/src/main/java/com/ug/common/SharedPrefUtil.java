package com.ug.common;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences 封装工具类
 */
public class SharedPrefUtil {

    private static final String SP_NAME = "ug_sdk_prefs";
    private static SharedPreferences sSharedPrefs;

    private static SharedPreferences getPrefs(Context context) {
        if (sSharedPrefs == null) {
            synchronized (SharedPrefUtil.class) {
                if (sSharedPrefs == null) {
                    sSharedPrefs = context.getApplicationContext()
                            .getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
                }
            }
        }
        return sSharedPrefs;
    }

    public static void putString(Context context, String key, String value) {
        getPrefs(context).edit().putString(key, value).apply();
    }

    public static String getString(Context context, String key, String defaultValue) {
        return getPrefs(context).getString(key, defaultValue);
    }

    public static void putInt(Context context, String key, int value) {
        getPrefs(context).edit().putInt(key, value).apply();
    }

    public static int getInt(Context context, String key, int defaultValue) {
        return getPrefs(context).getInt(key, defaultValue);
    }

    public static void putLong(Context context, String key, long value) {
        getPrefs(context).edit().putLong(key, value).apply();
    }

    public static long getLong(Context context, String key, long defaultValue) {
        return getPrefs(context).getLong(key, defaultValue);
    }

    public static void putBoolean(Context context, String key, boolean value) {
        getPrefs(context).edit().putBoolean(key, value).apply();
    }

    public static boolean getBoolean(Context context, String key, boolean defaultValue) {
        return getPrefs(context).getBoolean(key, defaultValue);
    }

    public static void remove(Context context, String key) {
        getPrefs(context).edit().remove(key).apply();
    }

    public static void clear(Context context) {
        getPrefs(context).edit().clear().apply();
    }

    public static boolean contains(Context context, String key) {
        return getPrefs(context).contains(key);
    }
}
