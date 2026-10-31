package com.ifly.battery.utils;

import android.util.Log;

/* loaded from: classes.dex */
public class LogUtils {
    private static final String CUSTOM_TAG = "----";
    private static final String TAG = "TC";
    public static boolean isDebug = true;

    private LogUtils() {
        throw new UnsupportedOperationException("cannot be instantiated");
    }

    public static void i(String str) {
        if (isDebug) {
            Log.i(TAG, CUSTOM_TAG + str);
        }
    }

    public static void d(String str) {
        if (isDebug) {
            Log.d(TAG, CUSTOM_TAG + str);
        }
    }

    public static void e(String str) {
        if (isDebug) {
            Log.e(TAG, CUSTOM_TAG + str);
        }
    }

    public static void v(String str) {
        if (isDebug) {
            Log.v(TAG, CUSTOM_TAG + str);
        }
    }

    public static void i(String str, String str2) {
        if (isDebug) {
            Log.i(str, CUSTOM_TAG + str2);
        }
    }

    public static void d(String str, String str2) {
        if (isDebug) {
            Log.d(str, CUSTOM_TAG + str2);
        }
    }

    public static void e(String str, String str2) {
        if (isDebug) {
            Log.e("BEWT-" + str, CUSTOM_TAG + str2);
        }
    }

    public static void v(String str, String str2) {
        if (isDebug) {
            Log.v(str, CUSTOM_TAG + str2);
        }
    }
}
