package com.ug.sdk.store;

import android.content.Context;

import com.ug.common.JsonUtil;
import com.ug.common.SharedPrefUtil;
import com.ug.common.data.UserInfo;

/**
 * 数据持久化管理
 * 负责token、用户信息、配置缓存等数据的存储
 */
public class UGStore {

    private static final String KEY_USER_INFO = "ug_user_info";
    private static final String KEY_TOKEN = "ug_token";
    private static final String KEY_GAME_ID = "ug_game_id";
    private static final String KEY_CHANNEL_ID = "ug_channel_id";
    private static final String KEY_SERVER_ID = "ug_server_id";
    private static final String KEY_ROLE_ID = "ug_role_id";
    private static final String KEY_ROLE_NAME = "ug_role_name";
    private static final String KEY_ROLE_LEVEL = "ug_role_level";
    private static final String KEY_LAST_LOGIN_TYPE = "ug_last_login_type";
    private static final String KEY_CONFIG_CACHE = "ug_config_cache";

    private static volatile UGStore sInstance;
    private Context mContext;

    private UGStore(Context context) {
        mContext = context.getApplicationContext();
    }

    public static UGStore getInstance(Context context) {
        if (sInstance == null) {
            synchronized (UGStore.class) {
                if (sInstance == null && context != null) {
                    sInstance = new UGStore(context);
                }
            }
        }
        return sInstance;
    }

    // ===== 用户信息 =====

    /**
     * 保存用户信息
     */
    public void saveUserInfo(UserInfo userInfo) {
        if (userInfo == null) return;
        String json = JsonUtil.toJson(userInfo);
        SharedPrefUtil.putString(mContext, KEY_USER_INFO, json);
        if (userInfo.getToken() != null) {
            SharedPrefUtil.putString(mContext, KEY_TOKEN, userInfo.getToken());
        }
    }

    /**
     * 获取缓存的用户信息
     */
    public UserInfo getUserInfo() {
        String json = SharedPrefUtil.getString(mContext, KEY_USER_INFO, "");
        if (json.isEmpty()) return null;
        return JsonUtil.fromJson(json, UserInfo.class);
    }

    /**
     * 清除用户信息
     */
    public void clearUserInfo() {
        SharedPrefUtil.remove(mContext, KEY_USER_INFO);
        SharedPrefUtil.remove(mContext, KEY_TOKEN);
        SharedPrefUtil.remove(mContext, KEY_LAST_LOGIN_TYPE);
    }

    // ===== Token =====

    public void saveToken(String token) {
        SharedPrefUtil.putString(mContext, KEY_TOKEN, token);
    }

    public String getToken() {
        return SharedPrefUtil.getString(mContext, KEY_TOKEN, "");
    }

    // ===== 游戏信息 =====

    public void saveGameId(String gameId) {
        SharedPrefUtil.putString(mContext, KEY_GAME_ID, gameId);
    }

    public String getGameId() {
        return SharedPrefUtil.getString(mContext, KEY_GAME_ID, "");
    }

    public void saveChannelId(String channelId) {
        SharedPrefUtil.putString(mContext, KEY_CHANNEL_ID, channelId);
    }

    public String getChannelId() {
        return SharedPrefUtil.getString(mContext, KEY_CHANNEL_ID, "default");
    }

    // ===== 角色信息 =====

    public void saveServerId(String serverId) {
        SharedPrefUtil.putString(mContext, KEY_SERVER_ID, serverId);
    }

    public String getServerId() {
        return SharedPrefUtil.getString(mContext, KEY_SERVER_ID, "");
    }

    public void saveRoleInfo(String roleId, String roleName, int roleLevel) {
        SharedPrefUtil.putString(mContext, KEY_ROLE_ID, roleId);
        SharedPrefUtil.putString(mContext, KEY_ROLE_NAME, roleName);
        SharedPrefUtil.putInt(mContext, KEY_ROLE_LEVEL, roleLevel);
    }

    public String getRoleId() {
        return SharedPrefUtil.getString(mContext, KEY_ROLE_ID, "");
    }

    public String getRoleName() {
        return SharedPrefUtil.getString(mContext, KEY_ROLE_NAME, "");
    }

    public int getRoleLevel() {
        return SharedPrefUtil.getInt(mContext, KEY_ROLE_LEVEL, 0);
    }

    // ===== 登录类型记录 =====

    public void saveLastLoginType(int loginType) {
        SharedPrefUtil.putInt(mContext, KEY_LAST_LOGIN_TYPE, loginType);
    }

    public int getLastLoginType() {
        return SharedPrefUtil.getInt(mContext, KEY_LAST_LOGIN_TYPE, 1);
    }

    // ===== 配置缓存 =====

    public void saveConfigCache(String configJson) {
        SharedPrefUtil.putString(mContext, KEY_CONFIG_CACHE, configJson);
    }

    public String getConfigCache() {
        return SharedPrefUtil.getString(mContext, KEY_CONFIG_CACHE, "");
    }

    /**
     * 清除所有数据
     */
    public void clearAll() {
        SharedPrefUtil.clear(mContext);
    }
}
