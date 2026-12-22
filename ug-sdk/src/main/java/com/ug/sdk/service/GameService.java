package com.ug.sdk.service;

import android.content.Context;
import android.text.TextUtils;

import com.ug.common.UGLog;
import com.ug.common.data.InitParams;
import com.ug.common.data.UGCallback;
import com.ug.sdk.UGPlatform;
import com.ug.sdk.api.ApiConfig;
import com.ug.sdk.api.UGApiClient;
import com.ug.sdk.api.UGApiCallback;
import com.ug.sdk.api.UGApiRequest;
import com.ug.sdk.api.UGApiResponse;

/**
 * 游戏服务
 * 处理游戏初始化、事件上报等接口
 */
public class GameService {

    private static volatile GameService sInstance;
    private Context mContext;

    private GameService() {}

    public static GameService getInstance() {
        if (sInstance == null) {
            synchronized (GameService.class) {
                if (sInstance == null) {
                    sInstance = new GameService();
                }
            }
        }
        return sInstance;
    }

    public void init(Context context) {
        this.mContext = context.getApplicationContext();
    }

    /**
     * 游戏初始化
     * 接口地址: https://api.e7j.cn/api/game/init
     */
    public void gameInit(final UGCallback<UGApiResponse> callback) {
        UGApiRequest request = new UGApiRequest(ApiConfig.getGameInitUrl(), "POST");
        
        // 添加设备信息到加密参数中
        // 根据API文档 1.3 data参数（加密内容）
        InitParams initParams = UGPlatform.getInstance().getInitParams();
        if (initParams != null) {
            request.addParam("appid", initParams.getGameId());
            request.addParam("packageName", mContext != null ? mContext.getPackageName() : "");
            request.addParam("chnId", initParams.getChannelId());
            request.addParam("channel", initParams.getChannelId());
            request.addParam("sdkVersion", UGPlatform.SDK_VERSION);
            request.addParam("device", "2");  // 安卓=2
        }
        // TODO: 添加更多设备信息（oaid, udid, manufacturer, phoneModel等）
        
        UGApiClient.getInstance().post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UGLog.d("游戏初始化成功");
                    if (callback != null) {
                        callback.onSuccess(response);
                    }
                } else {
                    UGLog.e("游戏初始化失败: " + response.getMsg());
                    if (callback != null) {
                        callback.onError(response.getCode(), response.getMsg());
                    }
                }
            }

            @Override
            public void onError(int code, String message) {
                UGLog.e("游戏初始化网络错误: " + message);
                if (callback != null) {
                    callback.onError(code, message);
                }
            }
        });
    }

    /**
     * 游戏事件上报
     * 接口地址: https://api.e7j.cn/api/game/event
     * 
     * @param uid 用户ID
     * @param username 用户名
     * @param roleName 角色名称
     * @param roleId 角色ID
     * @param roleLevel 角色等级
     * @param serverId 服务器ID
     * @param serverName 服务器名称
     * @param type 数据类型(1=进入游戏, 2=创建角色, 3=升级)
     * @param extendsInfo 扩展信息
     * @param roleCreatetime 角色创建时间
     */
    public void reportEvent(String uid, String username, String roleName, String roleId,
                           String roleLevel, String serverId, String serverName,
                           int type, String extendsInfo, long roleCreatetime,
                           final UGCallback<UGApiResponse> callback) {
        
        if (TextUtils.isEmpty(uid)) {
            UGLog.e("事件上报失败: uid为空");
            if (callback != null) {
                callback.onError(-1, "uid为空");
            }
            return;
        }

        UGApiRequest request = new UGApiRequest(ApiConfig.getGameEventUrl(), "POST");
        
        // 添加业务参数
        request.addParam("uid", uid);
        if (!TextUtils.isEmpty(username)) {
            request.addParam("username", username);
        }
        if (!TextUtils.isEmpty(roleName)) {
            request.addParam("roleName", roleName);
        }
        if (!TextUtils.isEmpty(roleId)) {
            request.addParam("roleId", roleId);
        }
        if (!TextUtils.isEmpty(roleLevel)) {
            request.addParam("roleLevel", roleLevel);
        }
        if (!TextUtils.isEmpty(serverId)) {
            request.addParam("serverId", serverId);
        }
        if (!TextUtils.isEmpty(serverName)) {
            request.addParam("serverName", serverName);
        }
        request.addParam("type", String.valueOf(type));
        if (!TextUtils.isEmpty(extendsInfo)) {
            request.addParam("extends", extendsInfo);
        }
        if (roleCreatetime > 0) {
            request.addParam("roleCreatetime", String.valueOf(roleCreatetime));
        }
        
        UGApiClient.getInstance().post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UGLog.d("事件上报成功");
                    if (callback != null) {
                        callback.onSuccess(response);
                    }
                } else {
                    UGLog.e("事件上报失败: " + response.getMsg());
                    if (callback != null) {
                        callback.onError(response.getCode(), response.getMsg());
                    }
                }
            }

            @Override
            public void onError(int code, String message) {
                UGLog.e("事件上报网络错误: " + message);
                if (callback != null) {
                    callback.onError(code, message);
                }
            }
        });
    }

    /**
     * 获取消息列表
     * 接口地址: https://api.e7j.cn/api/game/newslist
     */
    public void getNewsList(String uid, final UGCallback<UGApiResponse> callback) {
        if (TextUtils.isEmpty(uid)) {
            UGLog.e("获取消息列表失败: uid为空");
            if (callback != null) {
                callback.onError(-1, "uid为空");
            }
            return;
        }

        UGApiRequest request = new UGApiRequest(ApiConfig.getGameNewsListUrl(), "POST");
        request.addParam("uid", uid);
        
        UGApiClient.getInstance().post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UGLog.d("获取消息列表成功");
                    if (callback != null) {
                        callback.onSuccess(response);
                    }
                } else {
                    UGLog.e("获取消息列表失败: " + response.getMsg());
                    if (callback != null) {
                        callback.onError(response.getCode(), response.getMsg());
                    }
                }
            }

            @Override
            public void onError(int code, String message) {
                UGLog.e("获取消息列表网络错误: " + message);
                if (callback != null) {
                    callback.onError(code, message);
                }
            }
        });
    }
}
