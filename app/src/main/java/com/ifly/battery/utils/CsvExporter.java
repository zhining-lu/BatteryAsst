package com.ifly.battery.utils;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import androidx.core.content.ContextCompat;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.litepal.LitePal;
import org.litepal.util.DBUtility;

/* loaded from: classes.dex */
public class CsvExporter {
    private static final String TAG = "CsvExport";
    /** 攒够多少行落一次盘：内存占用与总行数无关 */
    private static final int FLUSH_ROWS = 2000;
    private static final String EXPORT_DIR = "BatteryAsst";

    /**
     * 导出全部电压采样（不限时间段），一条采样一行：
     * <pre>
     * time,voltage
     * 2026-11-01 00:17:56.512,12.58
     * </pre>
     * Cursor 流式读取 + 分批写盘，7 天满量（约 120 万行）也不会 OOM。
     * 默认落盘到公共「下载」目录。
     *
     * @return 成功返回展示给用户的路径；没有数据或失败返回 null
     */
    public static String exportAll(Context context) {
        Cursor cursor = null;
        OutputStream stream = null;
        try {
            String table = DBUtility.getTableNameByClassName("com.ifly.battery.bean.VoltPoint");
            String sql = "select time, voltage from " + table + " order by time asc";
            SQLiteDatabase db = LitePal.getDatabase();
            if (db == null) {
                return null;
            }
            cursor = db.rawQuery(sql, null);
            if (cursor == null) {
                return null;
            }
            if (cursor.getCount() == 0) {
                return null;
            }

            String fileName = "battery_all_"
                    + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date())
                    + ".csv";

            String shownPath;
            if (Build.VERSION.SDK_INT >= 29) {
                // Android 10+：走 MediaStore，直接写公共下载目录，不需要任何存储权限
                ContentValues values = new ContentValues();
                values.put("_display_name", fileName);
                values.put("mime_type", "text/csv");
                values.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                ContentResolver resolver = context.getContentResolver();
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    return null;
                }
                stream = resolver.openOutputStream(uri);
                shownPath = "Download/" + fileName;
            } else if (ContextCompat.checkSelfPermission(context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == 0) {
                // Android 9 及以下 + 已授权：写公共下载目录
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (dir != null) {
                    dir.mkdirs();
                }
                File file = new File(dir, fileName);
                stream = new FileOutputStream(file);
                shownPath = file.getAbsolutePath();
            } else {
                // Android 9 及以下 + 未授权：退回应用专属目录
                File dir = new File(context.getExternalFilesDir(null), EXPORT_DIR);
                dir.mkdirs();
                File file = new File(dir, fileName);
                stream = new FileOutputStream(file);
                shownPath = file.getAbsolutePath();
            }
            if (stream == null) {
                return null;
            }

            BufferedOutputStream out = new BufferedOutputStream(stream, 65536);
            StringBuilder buf = new StringBuilder();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
            buf.append("time,voltage\n");

            int rows = 0;
            for (boolean has = cursor.moveToFirst(); has; has = cursor.moveToNext()) {
                buf.append(dateFormat.format(new Date(cursor.getLong(0))));
                buf.append(',');
                appendVoltage(buf, cursor.getFloat(1));
                buf.append('\n');
                rows++;
                if (rows >= FLUSH_ROWS) {
                    flushChunk(buf, out);
                    rows = 0;
                }
            }
            if (buf.length() > 0) {
                flushChunk(buf, out);
            }
            out.flush();
            out.close();
            return shownPath;
        } catch (Throwable t) {
            Log.e(TAG, Log.getStackTraceString(t));
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    /** 手写两位小数，比 DecimalFormat 快很多（120 万行时差距明显） */
    private static void appendVoltage(StringBuilder sb, float voltage) {
        int scaled = Math.round(voltage * 100.0f);
        sb.append(scaled / 100);
        sb.append('.');
        int fraction = Math.abs(scaled % 100);
        if (fraction < 10) {
            sb.append('0');
        }
        sb.append(fraction);
    }

    /** 缓冲区内容整体写出并清空 */
    private static void flushChunk(StringBuilder sb, OutputStream out) throws Exception {
        out.write(sb.toString().getBytes("UTF-8"));
        sb.setLength(0);
    }
}
