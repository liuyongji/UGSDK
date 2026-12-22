package com.ug.sdk.service;

import com.ug.common.UGLog;
import com.ug.common.data.LoginResult;
import com.ug.common.data.UGCallback;

/**
 * 第三方授权服务
 * 封装Google、Facebook、Twitter等第三方平台的授权逻辑
 * 
 * 注意：实际的第三方SDK授权在ui层通过各平台SDK完成，
 * 本Service主要负责将授权结果发送到UGSDK服务端进行验证
 */
public class ThirdPartyAuthService {

    private static ThirdPartyAuthService sInstance;

    // 第三方平台类型常量
    public static final int TYPE_GOOGLE = 3;
    public static final int TYPE_FACEBOOK = 4;
    public static final int TYPE_TWITTER = 5;
    public static final int TYPE_APPLE = 6;

    private ThirdPartyAuthService() {}

    public static ThirdPartyAuthService getInstance() {
        if (sInstance == null) {
            synchronized (ThirdPartyAuthService.class) {
                if (sInstance == null) {
                    sInstance = new ThirdPartyAuthService();
                }
            }
        }
        return sInstance;
    }

    /**
     * 通过第三方平台授权并登录
     * 实际由LoginService的thirdPartyLogin完成
     *
     * @param loginType 平台类型
     * @param token     第三方平台Token
     * @param uid       第三方平台用户ID
     */
    public void authAndLogin(int loginType, String token, String uid,
                             UGCallback<LoginResult> callback) {
        UGLog.d("ThirdPartyAuth: type=" + loginType + ", uid=" + uid);
        LoginService.getInstance().thirdPartyLogin(loginType, token, uid, callback);
    }

    /**
     * 获取平台类型名称
     */
    public static String getTypeName(int loginType) {
        switch (loginType) {
            case TYPE_GOOGLE: return "Google";
            case TYPE_FACEBOOK: return "Facebook";
            case TYPE_TWITTER: return "Twitter";
            case TYPE_APPLE: return "Apple";
            default: return "Unknown";
        }
    }
}
