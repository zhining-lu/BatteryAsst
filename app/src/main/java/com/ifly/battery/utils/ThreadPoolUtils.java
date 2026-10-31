package com.ifly.battery.utils;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
public class ThreadPoolUtils {
    private static ThreadPoolUtils instence;
    private int CORE_POOL_SIZE;
    private int CPU_COUNT;
    private final int KEEP_ALIVE_TIME;
    private int MAX_POOL_SIZE;
    private ThreadPoolExecutor mThreadPool;
    private ThreadFactory threadFactory;
    private LinkedBlockingQueue workQueue;

    private static synchronized ThreadPoolUtils getInstence() {
        ThreadPoolUtils threadPoolUtils;
        synchronized (ThreadPoolUtils.class) {
            if (instence == null) {
                instence = new ThreadPoolUtils();
            }
            threadPoolUtils = instence;
        }
        return threadPoolUtils;
    }

    private ThreadPoolUtils() {
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        this.CPU_COUNT = availableProcessors;
        this.CORE_POOL_SIZE = Math.max(2, Math.min(availableProcessors - 1, 4));
        this.MAX_POOL_SIZE = 16;
        this.KEEP_ALIVE_TIME = 3000;
        this.workQueue = new LinkedBlockingQueue();
        this.threadFactory = new ThreadFactory() { // from class: com.ifly.battery.utils.ThreadPoolUtils.1
            private AtomicInteger integer = new AtomicInteger();

            @Override // java.util.concurrent.ThreadFactory
            public Thread newThread(Runnable runnable) {
                return new Thread(runnable, "myThreadPool thread:" + this.integer.getAndIncrement());
            }
        };
        this.mThreadPool = new ThreadPoolExecutor(this.CORE_POOL_SIZE, this.MAX_POOL_SIZE, 3000L, TimeUnit.SECONDS, this.workQueue, this.threadFactory);
    }

    public static void execute(Runnable runnable) {
        getInstence().mThreadPool.execute(runnable);
    }
}
