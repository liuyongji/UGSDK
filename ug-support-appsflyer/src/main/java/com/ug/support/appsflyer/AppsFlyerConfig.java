package com.ug.support.appsflyer;

/**
 * AppsFlyer 插件配置
 */
public class AppsFlyerConfig {

    private String devKey;
    private boolean debugEnabled;
    private boolean enablePurchaseTracking;  // 是否自动追踪支付事件
    private boolean enableInstallTracking;  // 是否追踪安装事件

    public AppsFlyerConfig() {}

    public AppsFlyerConfig(String devKey) {
        this.devKey = devKey;
        this.debugEnabled = false;
        this.enablePurchaseTracking = true;
        this.enableInstallTracking = true;
    }

    public String getDevKey() { return devKey; }
    public boolean isDebugEnabled() { return debugEnabled; }
    public boolean isEnablePurchaseTracking() { return enablePurchaseTracking; }
    public boolean isEnableInstallTracking() { return enableInstallTracking; }

    public void setDevKey(String devKey) { this.devKey = devKey; }
    public void setDebugEnabled(boolean debugEnabled) { this.debugEnabled = debugEnabled; }
    public void setEnablePurchaseTracking(boolean enablePurchaseTracking) { this.enablePurchaseTracking = enablePurchaseTracking; }
    public void setEnableInstallTracking(boolean enableInstallTracking) { this.enableInstallTracking = enableInstallTracking; }

    /**
     * 生成JSON配置字符串（用于传递给IPlugin.init()）
     */
    public String toJsonConfig() {
        return "{" +
                "\"dev_key\":\"" + devKey + "\"," +
                "\"debug\":" + debugEnabled + "," +
                "\"purchase_tracking\":" + enablePurchaseTracking + "," +
                "\"install_tracking\":" + enableInstallTracking +
                "}";
    }
}
