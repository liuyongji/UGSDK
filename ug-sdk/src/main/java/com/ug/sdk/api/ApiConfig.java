package com.ug.sdk.api;

/**
 * API服务端配置
 * 管理所有后端接口URL
 */
public class ApiConfig {

    // 基础URL配置
    private static String sApiBaseUrl = "https://api.e7j.cn/";      // API基础URL
    private static String sPayBaseUrl = "https://pay.e7j.cn/";      // 支付基础URL
    private static String sImageBaseUrl = "https://image.e7j.cn/";  // 图片资源URL

    // API接口路径
    private static final String PATH_USER_LOGIN = "/api/user/login";
    private static final String PATH_USER_REG = "/api/user/reg";
    private static final String PATH_USER_SEND_CODE = "/api/user/sendcode";
    private static final String PATH_USER_MOBILE_LOGIN = "/api/user/mobilelogin";
    private static final String PATH_USER_BIND_MOBILE = "/api/user/bindmobile";
    private static final String PATH_USER_UPDATE_PWD = "/api/user/uppwd";
    private static final String PATH_USER_UPDATE_PWD_BY_MOBILE = "/api/user/uppwdbymobile";
    private static final String PATH_USER_BIND_REAL_NAME = "/api/user/bindreadname";
    private static final String PATH_GUEST_LOGIN = "/api/user/guestlogin";
    private static final String PATH_THIRD_LOGIN = "/api/user/thirdlogin";
    private static final String PATH_USER_LOGOUT = "/api/user/logout";
    private static final String PATH_GUEST_UPGRADE = "/api/user/guestupgrade";
    private static final String PATH_BIND_ACCOUNT = "/api/user/bindaccount";
    private static final String PATH_CREATE_ORDER = "/pay/createorder";
    private static final String PATH_QUERY_ORDER = "/pay/queryorder";
    private static final String PATH_NOTIFY_PAY = "/pay/notify";
    
    private static final String PATH_GAME_INIT = "/api/game/init";
    private static final String PATH_GAME_EVENT = "/api/game/event";
    private static final String PATH_GAME_NEWS_LIST = "/api/game/newslist";
    private static final String PATH_GAME_GET_WX_INFO = "/api/game/getwxinfo";
    private static final String PATH_GAME_GET_CUSTOMER_SERVICE = "/api/game/getCustomerService";
    private static final String PATH_GAME_PAY_UPLOAD = "/api/game/payupload";
    private static final String PATH_GAME_HOT_UPDATE = "/api/game/hotUpdate";
    private static final String PATH_GAME_GET_AGREEMENT = "/api/game/getAgreement";
    
    private static final String PATH_PAY_PAYMENTS = "/pay/payments";
    private static final String PATH_PAY_ORDER = "/pay/order";
    private static final String PATH_PAY_ORDER_PARAMS_REMARK = "/pay/orderParamsRemark";
    private static final String PATH_PAY_ORDER_STATUS = "/order/status";
    
    private static final String PATH_USER_CHECK_TIMEOUT = "/api/user/checkusertimeout";

    /**
     * 设置自定义服务端地址
     */
    public static void setApiBaseUrl(String baseUrl) {
        if (baseUrl != null && !baseUrl.isEmpty()) {
            sApiBaseUrl = baseUrl;
            if (sApiBaseUrl.endsWith("/")) {
                sApiBaseUrl = sApiBaseUrl.substring(0, sApiBaseUrl.length() - 1);
            }
        }
    }

    public static void setPayBaseUrl(String baseUrl) {
        if (baseUrl != null && !baseUrl.isEmpty()) {
            sPayBaseUrl = baseUrl;
            if (sPayBaseUrl.endsWith("/")) {
                sPayBaseUrl = sPayBaseUrl.substring(0, sPayBaseUrl.length() - 1);
            }
        }
    }

    public static String getApiBaseUrl() {
        return sApiBaseUrl;
    }

    public static String getPayBaseUrl() {
        return sPayBaseUrl;
    }

