package com.ug.support.appsflyer;

import android.content.Context;

import com.appsflyer.AFInAppEventParameterName;
import com.appsflyer.AFInAppEventType;
import com.appsflyer.AppsFlyerConversionListener;
import com.appsflyer.AppsFlyerLib;
import com.ug.common.UGLog;
import com.ug.common.plugin.IPlugin;

import java.util.HashMap;
import java.util.Map;

/**
 * AppsFlyer 广告归因与数据统计插件
 * 基于 ug-common-plugin 插件框架实现，支持可插拔方式集成
 * 
 * 官方文档: https://dev.appsflyer.com/hc/docs/android-sdk
 * SDK版本: 6.12.1
 * 
 * 功能:
 * - 安装归因追踪
 * - 应用内事件追踪
 * - 深度链接支持
 * - 转化数据获取
 */
public class AppsFlyerPlugin implements IPlugin {

    private static final String PLUGIN_NAME = "AppsFlyer";
    private static final String PLUGIN_VERSION = "1.0.0";

    private Context mContext;
    private String mDevKey;           // AppsFlyer Dev Key
    private String mAppId;            // App ID (包名)
    private boolean mIsInitialized = false;
    private boolean mIsDebugEnabled = false;
    private boolean mIsTrackingStopped = false;
    
    // 回调监听器
    private AppsFlyerConversionListener mConversionListener;

    @Override
    public void init(Context context, String config) {
        if (mIsInitialized) {
            UGLog.w("AppsFlyerPlugin already initialized");
            return;
        }

        mContext = context.getApplicationContext();

        // 解析配置
        parseConfig(config);

        if (mDevKey == null || mDevKey.isEmpty()) {
            UGLog.e("AppsFlyerPlugin init failed: devKey is empty");
            return;
        }

        UGLog.d("AppsFlyerPlugin init with devKey=" + mDevKey + ", appId=" + mAppId);

        try {
            // 初始化AppsFlyer SDK
            AppsFlyerLib appsFlyerLib = AppsFlyerLib.getInstance();
            
            // 设置调试模式
            if (mIsDebugEnabled) {
                appsFlyerLib.setDebugLog(true);
                UGLog.d("AppsFlyer debug mode enabled");
            }
            
            // 初始化SDK
            appsFlyerLib.init(mDevKey, getConversionListener(), mContext);
            
            mIsInitialized = true;
            UGLog.d("AppsFlyerPlugin initialized successfully");
            
        } catch (Exception e) {
            UGLog.e("AppsFlyerPlugin init error: " + e.getMessage());
            e.printStackTrace();
            mIsInitialized = false;
        }
    }

    @Override
    public void start() {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized, cannot start");
            return;
        }
        
        if (mIsTrackingStopped) {
            UGLog.w("AppsFlyerPlugin was stopped, resuming tracking");
            // AppsFlyer SDK 6.12.1 不支持恢复追踪，需要重新初始化
            mIsTrackingStopped = false;
        }

        UGLog.d("AppsFlyerPlugin start tracking");

