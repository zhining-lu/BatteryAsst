package com.ifly.battery.utils;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes.dex */
public class SpUtils {
    private static SpUtils a;
    private final SharedPreferences b;

    private SpUtils(Context context) {
        this.b = context.getSharedPreferences("share_preferences", 0);
    }

    public static SpUtils getSp(Context context) {
        if (a == null) {
            synchronized (SpUtils.class) {
                if (a == null) {
                    a = new SpUtils(context);
                }
            }
        }
        return a;
    }

    public void put(String str, Object obj) {
        if (obj instanceof Integer) {
            this.b.edit().putInt(str, ((Integer) obj).intValue()).apply();
            return;
        }
        if (obj instanceof String) {
            this.b.edit().putString(str, (String) obj).apply();
            return;
        }
        if (obj instanceof Long) {
            this.b.edit().putLong(str, ((Long) obj).longValue()).apply();
        } else if (obj instanceof Float) {
            this.b.edit().putFloat(str, ((Float) obj).floatValue()).apply();
        } else if (obj instanceof Boolean) {
            this.b.edit().putBoolean(str, ((Boolean) obj).booleanValue()).apply();
        }
    }

    public int getInt(String str, int i) {
        return this.b.getInt(str, i);
    }

    public String getString(String str, String str2) {
        return this.b.getString(str, str2);
    }

    public long getLong(String str, long j) {
        return this.b.getLong(str, j);
    }

    public boolean getBoolean(String str, boolean z) {
        return this.b.getBoolean(str, z);
    }
}
