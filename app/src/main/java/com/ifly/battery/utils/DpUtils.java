package com.ifly.battery.utils;

import android.content.Context;

/* loaded from: classes.dex */
public class DpUtils {
    public static int a(Context context, float f) {
        return (int) ((context.getResources().getDisplayMetrics().scaledDensity * f) + 0.5f);
    }

    public static int a(Context context, float f, boolean z) {
        float f2;
        if (z) {
            f2 = context.getResources().getDisplayMetrics().density;
        } else {
            f2 = context.getResources().getDisplayMetrics().scaledDensity;
        }
        return (int) ((f2 * f) + 0.5f);
    }

    public static int b(Context context, float f) {
        return (int) ((context.getResources().getDisplayMetrics().scaledDensity * f) + 0.5f);
    }
}
