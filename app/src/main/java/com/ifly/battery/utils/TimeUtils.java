package com.ifly.battery.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes.dex */
public class TimeUtils {
    public static String dateStr(long j) {
        return new SimpleDateFormat(Utils.DAYFORMAT).format(new Date(j));
    }
}
