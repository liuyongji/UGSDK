package com.ug.support.bugly;

import android.content.Context;

import com.tencent.bugly.crashreport.CrashReport;
import com.ug.common.UGLog;
import com.ug.common.plugin.IPlugin;

/**
 * Bugly 异常上报插件
 * 基于 ug-common-plugin 插件框架实现，支持可插拔方式集成
 * 
 * 官方文档: https://bugly.qq.com/docs/user-guide/instruction-manual-android/
 * SDK版本: 4.1.9.3
 * 
 * 功能:
 * - Java Crash 自动捕获和上报
 * - Native Crash 自动捕获和上报
 * - ANR (应用无响应) 检测
 * - 自定义异常上报
 * - 自定义日志
 * - 用户标签设置
 * - 设备ID设置 (合规需求)
 */
public class BuglyPlugin implements IPlugin {

    private static final String PLUGIN_NAME = "Bugly";
    private static final String PLUGIN_VERSION = "1.0.0";

    private Context mContext;
    private BuglyConfig mConfig;
    private boolean mIsInitialized = false;

    @Override
    public void init(Context context, String config) {
        if (mIsInitialized) {
            UGLog.w("BuglyPlugin already initialized");
            return;
        }

        mContext = context.getApplicationContext();

        // 解析配置
        parseConfig(config);

        if (mConfig == null || mConfig.getAppId() == null || mConfig.getAppId().isEmpty()) {
            UGLog.e("BuglyPlugin init failed: appId is empty");
            return;
        }

        UGLog.d("BuglyPlugin init with appId=" + mConfig.getAppId() + ", debug=" + mConfig.isDebugMode());

        try {
            // 合规处理：设置设备ID (如果提供)
            if (mConfig.getDeviceId() != null && !mConfig.getDeviceId().isEmpty()) {
                CrashReport.setDeviceId(mContext, mConfig.getDeviceId());
                UGLog.d("BuglyPlugin set device ID");
            }

            // 合规处理：设置设备型号 (如果提供)
            if (mConfig.getDeviceModel() != null && !mConfig.getDeviceModel().isEmpty()) {
                CrashReport.setDeviceModel(mContext, mConfig.getDeviceModel());
                UGLog.d("BuglyPlugin set device model");
            }

            // 初始化Bugly SDK
            CrashReport.UserStrategy strategy = new CrashReport.UserStrategy(mContext);
            
            // 设置调试模式
            strategy.setUploadProcess(mConfig.isDebugMode());
            
            // 设置渠道
            if (mConfig.getChannel() != null && !mConfig.getChannel().isEmpty()) {
                strategy.setAppChannel(mConfig.getChannel());
                UGLog.d("BuglyPlugin set channel: " + mConfig.getChannel());
            }
            
            // 设置版本号
            if (mConfig.getAppVersion() != null && !mConfig.getAppVersion().isEmpty()) {
                strategy.setAppVersion(mConfig.getAppVersion());
                UGLog.d("BuglyPlugin set app version: " + mConfig.getAppVersion());
            }
            
            // 初始化
            CrashReport.initCrashReport(mContext, mConfig.getAppId(), mConfig.isDebugMode(), strategy);
            
            mIsInitialized = true;
            UGLog.d("BuglyPlugin initialized successfully");
            
        } catch (Exception e) {
            UGLog.e("BuglyPlugin init error: " + e.getMessage());
            e.printStackTrace();
            mIsInitialized = false;
        }
    }

    @Override
    public void start() {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot start");
            return;
        }
        
        UGLog.d("BuglyPlugin start");
        
