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
     * time,voltage,source
     * 2026-11-01 15:44:53.123 +0800,12.58,BLE:AA:BB:CC:DD:EE:01
     * 2026-11-01 15:44:53.623 +0800,12.61,SIM
     * </pre>
     * time 是完整的本地时间（日期 + 时分秒 + 毫秒 + 时区偏移），source 标明该条数据的来源
     * （真机 BLE 带设备 MAC，无设备演示模式为 SIM，加字段前的历史数据为 UNKNOWN）。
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
            SQLiteDatabase db = LitePal.getDatabase();
            if (db == null) {
                return null;
            }
            // 老库可能还没升级出 source 列，缺列时退回两列导出，别让整次导出失败
            boolean hasSource = hasColumn(db, table, "source");
            String sql = "select time, voltage" + (hasSource ? ", source" : "")
                    + " from " + table + " order by time asc";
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
            // 完整时间：日期 + 时分秒 + 毫秒 + 时区（Z 输出 +0800 这种形式，API 21 也认）
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US);
            buf.append("time,voltage").append(hasSource ? ",source" : "").append('\n');

            int rows = 0;
            for (boolean has = cursor.moveToFirst(); has; has = cursor.moveToNext()) {
                buf.append(dateFormat.format(new Date(cursor.getLong(0))));
                buf.append(',');
                appendVoltage(buf, cursor.getFloat(1));
                if (hasSource) {
                    buf.append(',');
                    appendCsvField(buf, cursor.getString(2));
                }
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

    /** 表里是否已经有这一列（老库未升级时用来降级导出） */
    private static boolean hasColumn(SQLiteDatabase db, String table, String column) {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("pragma table_info(" + table + ")", null);
            if (cursor == null) {
                return false;
            }
            int nameIndex = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (column.equalsIgnoreCase(cursor.getString(nameIndex))) {
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, Log.getStackTraceString(t));
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return false;
    }

    /** 数据来源等文本列：空值输出 UNKNOWN，含逗号/引号/换行时按 CSV 规则加引号 */
    private static void appendCsvField(StringBuilder sb, String value) {
        if (value == null || value.trim().length() == 0) {
            sb.append("UNKNOWN");
            return;
        }
        if (value.indexOf(',') < 0 && value.indexOf('"') < 0
                && value.indexOf('\n') < 0 && value.indexOf('\r') < 0) {
            sb.append(value);
            return;
        }
        sb.append('"').append(value.replace("\"", "\"\"")).append('"');
    }

    /** 缓冲区内容整体写出并清空 */
    private static void flushChunk(StringBuilder sb, OutputStream out) throws Exception {
        out.write(sb.toString().getBytes("UTF-8"));
        sb.setLength(0);
    }
}
