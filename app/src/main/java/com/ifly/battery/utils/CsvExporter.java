package com.ifly.battery.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import com.ifly.battery.bean.VoltPoint;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class CsvExporter {
    public static String export(Context context, long j, long j2) {
        if (j2 > j) {
            j2 += 3600000;
        }
        List find = DataSupport.where("time > ? and time < ?", String.valueOf(j), String.valueOf(j2)).order("time asc").find(VoltPoint.class);
        if (find == null || find.size() == 0) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("time,voltage\n");
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
        DecimalFormat decimalFormat = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        int size = find.size();
        for (int i = 0; i < size; i++) {
            VoltPoint point = (VoltPoint) find.get(i);
            sb.append(simpleDateFormat.format(new Date(point.time)));
            sb.append(",");
            sb.append(decimalFormat.format(point.voltage));
            sb.append("\n");
        }
        return writeFile(context, "battery_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(j)) + ".csv", sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String writeFile(Context context, String str, byte[] bArr) {
        OutputStream openOutputStream;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                File file = new File(context.getExternalFilesDir(null), "BatteryAsst");
                file.mkdirs();
                File file2 = new File(file, str);
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                fileOutputStream.write(bArr);
                fileOutputStream.flush();
                fileOutputStream.close();
                return file2.getAbsolutePath();
            }
            ContentValues contentValues = new ContentValues();
            contentValues.put("_display_name", str);
            contentValues.put("mime_type", "text/csv");
            contentValues.put("relative_path", Environment.DIRECTORY_DOWNLOADS + "/BatteryAsst");
            ContentResolver contentResolver = context.getContentResolver();
            Uri insert = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if (insert != null || (openOutputStream = contentResolver.openOutputStream(insert)) != null) {
                return null;
            }
            openOutputStream.write(bArr);
            openOutputStream.flush();
            openOutputStream.close();
            return "Download/BatteryAsst/" + str;
        } catch (Throwable unused) {
            return null;
        }
    }
}
