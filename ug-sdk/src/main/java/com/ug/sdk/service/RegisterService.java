package com.ug.sdk.service;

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
import com.ug.common.JsonUtil;

/**
 * 注册业务服务
 * 负责账号注册、手机号注册
 */
public class RegisterService {

    private static RegisterService sInstance;
    private UGApiClient mApiClient;

    private RegisterService() {
        mApiClient = UGApiClient.getInstance();
    }

    public static RegisterService getInstance() {
        if (sInstance == null) {
            synchronized (RegisterService.class) {
                if (sInstance == null) {
                    sInstance = new RegisterService();
                }
            }
        }
        return sInstance;
    }

    /**
     * 账号密码注册
     *
     * @param account  账号
     * @param password 密码
     * @param email    邮箱（可选）
     */
    public void register(String account, String password, String email,
                         final UGCallback<LoginResult> callback) {
        if (TextUtils.isEmpty(account) || TextUtils.isEmpty(password)) {
            if (callback != null) callback.onError(-1, "Account or password is empty");
            return;
        }

        UGApiRequest request = UGApiRequest.post(ApiConfig.getRegisterUrl())
                .addParam("account", account)
                .addParam("password", password);

        if (!TextUtils.isEmpty(email)) {
            request.addParam("email", email);
        }

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UserInfo userInfo = JsonUtil.fromJson(
                            response.getData().toString(), UserInfo.class);
                    LoginResult result = new LoginResult(0, "success", userInfo);
                    if (callback != null) callback.onSuccess(result);
                } else {
                    if (callback != null) callback.onError(response.getCode(), response.getMsg());
                }
            }

            @Override
            public void onError(int code, String message) {
                UGLog.e("register error: " + message);
                if (callback != null) callback.onError(code, message);
            }
        });
    }

    /**
     * 游客升级为正式账号
     *
     * @param account  新账号
     * @param password 新密码
     */
    public void guestUpgrade(String account, String password,
                             final UGCallback<LoginResult> callback) {
        if (TextUtils.isEmpty(account) || TextUtils.isEmpty(password)) {
            if (callback != null) callback.onError(-1, "Account or password is empty");
            return;
        }

        UGApiRequest request = UGApiRequest.post(ApiConfig.getGuestUpgradeUrl())
                .addParam("account", account)
                .addParam("password", password);

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    UserInfo userInfo = JsonUtil.fromJson(
                            response.getData().toString(), UserInfo.class);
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

    /**
     * 绑定第三方账号
     *
     * @param loginType      第三方类型
     * @param thirdPartyToken 第三方token
     */
    public void bindThirdParty(int loginType, String thirdPartyToken,
                               final UGCallback<LoginResult> callback) {
        UGApiRequest request = UGApiRequest.post(ApiConfig.getBindAccountUrl())
                .addParam("login_type", String.valueOf(loginType))
                .addParam("third_token", thirdPartyToken);

        mApiClient.post(request, new UGApiCallback() {
            @Override
            public void onSuccess(UGApiResponse response) {
                if (response.isSuccess()) {
                    LoginResult result = new LoginResult(0, "success");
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
}
