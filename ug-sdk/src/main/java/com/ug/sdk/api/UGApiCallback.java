package com.ug.sdk.api;

/**
 * 网络请求回调接口
 */
public interface UGApiCallback {

    /**
     * 请求成功
     *
     * @param response 响应对象
     */
    void onSuccess(UGApiResponse response);

    /**
     * 请求失败（网络错误等）
     *
     * @param code    错误码
     * @param message 错误信息
     */
    void onError(int code, String message);
}
