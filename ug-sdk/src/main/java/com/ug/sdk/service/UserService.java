package com.ug.sdk.service;

import com.ug.common.UGLog;
import com.ug.common.data.UGCallback;
import com.ug.common.data.UserInfo;
import com.ug.sdk.api.ApiConfig;
import com.ug.sdk.api.UGApiCallback;
import com.ug.sdk.api.UGApiClient;
import com.ug.sdk.api.UGApiRequest;
import com.ug.sdk.api.UGApiResponse;
import com.ug.common.JsonUtil;
import com.ug.sdk.store.UGStore;

/**
 * 用户信息服务
 * 获取/更新用户信息，实名认证等
 */
public class UserService {

    private static UserService sInstance;
    private UGApiClient mApiClient;

    private UserService() {
        mApiClient = UGApiClient.getInstance();
    }

    public static UserService getInstance() {
        if (sInstance == null) {
            synchronized (UserService.class) {
                if (sInstance == null) {
                    sInstance = new UserService();
                }
            }
        }
        return sInstance;
    }

    /**
     * 获取用户信息
     */
    public void getUserInfo(final UGCallback<UserInfo> callback) {
        UGApiRequest request = UGApiRequest.get(ApiConfig.getUserInfoUrl());

        mApiClient.get(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UserInfo userInfo = JsonUtil.fromJson(
                            response.getData().toString(), UserInfo.class);
                    if (userInfo != null) {
                        UGStore.getInstance(null).saveUserInfo(userInfo);
                    }
                    if (callback != null) callback.onSuccess(userInfo);
                } else {
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                UGLog.e("getUserInfo error: " + message);
                if (callback != null) callback.onError(code, message);
            }
        });
    }

    /**
     * 提交角色信息（进入游戏时调用）
     */
    public void submitRoleInfo(String serverId, String roleId, String roleName,
                               int roleLevel, final UGCallback<Void> callback) {
        // 提交角色信息可以通过update user info接口实现
        UGApiRequest request = UGApiRequest.post(ApiConfig.getUserInfoUrl())
                .addParam("server_id", serverId)
                .addParam("role_id", roleId)
                .addParam("role_name", roleName)
                .addParam("role_level", String.valueOf(roleLevel));

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    if (callback != null) callback.onSuccess(null);
                } else {
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                if (callback != null) callback.onError(code, message);
            }
        });
    }
}
