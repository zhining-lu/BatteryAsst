package com.ifly.battery.utils;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.ifly.battery.bean.VoltPoint;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.litepal.LitePal;
import org.litepal.util.DBUtility;

/**
 * 数据库专用单线程执行器。
 * <p>
 * 所有 VoltPoint / Record 的读写都排到这一条后台线程上，按入队顺序串行执行：
 * <ul>
 *   <li>主线程不再被 SQLite 卡住（以前每 500ms 一条数据要在主线程做 5 次查询 + 1 次写入）；</li>
 *   <li>"先 save 再 post 事件、事件里再查库"的先后顺序天然成立：save 先入队，
 *       事件里排进来的查询后执行，一定查得到刚落的这一条。</li>
 * </ul>
 * 不要换成多线程池：多条线程并发读写同一个库会带来 "database is locked" 和读写乱序。
 */
public final class DbExecutor {
    private static final String TAG = "DbExecutor";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "battery-db");
        // 数据库是后台杂务，别跟界面渲染抢 CPU
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        return thread;
    });

    private DbExecutor() {
    }

    /** 把数据库操作排到后台串行执行。任务抛异常只记日志，不让后台线程把进程带崩。 */
    public static void execute(Runnable task) {
        EXECUTOR.execute(() -> {
            try {
                task.run();
            } catch (Throwable t) {
                Log.e(TAG, Log.getStackTraceString(t));
            }
        });
    }

    /** 回到主线程 */
    public static void post(Runnable runnable) {
        MAIN.post(runnable);
    }

    /** VoltPoint 的表名（LitePal 默认取类名） */
    public static String voltPointTable() {
        return DBUtility.getTableNameByClassName(VoltPoint.class.getName());
    }

    /**
     * 给 voltpoint.time 建索引（幂等，老库新库都适用）。
     * <p>
     * 全部查询和"删 7 天前数据"都是按 time 范围过滤，没有索引时每次都是全表扫描；
     * 连续记录一周约 120 万行，每 500ms 扫 5 遍就是界面卡顿的来源。
     * LitePal 2.0.0 本身不支持在 litepal.xml 里声明索引，所以在这里手动建。
     */
    public static void ensureVoltPointIndex() {
        String table = voltPointTable();
        LitePal.getDatabase().execSQL(
                "CREATE INDEX IF NOT EXISTS index_" + table + "_time ON " + table + "(time)");
    }
}
