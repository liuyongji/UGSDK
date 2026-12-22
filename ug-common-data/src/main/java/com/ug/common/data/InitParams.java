package com.ug.common.data;

/**
 * SDK初始化参数
 */
public class InitParams {

    private String gameId;
    private String gameKey;
    private String channelId;
    private String gameVersion;          // 游戏版本号
    private String serverId;
    private String serverName;
    private String roleId;
    private String roleName;
    private int roleLevel;
    private boolean isDebug;           // 是否调试模式
    private String serverUrl;          // 自定义服务端URL（可覆盖默认配置）
    private boolean enableAppsFlyer;   // 是否启用AppsFlyer
    private String appsFlyerKey;       // AppsFlyer Dev Key
    private boolean enableBugly;       // 是否启用Bugly
    private String buglyAppId;         // Bugly App ID
    private boolean enableGoogleLogin; // 是否启用Google登录
    private boolean enableFacebookLogin; // 是否启用Facebook登录

    private InitParams(Builder builder) {
        this.gameId = builder.gameId;
        this.gameKey = builder.gameKey;
        this.channelId = builder.channelId;
        this.gameVersion = builder.gameVersion;
        this.serverId = builder.serverId;
        this.serverName = builder.serverName;
        this.roleId = builder.roleId;
        this.roleName = builder.roleName;
        this.roleLevel = builder.roleLevel;
        this.isDebug = builder.isDebug;
        this.serverUrl = builder.serverUrl;
        this.enableAppsFlyer = builder.enableAppsFlyer;
        this.appsFlyerKey = builder.appsFlyerKey;
        this.enableBugly = builder.enableBugly;
        this.buglyAppId = builder.buglyAppId;
        this.enableGoogleLogin = builder.enableGoogleLogin;
        this.enableFacebookLogin = builder.enableFacebookLogin;
    }

    public String getGameId() { return gameId; }
    public String getGameKey() { return gameKey; }
    public String getChannelId() { return channelId; }
    public String getGameVersion() { return gameVersion; }
    public String getServerId() { return serverId; }
    public String getServerName() { return serverName; }
    public String getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public int getRoleLevel() { return roleLevel; }
    public boolean isDebug() { return isDebug; }
    public String getServerUrl() { return serverUrl; }
    public boolean isEnableAppsFlyer() { return enableAppsFlyer; }
    public String getAppsFlyerKey() { return appsFlyerKey; }
    public boolean isEnableBugly() { return enableBugly; }
    public String getBuglyAppId() { return buglyAppId; }
    public boolean isEnableGoogleLogin() { return enableGoogleLogin; }
    public boolean isEnableFacebookLogin() { return enableFacebookLogin; }

    /**
     * Builder 模式构建 InitParams
     */
    public static class Builder {
        private String gameId;
        private String gameKey;
        private String channelId = "default";
        private String gameVersion;
        private String serverId;
        private String serverName;
        private String roleId;
        private String roleName;
        private int roleLevel;
        private boolean isDebug = false;
        private String serverUrl;
        private boolean enableAppsFlyer = false;
        private String appsFlyerKey;
        private boolean enableBugly = false;
        private String buglyAppId;
        private boolean enableGoogleLogin = false;
        private boolean enableFacebookLogin = false;

        /**
         * @param gameId  游戏ID（必填）
         * @param gameKey 游戏Key（必填）
         */
        public Builder(String gameId, String gameKey) {
            this.gameId = gameId;
            this.gameKey = gameKey;
        }

        public Builder setChannelId(String channelId) { this.channelId = channelId; return this; }
        public Builder setGameVersion(String gameVersion) { this.gameVersion = gameVersion; return this; }
        public Builder setServerId(String serverId) { this.serverId = serverId; return this; }
        public Builder setServerName(String serverName) { this.serverName = serverName; return this; }
        public Builder setRoleId(String roleId) { this.roleId = roleId; return this; }
        public Builder setRoleName(String roleName) { this.roleName = roleName; return this; }
        public Builder setRoleLevel(int roleLevel) { this.roleLevel = roleLevel; return this; }
        public Builder setDebug(boolean debug) { isDebug = debug; return this; }
        public Builder setServerUrl(String serverUrl) { this.serverUrl = serverUrl; return this; }
        public Builder setEnableAppsFlyer(boolean enableAppsFlyer) { this.enableAppsFlyer = enableAppsFlyer; return this; }
        public Builder setAppsFlyerKey(String appsFlyerKey) { this.appsFlyerKey = appsFlyerKey; return this; }
        public Builder setEnableBugly(boolean enableBugly) { this.enableBugly = enableBugly; return this; }
        public Builder setBuglyAppId(String buglyAppId) { this.buglyAppId = buglyAppId; return this; }
        public Builder setEnableGoogleLogin(boolean enableGoogleLogin) { this.enableGoogleLogin = enableGoogleLogin; return this; }
        public Builder setEnableFacebookLogin(boolean enableFacebookLogin) { this.enableFacebookLogin = enableFacebookLogin; return this; }

        public InitParams build() {
            return new InitParams(this);
        }
    }
}
