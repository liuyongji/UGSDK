package com.ug.common.data;

import com.google.gson.annotations.SerializedName;

/**
 * 游戏信息数据模型
 */
public class GameInfo {

    @SerializedName("game_id")
    private String gameId;

    @SerializedName("game_key")
    private String gameKey;

    @SerializedName("game_name")
    private String gameName;

    @SerializedName("channel_id")
    private String channelId;

    @SerializedName("app_version")
    private String appVersion;

    @SerializedName("sdk_version")
    private String sdkVersion;

    @SerializedName("platform")
    private String platform;       // android / ios

    @SerializedName("package_name")
    private String packageName;

    public GameInfo() {}

    // ===== Getters =====
    public String getGameId() { return gameId; }
    public String getGameKey() { return gameKey; }
    public String getGameName() { return gameName; }
    public String getChannelId() { return channelId; }
    public String getAppVersion() { return appVersion; }
    public String getSdkVersion() { return sdkVersion; }
    public String getPlatform() { return platform; }
    public String getPackageName() { return packageName; }

    // ===== Setters =====
    public void setGameId(String gameId) { this.gameId = gameId; }
    public void setGameKey(String gameKey) { this.gameKey = gameKey; }
    public void setGameName(String gameName) { this.gameName = gameName; }
    public void setChannelId(String channelId) { this.channelId = channelId; }
    public void setAppVersion(String appVersion) { this.appVersion = appVersion; }
    public void setSdkVersion(String sdkVersion) { this.sdkVersion = sdkVersion; }
    public void setPlatform(String platform) { this.platform = platform; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    @Override
    public String toString() {
        return "GameInfo{" +
                "gameId='" + gameId + '\'' +
                ", gameName='" + gameName + '\'' +
                ", platform='" + platform + '\'' +
                '}';
    }
}
