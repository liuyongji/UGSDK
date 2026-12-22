package com.ug.support.bugly;

/**
 * Bugly 插件配置类
 * 用于管理Bugly SDK的配置参数
 */
public class BuglyConfig {
    
    // Bugly App ID (必填)
    private String appId;
    
    // 是否启用调试模式 (默认false)
    private boolean debugMode = false;
    
    // 是否启用Native崩溃上报 (默认true)
    private boolean enableNativeCrashReport = true;
    
    // 自定义渠道号
    private String channel;
    
    // 自定义版本号
    private String appVersion;
    
    // 自定义设备ID (用于合规场景)
    private String deviceId;
    
    // 自定义设备型号 (用于合规场景)
    private String deviceModel;

    public BuglyConfig(String appId) {
        this.appId = appId;
    }

    public String getAppId() {
        return appId;
    }

    public BuglyConfig setAppId(String appId) {
        this.appId = appId;
        return this;
    }

    public boolean isDebugMode() {
        return debugMode;
    }

    public BuglyConfig setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
        return this;
    }

    public boolean isEnableNativeCrashReport() {
        return enableNativeCrashReport;
    }

    public BuglyConfig setEnableNativeCrashReport(boolean enableNativeCrashReport) {
        this.enableNativeCrashReport = enableNativeCrashReport;
        return this;
    }

    public String getChannel() {
        return channel;
    }

    public BuglyConfig setChannel(String channel) {
        this.channel = channel;
        return this;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public BuglyConfig setAppVersion(String appVersion) {
        this.appVersion = appVersion;
        return this;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public BuglyConfig setDeviceId(String deviceId) {
        this.deviceId = deviceId;
        return this;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public BuglyConfig setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
        return this;
    }

    /**
     * 将配置转换为JSON格式字符串
     */
    public String toJson() {
        return "{" +
                "\"appId\":\"" + appId + "\"," +
                "\"debugMode\":" + debugMode + "," +
                "\"enableNativeCrashReport\":" + enableNativeCrashReport + "," +
                "\"channel\":\"" + (channel != null ? channel : "") + "\"," +
                "\"appVersion\":\"" + (appVersion != null ? appVersion : "") + "\"," +
                "\"deviceId\":\"" + (deviceId != null ? deviceId : "") + "\"," +
                "\"deviceModel\":\"" + (deviceModel != null ? deviceModel : "") + "\"" +
                "}";
    }

    /**
     * 从JSON字符串解析配置
     */
    public static BuglyConfig fromJson(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        try {
            BuglyConfig config = new BuglyConfig("");

            // 简单JSON解析 (实际项目可使用Gson或JSONObject)
            if (json.contains("\"appId\"")) {
                int start = json.indexOf("\"appId\":\"") + 9;
                int end = json.indexOf("\"", start);
                if (start > 9 && end > start) {
                    config.appId = json.substring(start, end);
                }
            }

            config.debugMode = json.contains("\"debugMode\":true");
            config.enableNativeCrashReport = !json.contains("\"enableNativeCrashReport\":false");

            if (json.contains("\"channel\"")) {
                int start = json.indexOf("\"channel\":\"") + 11;
                int end = json.indexOf("\"", start);
                if (start > 11 && end > start) {
                    config.channel = json.substring(start, end);
                }
            }

            if (json.contains("\"appVersion\"")) {
                int start = json.indexOf("\"appVersion\":\"") + 14;
                int end = json.indexOf("\"", start);
                if (start > 14 && end > start) {
                    config.appVersion = json.substring(start, end);
                }
            }

            if (json.contains("\"deviceId\"")) {
                int start = json.indexOf("\"deviceId\":\"") + 12;
                int end = json.indexOf("\"", start);
                if (start > 12 && end > start) {
                    config.deviceId = json.substring(start, end);
                }
            }

            if (json.contains("\"deviceModel\"")) {
                int start = json.indexOf("\"deviceModel\":\"") + 15;
                int end = json.indexOf("\"", start);
                if (start > 15 && end > start) {
                    config.deviceModel = json.substring(start, end);
                }
            }

            return config;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