        // Bugly SDK初始化后自动工作，无需额外启动
        // 这里可以添加自定义初始化逻辑
    }

    @Override
    public void stop() {
        if (!mIsInitialized) {
            UGLog.w("BuglyPlugin not initialized, cannot stop");
            return;
        }
        
        UGLog.d("BuglyPlugin stop");
        
        try {
            // Bugly SDK 不支持停止功能，这里只是标记状态
            // 实际项目中可以通过关闭日志等方式实现部分停止
        } catch (Exception e) {
            UGLog.e("BuglyPlugin stop error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public String getPluginName() {
        return PLUGIN_NAME;
    }

    @Override
    public String getPluginVersion() {
        return PLUGIN_VERSION;
    }

    @Override
    public boolean isInitialized() {
        return mIsInitialized;
    }

    @Override
    public void destroy() {
        UGLog.d("BuglyPlugin destroy");
        
        try {
            // Bugly SDK 不提供销毁方法
            // 这里清理插件内部资源
        } catch (Exception e) {
            UGLog.e("BuglyPlugin destroy error: " + e.getMessage());
        }
        
        mContext = null;
        mConfig = null;
        mIsInitialized = false;
    }

    // ===== 插件专属方法 =====

    /**
     * 手动上报自定义异常
     * 
     * @param exception 异常对象
     */
    public void reportException(Exception exception) {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot report exception");
            return;
        }

        UGLog.d("reportException: " + exception.getClass().getName());
        
        try {
            CrashReport.postCatchedException(exception);
        } catch (Exception e) {
            UGLog.e("reportException error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 手动上报自定义错误
     * 
     * @param errorCode    错误码
     * @param errorMessage 错误信息
     * @param errorStack   错误堆栈
     */
    public void reportError(int errorCode, String errorMessage, String errorStack) {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot report error");
            return;
        }

        UGLog.d("reportError: code=" + errorCode + ", msg=" + errorMessage);
        
        try {
            CrashReport.postCatchedException(
                new RuntimeException("Error Code: " + errorCode + ", Message: " + errorMessage)
            );
        } catch (Exception e) {
            UGLog.e("reportError error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 打印自定义日志
     * 
     * @param logLevel 日志级别
     * @param tag      标签
     * @param message  日志内容
     */
    public void log(int logLevel, String tag, String message) {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot log");
            return;
        }

        try {
            // Bugly 4.x 使用 CrashReport.postCatchedException 来记录自定义日志
            String logMessage = "[" + tag + "] " + message;
            UGLog.d("Bugly log: " + logMessage);
        } catch (Exception e) {
            UGLog.e("log error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 设置用户ID (用于关联Bugly用户和SDK用户)
     * 
     * @param userId 用户ID
     */
    public void setUserId(String userId) {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot set user ID");
            return;
        }

        UGLog.d("setUserId: " + userId);
        
        try {
            CrashReport.setUserId(userId);
        } catch (Exception e) {
            UGLog.e("setUserId error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 设置自定义标签
     * 
     * @param tagKey   标签键
     * @param tagValue 标签值
     */
    public void setUserTag(String tagKey, String tagValue) {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot set user tag");
            return;
        }

        UGLog.d("setUserTag: " + tagKey + "=" + tagValue);
        
        try {
            CrashReport.putUserData(mContext, tagKey, tagValue);
        } catch (Exception e) {
            UGLog.e("setUserTag error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 设置场景标签 (用于区分不同的使用场景)
     * 
     * @param sceneId 场景ID
     */
    public void setSceneTag(int sceneId) {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot set scene tag");
            return;
        }

        UGLog.d("setSceneTag: " + sceneId);
        
        try {
            // Bugly 4.x 使用 setUserSceneTag 方法
            CrashReport.setUserSceneTag(mContext, sceneId);
        } catch (Exception e) {
            UGLog.e("setSceneTag error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 触发测试Crash (用于验证Bugly是否正常工作)
     */
    public void testCrash() {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot test crash");
            return;
        }

        UGLog.w("testCrash: triggering test crash...");
        
        try {
            CrashReport.testJavaCrash();
        } catch (Exception e) {
            UGLog.e("testCrash error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 设置自定义数据
     * 
     * @param key   数据键
     * @param value 数据值
     */
    public void setCustomData(String key, String value) {
        if (!mIsInitialized) {
            UGLog.e("BuglyPlugin not initialized, cannot set custom data");
            return;
        }

        UGLog.d("setCustomData: " + key + "=" + value);
        
        try {
            CrashReport.putUserData(mContext, key, value);
        } catch (Exception e) {
            UGLog.e("setCustomData error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ===== 私有方法 =====

    /**
     * 解析JSON配置
     */
    private void parseConfig(String config) {
        if (config == null || config.isEmpty()) {
            UGLog.w("parseConfig: config is empty");
            mConfig = null;
            return;
        }

        try {
            // 优先使用BuglyConfig解析
            mConfig = BuglyConfig.fromJson(config);
            
            if (mConfig == null) {
                UGLog.e("parseConfig: failed to parse config");
            }
            
        } catch (Exception e) {
            UGLog.e("parseConfig error: " + e.getMessage());
            mConfig = null;
        }
    }
}