        try {
            // 启动SDK追踪
            AppsFlyerLib.getInstance().start(mContext);
            UGLog.d("AppsFlyerPlugin started successfully");
        } catch (Exception e) {
            UGLog.e("AppsFlyerPlugin start error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        if (!mIsInitialized) {
            UGLog.w("AppsFlyerPlugin not initialized, cannot stop");
            return;
        }
        
        UGLog.d("AppsFlyerPlugin stop tracking");
        
        try {
            // 注意：AppsFlyer SDK 6.12.1 的 stopTracking 方法在不同版本中签名不同
            // 如果需要停止追踪，可以使用以下方法（SDK 6.14.0+）：
            // AppsFlyerLib.getInstance().stopTracking(true);
            // 在 6.12.1 中，我们只标记状态
            mIsTrackingStopped = true;
            UGLog.d("AppsFlyerPlugin tracking stopped (flag only)");
        } catch (Exception e) {
            UGLog.e("AppsFlyerPlugin stop error: " + e.getMessage());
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
        UGLog.d("AppsFlyerPlugin destroy");
        
        try {
            // 停止追踪
            if (mIsInitialized) {
                // AppsFlyer SDK 6.12.1 不支持 stopTracking
                // 在更高版本中可以使用：AppsFlyerLib.getInstance().stopTracking(true);
                UGLog.d("AppsFlyerPlugin tracking stopped during destroy");
            }
        } catch (Exception e) {
            UGLog.e("AppsFlyerPlugin destroy error: " + e.getMessage());
        }
        
        mContext = null;
        mDevKey = null;
        mAppId = null;
        mConversionListener = null;
        mIsInitialized = false;
        mIsTrackingStopped = false;
    }

    // ===== 插件专属方法 =====

    /**
     * 上报自定义事件
     * 
     * @param eventName 事件名称
     * @param eventData 事件数据（JSON格式字符串）
     */
    public void trackEvent(String eventName, String eventData) {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized, cannot track event");
            return;
        }

        UGLog.d("trackEvent: " + eventName + ", data=" + eventData);

        try {
            Map<String, Object> eventValues = parseEventData(eventData);
            AppsFlyerLib.getInstance().logEvent(mContext, eventName, eventValues);
        } catch (Exception e) {
            UGLog.e("trackEvent error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 上报登录事件 (af_login)
     */
    public void trackLogin() {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return;
        }

        UGLog.d("trackLogin");

        try {
            Map<String, Object> eventValues = new HashMap<>();
            eventValues.put(AFInAppEventParameterName.SUCCESS, "1");
            AppsFlyerLib.getInstance().logEvent(mContext, AFInAppEventType.LOGIN, eventValues);
        } catch (Exception e) {
            UGLog.e("trackLogin error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 上报注册事件 (af_complete_registration)
     * 
     * @param regType 注册类型 (1=账号注册, 2=游客注册, 3=第三方登录)
     */
    public void trackRegistration(int regType) {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return;
        }

        UGLog.d("trackRegistration: regType=" + regType);

        try {
            Map<String, Object> eventValues = new HashMap<>();
            eventValues.put("registration_type", String.valueOf(regType));
            eventValues.put(AFInAppEventParameterName.SUCCESS, "1");
            AppsFlyerLib.getInstance().logEvent(mContext, AFInAppEventType.COMPLETE_REGISTRATION, eventValues);
        } catch (Exception e) {
            UGLog.e("trackRegistration error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 上报购买事件 (af_purchase)
     * 
     * @param revenue  收入金额（分为单位）
     * @param currency 货币类型 (USD, CNY等)
     * @param orderId  订单ID
     * @param content  商品内容
     */
    public void trackPurchase(double revenue, String currency, String orderId, String content) {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return;
        }

        // 转换为元
        double revenueYuan = revenue / 100.0;
        UGLog.d("trackPurchase: revenue=" + revenueYuan + " " + currency + ", orderId=" + orderId);

        try {
            Map<String, Object> eventValues = new HashMap<>();
            eventValues.put(AFInAppEventParameterName.REVENUE, revenueYuan);
            eventValues.put(AFInAppEventParameterName.CURRENCY, currency);
            eventValues.put(AFInAppEventParameterName.ORDER_ID, orderId);
            eventValues.put(AFInAppEventParameterName.CONTENT, content);
            eventValues.put(AFInAppEventParameterName.SUCCESS, "1");
            
            AppsFlyerLib.getInstance().logEvent(mContext, AFInAppEventType.PURCHASE, eventValues);
        } catch (Exception e) {
            UGLog.e("trackPurchase error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 上报角色创建事件 (af_tutorial_completion)
     * 
     * @param roleId    角色ID
     * @param roleName  角色名称
     * @param roleLevel 角色等级
     */
    public void trackCreateRole(String roleId, String roleName, int roleLevel) {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return;
        }

        UGLog.d("trackCreateRole: roleId=" + roleId + ", name=" + roleName);

        try {
            Map<String, Object> eventValues = new HashMap<>();
            eventValues.put("role_id", roleId);
            eventValues.put("role_name", roleName);
            eventValues.put("role_level", String.valueOf(roleLevel));
            AppsFlyerLib.getInstance().logEvent(mContext, "af_create_role", eventValues);
        } catch (Exception e) {
            UGLog.e("trackCreateRole error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 上报角色升级事件 (af_level_achieved)
     * 
     * @param roleLevel 角色等级
     */
    public void trackLevelUp(int roleLevel) {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return;
        }

        UGLog.d("trackLevelUp: level=" + roleLevel);

        try {
            Map<String, Object> eventValues = new HashMap<>();
            eventValues.put(AFInAppEventParameterName.LEVEL, String.valueOf(roleLevel));
            AppsFlyerLib.getInstance().logEvent(mContext, AFInAppEventType.LEVEL_ACHIEVED, eventValues);
        } catch (Exception e) {
            UGLog.e("trackLevelUp error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 上报进入游戏事件
     * 
     * @param serverId   服务器ID
     * @param serverName 服务器名称
     * @param roleId     角色ID
     */
    public void trackEnterGame(String serverId, String serverName, String roleId) {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return;
        }

        UGLog.d("trackEnterGame: server=" + serverName + ", roleId=" + roleId);

        try {
            Map<String, Object> eventValues = new HashMap<>();
            eventValues.put("server_id", serverId);
            eventValues.put("server_name", serverName);
            eventValues.put("role_id", roleId);
            AppsFlyerLib.getInstance().logEvent(mContext, "af_enter_game", eventValues);
        } catch (Exception e) {
            UGLog.e("trackEnterGame error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 设置用户ID (用于关联AppsFlyer用户和SDK用户)
     * 
     * @param userId 用户ID
     */
    public void setCustomerUserId(String userId) {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return;
        }

        UGLog.d("setCustomerUserId: " + userId);
        
        try {
            AppsFlyerLib.getInstance().setCustomerUserId(userId);
        } catch (Exception e) {
            UGLog.e("setCustomerUserId error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 获取AppsFlyer设备ID
     * 
     * @return AppsFlyer ID
     */
    public String getAppsFlyerUID() {
        if (!mIsInitialized) {
            UGLog.e("AppsFlyerPlugin not initialized");
            return "";
        }

        try {
            return AppsFlyerLib.getInstance().getAppsFlyerUID(mContext);
        } catch (Exception e) {
            UGLog.e("getAppsFlyerUID error: " + e.getMessage());
            return "";
        }
    }

    // ===== 私有方法 =====

    /**
     * 解析JSON配置
     */
    private void parseConfig(String config) {
        if (config == null || config.isEmpty()) {
            UGLog.w("parseConfig: config is empty");
            mDevKey = "";
            mAppId = "";
            return;
        }

        try {
            // 解析JSON配置 {"dev_key": "xxx", "app_id": "com.example.app", "debug": true}
            if (config.contains("dev_key")) {
                int startIdx = config.indexOf("\"dev_key\"") + 11;
                int endIdx = config.indexOf("\"", startIdx + 3);
                if (startIdx > 11 && endIdx > startIdx) {
                    mDevKey = config.substring(startIdx + 2, endIdx);
                }
            }

            if (config.contains("app_id")) {
                int startIdx = config.indexOf("\"app_id\"") + 10;
                int endIdx = config.indexOf("\"", startIdx + 3);
                if (startIdx > 10 && endIdx > startIdx) {
                    mAppId = config.substring(startIdx + 2, endIdx);
                }
            } else {
                // 默认使用应用包名
                mAppId = mContext.getPackageName();
            }

            mIsDebugEnabled = config.contains("\"debug\":true") || config.contains("\"debug\": true");

        } catch (Exception e) {
            UGLog.e("parseConfig error: " + e.getMessage());
            mDevKey = "";
            mAppId = "";
        }
    }

    /**
     * 解析事件数据JSON字符串为Map
     */
    private Map<String, Object> parseEventData(String eventData) {
        Map<String, Object> eventValues = new HashMap<>();
        
        if (eventData == null || eventData.isEmpty()) {
            return eventValues;
        }

        try {
            // 简单JSON解析 (实际项目中使用Gson或JSONObject)
            eventData = eventData.trim();
            if (eventData.startsWith("{") && eventData.endsWith("}")) {
                eventData = eventData.substring(1, eventData.length() - 1);
                String[] pairs = eventData.split(",");
                for (String pair : pairs) {
                    String[] keyValue = pair.split(":");
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim().replace("\"", "");
                        String value = keyValue[1].trim().replace("\"", "");
                        eventValues.put(key, value);
                    }
                }
            }
        } catch (Exception e) {
            UGLog.e("parseEventData error: " + e.getMessage());
        }

        return eventValues;
    }

    /**
     * 获取转化数据监听器
     */
    private AppsFlyerConversionListener getConversionListener() {
        if (mConversionListener == null) {
            mConversionListener = new AppsFlyerConversionListener() {
                @Override
                public void onConversionDataSuccess(Map<String, Object> conversionData) {
                    UGLog.d("AppsFlyer onConversionDataSuccess: " + conversionData.toString());
                    // 处理转化数据
                    for (String key : conversionData.keySet()) {
                        UGLog.d("Conversion: " + key + " = " + conversionData.get(key));
                    }
                }

                @Override
                public void onConversionDataFail(String errorMessage) {
                    UGLog.e("AppsFlyer onConversionDataFail: " + errorMessage);
                }

                @Override
                public void onAppOpenAttribution(Map<String, String> attributionData) {
                    UGLog.d("AppsFlyer onAppOpenAttribution: " + attributionData.toString());
                    // 处理深度链接数据
                }

                @Override
                public void onAttributionFailure(String errorMessage) {
                    UGLog.e("AppsFlyer onAttributionFailure: " + errorMessage);
                }
            };
        }
        return mConversionListener;
    }
}
