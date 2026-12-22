package com.ug.common;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 线程池管理工具
 */
public class ThreadManager {

    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();
    private static final int CORE_POOL_SIZE = Math.max(2, Math.min(CPU_COUNT - 1, 4));
    private static final int MAX_POOL_SIZE = CPU_COUNT * 2 + 1;
    private static final int KEEP_ALIVE_SECONDS = 30;
    private static volatile Handler sMainHandler;

    private static final ThreadPoolExecutor sExecutor = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_SECONDS,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(128),
            new ThreadFactory() {
                private final AtomicInteger mCount = new AtomicInteger(1);
                @Override
                public Thread newThread(Runnable r) {
                    return new Thread(r, "UGSDK-Thread-" + mCount.getAndIncrement());
                }
            }
    );

    static {
        sExecutor.allowCoreThreadTimeOut(true);
    }

    /**
     * 在子线程执行任务
     */
    public static void execute(Runnable runnable) {
        if (runnable != null) {
            sExecutor.execute(runnable);
        }
    }

    /**
     * 在主线程执行任务
     */
    public static void runOnMainThread(Runnable runnable) {
        if (runnable == null) return;

        if (sMainHandler == null) {
            synchronized (ThreadManager.class) {
                if (sMainHandler == null) {
                    sMainHandler = new Handler(Looper.getMainLooper());
                }
            }
        }

        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            sMainHandler.post(runnable);
        }
    }

    /**
     * 延迟在主线程执行
     */
    public static void runOnMainThreadDelayed(Runnable runnable, long delayMillis) {
        if (runnable == null) return;

        if (sMainHandler == null) {
            synchronized (ThreadManager.class) {
                if (sMainHandler == null) {
                    sMainHandler = new Handler(Looper.getMainLooper());
                }
            }
        }
        sMainHandler.postDelayed(runnable, delayMillis);
    }

    /**
     * 移除主线程待执行任务
     */
    public static void removeMainThreadCallback(Runnable runnable) {
        if (sMainHandler != null && runnable != null) {
            sMainHandler.removeCallbacks(runnable);
        }
    }
}
