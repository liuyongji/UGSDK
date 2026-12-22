package com.ug.sdk.service;

import android.content.Context;
import android.text.TextUtils;

import com.ug.common.UGLog;
import com.ug.common.data.LoginResult;
import com.ug.common.data.UGCallback;
import com.ug.common.data.UserInfo;
import com.ug.sdk.api.ApiConfig;
import com.ug.sdk.api.UGApiCallback;
import com.ug.sdk.api.UGApiClient;
import com.ug.sdk.api.UGApiRequest;
import com.ug.sdk.api.UGApiResponse;
import com.ug.sdk.store.UGStore;
import com.ug.common.JsonUtil;

/**
 * 登录业务服务
 * 负责游客登录、账号密码登录、第三方登录、自动登录、登出
 */
public class LoginService {

    private static LoginService sInstance;
    private UGApiClient mApiClient;
    private UGStore mStore;

    private LoginService() {
        mApiClient = UGApiClient.getInstance();
    }

    public static LoginService getInstance() {
        if (sInstance == null) {
            synchronized (LoginService.class) {
                if (sInstance == null) {
                    sInstance = new LoginService();
                }
            }
        }
        return sInstance;
    }

    public void init(Context context) {
        mStore = UGStore.getInstance(context);
    }

    // ===== 游客登录 =====

    /**
     * 游客登录
     * 无需账号密码，自动生成游客账号
     */
    public void guestLogin(final UGCallback<LoginResult> callback) {
        UGApiRequest request = UGApiRequest.post(ApiConfig.getGuestLoginUrl());

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UserInfo userInfo = JsonUtil.fromJson(
                            response.getData().toString(), UserInfo.class);
                    if (userInfo != null) {
                        mStore.saveUserInfo(userInfo);
                        mApiClient.setToken(userInfo.getToken());
                    }
                    LoginResult result = new LoginResult(0, "success", userInfo);
                    if (callback != null) callback.onSuccess(result);
                } else {
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                UGLog.e("guestLogin error: " + message);
                if (callback != null) callback.onError(code, message);
            }
        });
    }

    // ===== 账号密码登录 =====

    /**
     * 账号密码登录
     */
    public void login(String account, String password, final UGCallback<LoginResult> callback) {
        if (TextUtils.isEmpty(account) || TextUtils.isEmpty(password)) {
            if (callback != null) callback.onError(-1, "Account or password is empty");
            return;
        }

        UGApiRequest request = UGApiRequest.post(ApiConfig.getLoginUrl())
                .addParam("account", account)
                .addParam("password", password);

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UserInfo userInfo = JsonUtil.fromJson(
                            response.getData().toString(), UserInfo.class);
                    if (userInfo != null) {
                        mStore.saveUserInfo(userInfo);
                        mApiClient.setToken(userInfo.getToken());
                    }
                    LoginResult result = new LoginResult(0, "success", userInfo);
                    if (callback != null) callback.onSuccess(result);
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

    // ===== 第三方登录 =====

    /**
     * 第三方登录
     *
     * @param loginType      登录类型：3=Google 4=Facebook 5=Twitter 6=Apple
     * @param thirdPartyToken 第三方平台获取的token
     * @param thirdPartyUid   第三方平台用户ID
     */
    public void thirdPartyLogin(int loginType, String thirdPartyToken, String thirdPartyUid,
                                final UGCallback<LoginResult> callback) {
        UGApiRequest request = UGApiRequest.post(ApiConfig.getThirdLoginUrl())
                .addParam("login_type", String.valueOf(loginType))
                .addParam("third_token", thirdPartyToken)
                .addParam("third_uid", thirdPartyUid);

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UserInfo userInfo = JsonUtil.fromJson(
                            response.getData().toString(), UserInfo.class);
                    if (userInfo != null) {
                        userInfo.setLoginType(loginType);
                        mStore.saveUserInfo(userInfo);
                        mApiClient.setToken(userInfo.getToken());
                    }
                    LoginResult result = new LoginResult(0, "success", userInfo);
                    if (callback != null) callback.onSuccess(result);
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

    // ===== 自动登录 =====

    /**
     * 自动登录（使用本地缓存的token）
     */
    public void autoLogin(final UGCallback<LoginResult> callback) {
        UserInfo cachedUser = mStore.getUserInfo();
        if (cachedUser == null || TextUtils.isEmpty(cachedUser.getToken())) {
            if (callback != null) callback.onError(-1, "No cached user");
            return;
        }

        // 使用缓存的token验证有效性
        mApiClient.setToken(cachedUser.getToken());

        UGApiRequest request = UGApiRequest.get(ApiConfig.getUserInfoUrl());

        mApiClient.get(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UserInfo userInfo = JsonUtil.fromJson(
                            response.getData().toString(), UserInfo.class);
                    if (userInfo != null) {
                        // 保留原有token
                        userInfo.setToken(cachedUser.getToken());
                        mStore.saveUserInfo(userInfo);
                    }
                    LoginResult result = new LoginResult(0, "success", userInfo);
                    if (callback != null) callback.onSuccess(result);
                } else {
                    // token失效，清除缓存
                    mStore.clearUserInfo();
                    mApiClient.setToken("");
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                if (callback != null) callback.onError(code, message);
            }
        });
    }

    // ===== 登出 =====

    /**
     * 登出
     */
    public void logout(final UGCallback<Void> callback) {
        UGApiRequest request = UGApiRequest.post(ApiConfig.getLogoutUrl());

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                mStore.clearUserInfo();
                mApiClient.setToken("");
                if (callback != null) callback.onSuccess(null);
            }

            @Override
            public void onError(int code, String message) {
                // 即使服务端失败也清除本地缓存
                mStore.clearUserInfo();
                mApiClient.setToken("");
                if (callback != null) callback.onError(code, message);
            }
        });
    }

    /**
     * 获取当前登录用户信息
     */
    public UserInfo getCurrentUser() {
        return mStore.getUserInfo();
    }

    /**
     * 判断是否已登录
     */
    public boolean isLoggedIn() {
        UserInfo user = mStore.getUserInfo();
        return user != null && !TextUtils.isEmpty(user.getToken());
    }
}