    public static String getImageBaseUrl() {
        return sImageBaseUrl;
    }

    // ===== 用户相关接口URL =====

    public static String getGuestLoginUrl()       { return sApiBaseUrl + PATH_GUEST_LOGIN; }
    public static String getLoginUrl()            { return sApiBaseUrl + PATH_USER_LOGIN; }
    public static String getThirdLoginUrl()       { return sApiBaseUrl + PATH_THIRD_LOGIN; }
    public static String getUserInfoUrl()         { return sApiBaseUrl + PATH_USER_LOGIN; }
    public static String getLogoutUrl()           { return sApiBaseUrl + PATH_USER_LOGOUT; }
    public static String getRegisterUrl()         { return sApiBaseUrl + PATH_USER_REG; }
    public static String getGuestUpgradeUrl()     { return sApiBaseUrl + PATH_GUEST_UPGRADE; }
    public static String getBindAccountUrl()      { return sApiBaseUrl + PATH_BIND_ACCOUNT; }
    public static String getUserLoginUrl()        { return sApiBaseUrl + PATH_USER_LOGIN; }
    public static String getUserRegUrl()          { return sApiBaseUrl + PATH_USER_REG; }
    public static String getUserSendCodeUrl()     { return sApiBaseUrl + PATH_USER_SEND_CODE; }
    public static String getUserMobileLoginUrl()  { return sApiBaseUrl + PATH_USER_MOBILE_LOGIN; }
    public static String getUserBindMobileUrl()   { return sApiBaseUrl + PATH_USER_BIND_MOBILE; }
    public static String getUserUpdatePwdUrl()    { return sApiBaseUrl + PATH_USER_UPDATE_PWD; }
    public static String getUserUpdatePwdByMobileUrl() { return sApiBaseUrl + PATH_USER_UPDATE_PWD_BY_MOBILE; }
    public static String getUserBindRealNameUrl() { return sApiBaseUrl + PATH_USER_BIND_REAL_NAME; }
    public static String getUserCheckTimeoutUrl() { return sApiBaseUrl + PATH_USER_CHECK_TIMEOUT; }

    // ===== 游戏相关接口URL =====

    public static String getGameInitUrl()              { return sApiBaseUrl + PATH_GAME_INIT; }
    public static String getGameEventUrl()             { return sApiBaseUrl + PATH_GAME_EVENT; }
    public static String getGameNewsListUrl()          { return sApiBaseUrl + PATH_GAME_NEWS_LIST; }
    public static String getGameWxInfoUrl()            { return sApiBaseUrl + PATH_GAME_GET_WX_INFO; }
    public static String getGameCustomerServiceUrl()   { return sApiBaseUrl + PATH_GAME_GET_CUSTOMER_SERVICE; }
    public static String getGamePayUploadUrl()         { return sApiBaseUrl + PATH_GAME_PAY_UPLOAD; }
    public static String getGameHotUpdateUrl()         { return sApiBaseUrl + PATH_GAME_HOT_UPDATE; }
    public static String getGameAgreementUrl()         { return sApiBaseUrl + PATH_GAME_GET_AGREEMENT; }

    // ===== 支付相关接口URL =====
    
    public static String getCreateOrderUrl()         { return sPayBaseUrl + PATH_CREATE_ORDER; }
    public static String getQueryOrderUrl()          { return sPayBaseUrl + PATH_QUERY_ORDER; }
    public static String getNotifyPayUrl()           { return sPayBaseUrl + PATH_NOTIFY_PAY; }
    public static String getPayPaymentsUrl()         { return sPayBaseUrl + PATH_PAY_PAYMENTS; }
    public static String getPayOrderUrl()              { return sPayBaseUrl + PATH_PAY_ORDER; }
    public static String getPayOrderParamsRemarkUrl()  { return sPayBaseUrl + PATH_PAY_ORDER_PARAMS_REMARK; }
    public static String getPayOrderStatusUrl()        { return sPayBaseUrl + PATH_PAY_ORDER_STATUS; }
}
