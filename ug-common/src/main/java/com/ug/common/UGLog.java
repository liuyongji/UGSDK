package com.ug.common;

import android.util.Log;

/**
 * 统一日志管理工具
 * 支持日志开关，Debug模式控制
 */
public class UGLog {

    private static final String TAG = "UGSDK";
    private static boolean sDebug = false;

    /**
     * 设置日志开关（初始化时调用）
     */
    public static void setDebug(boolean debug) {
        sDebug = debug;
    }

    public static boolean isDebug() {
        return sDebug;
    }

    public static void v(String msg) {
        if (sDebug) Log.v(TAG, buildMessage(msg));
    }

    public static void d(String msg) {
        if (sDebug) Log.d(TAG, buildMessage(msg));
    }

    public static void i(String msg) {
        if (sDebug) Log.i(TAG, buildMessage(msg));
    }

    public static void w(String msg) {
        if (sDebug) Log.w(TAG, buildMessage(msg));
    }

    public static void w(String msg, Throwable tr) {
        if (sDebug) Log.w(TAG, buildMessage(msg), tr);
    }

    public static void e(String msg) {
        if (sDebug) Log.e(TAG, buildMessage(msg));
    }

    public static void e(String msg, Throwable tr) {
        if (sDebug) Log.e(TAG, buildMessage(msg), tr);
    }

    /**
     * 构建带线程和位置信息的日志消息
     */
    private static String buildMessage(String msg) {
        StackTraceElement[] trace = Thread.currentThread().getStackTrace();
        if (trace != null && trace.length >= 5) {
            StackTraceElement caller = trace[4];
            String className = caller.getClassName();
            className = className.substring(className.lastIndexOf('.') + 1);
            return "[" + className + "." + caller.getMethodName() +
                    ":" + caller.getLineNumber() + "] " + msg;
        }
        return msg;
    }
}
