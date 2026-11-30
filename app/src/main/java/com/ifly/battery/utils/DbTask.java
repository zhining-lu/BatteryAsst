package com.ifly.battery.utils;

import android.util.Log;

/**
 * 一个"后台查库 + 主线程更新界面"的异步任务。
 * <p>
 * 电压每 500ms 来一条，每条都会触发各页面重新查库。如果每来一条就往队列里塞一个查询，
 * 队列只会越排越长（尤其切换页面时 EventBus 会把攒下的 sticky 事件一次性投递）。
 * DbTask 同一时刻只允许自己有一个实例在跑：执行期间再来的请求合并成一次，
 * 跑完后补跑一遍（latest-wins），队列里最多只会排一个本任务的查询。
 * <p>
 * 结果在主线程回调；回调里抛的异常只记日志（与原来 EventBus 吞掉异常的行为一致）。
 * 回调里请自行判断 Fragment / Activity 是否还挂着。
 * 必须在主线程调用 {@link #request()}。
 */
public final class DbTask<T> {
    private static final String TAG = "DbTask";

    /** 后台线程里执行的工作 */
    public interface Work<T> {
        T run() throws Exception;
    }

    /** 主线程里处理结果（result 可能为 null） */
    public interface Done<T> {
        void onResult(T result);
    }

    private final Work<T> work;
    private final Done<T> done;
    private boolean running;
    private boolean rerun;

    public DbTask(Work<T> work, Done<T> done) {
        this.work = work;
        this.done = done;
    }

    /** 请求执行一次；正在执行时再调用会被合并成执行完后的补跑 */
    public void request() {
        if (this.running) {
            this.rerun = true;
            return;
        }
        this.running = true;
        DbExecutor.execute(this::runInBackground);
    }

    private void runInBackground() {
        final T result;
        try {
            result = this.work.run();
        } catch (Throwable t) {
            Log.e(TAG, Log.getStackTraceString(t));
            DbExecutor.post(this::finish);
            return;
        }
        DbExecutor.post(() -> deliver(result));
    }

    private void deliver(T result) {
        try {
            this.done.onResult(result);
        } catch (Throwable t) {
            Log.e(TAG, Log.getStackTraceString(t));
        }
        finish();
    }

    private void finish() {
        this.running = false;
        if (this.rerun) {
            this.rerun = false;
            request();
        }
    }
}
