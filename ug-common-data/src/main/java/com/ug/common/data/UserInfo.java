package com.ug.common.data;

import com.google.gson.annotations.SerializedName;

/**
 * 用户信息数据模型
 */
public class UserInfo {

    @SerializedName("uid")
    private String uid;

    @SerializedName("token")
    private String token;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("login_type")
    private int loginType;        // 1=游客 2=账号密码 3=Google 4=Facebook 5=Twitter 6=Apple

    @SerializedName("channel_id")
    private String channelId;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("is_guest")
    private boolean isGuest;

    @SerializedName("server_id")
    private String serverId;

    @SerializedName("role_id")
    private String roleId;

    @SerializedName("role_name")
    private String roleName;

    @SerializedName("role_level")
    private int roleLevel;

    @SerializedName("timestamp")
    private long timestamp;

    public UserInfo() {}

    // ===== Getters =====
    public String getUid() { return uid; }
    public String getToken() { return token; }
    public String getUserName() { return userName; }
    public int getLoginType() { return loginType; }
    public String getChannelId() { return channelId; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isGuest() { return isGuest; }
    public String getServerId() { return serverId; }
    public String getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public int getRoleLevel() { return roleLevel; }
    public long getTimestamp() { return timestamp; }

    // ===== Setters =====
    public void setUid(String uid) { this.uid = uid; }
    public void setToken(String token) { this.token = token; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setLoginType(int loginType) { this.loginType = loginType; }
    public void setChannelId(String channelId) { this.channelId = channelId; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setGuest(boolean guest) { isGuest = guest; }
    public void setServerId(String serverId) { this.serverId = serverId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public void setRoleLevel(int roleLevel) { this.roleLevel = roleLevel; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    /**
     * 是否是游客登录
     */
    public boolean isGuestLogin() {
        return loginType == 1;
    }

    /**
     * 是否是第三方登录
     */
    public boolean isThirdPartyLogin() {
        return loginType >= 3;
    }

    @Override
    public String toString() {
        return "UserInfo{" +
                "uid='" + uid + '\'' +
                ", userName='" + userName + '\'' +
                ", loginType=" + loginType +
                ", isGuest=" + isGuest +
                '}';
    }
}
