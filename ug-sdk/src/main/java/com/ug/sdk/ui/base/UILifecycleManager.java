package com.ug.sdk.ui.base;

import android.app.Activity;

import com.ug.common.UGLog;

import java.lang.ref.WeakReference;
import java.util.Stack;

/**
 * UI生命周期统一管理器
 * 管理所有SDK Activity的生命周期，提供全局UI状态
 */
public class UILifecycleManager {

    private static final String TAG = "UILifecycleManager";
    private static volatile UILifecycleManager sInstance;

    private final Stack<WeakReference<Activity>> mActivityStack = new Stack<>();
    private boolean mIsSDKForeground = false;

    private UILifecycleManager() {}

    public static UILifecycleManager getInstance() {
        if (sInstance == null) {
            synchronized (UILifecycleManager.class) {
                if (sInstance == null) {
                    sInstance = new UILifecycleManager();
                }
            }
        }
        return sInstance;
    }

    public void onActivityCreated(Activity activity) {
        mActivityStack.push(new WeakReference<>(activity));
        UGLog.d(TAG + " onActivityCreated: " + activity.getClass().getSimpleName());
    }

    public void onActivityResumed(Activity activity) {
        mIsSDKForeground = true;
        UGLog.d(TAG + " onActivityResumed: " + activity.getClass().getSimpleName());
    }

    public void onActivityPaused(Activity activity) {
        mIsSDKForeground = false;
    }

    public void onActivityDestroyed(Activity activity) {
        // 从栈中移除
        for (int i = mActivityStack.size() - 1; i >= 0; i--) {
            Activity stackedActivity = mActivityStack.get(i).get();
            if (stackedActivity == null || stackedActivity == activity) {
                mActivityStack.remove(i);
            }
        }
        UGLog.d(TAG + " onActivityDestroyed: " + activity.getClass().getSimpleName());
    }

    /**
     * 获取栈顶Activity
     */
    public Activity getTopActivity() {
        while (!mActivityStack.isEmpty()) {
            WeakReference<Activity> ref = mActivityStack.peek();
            Activity activity = ref.get();
            if (activity != null && !activity.isFinishing()) {
                return activity;
            }
            mActivityStack.pop();
        }
        return null;
    }

    /**
     * 关闭所有SDK Activity
     */
    public void finishAllActivities() {
        while (!mActivityStack.isEmpty()) {
            WeakReference<Activity> ref = mActivityStack.pop();
            Activity activity = ref.get();
            if (activity != null && !activity.isFinishing()) {
                activity.finish();
            }
        }
        mIsSDKForeground = false;
    }

    /**
     * SDK UI是否在前台
     */
    public boolean isSDKForeground() {
        return mIsSDKForeground;
    }
}
