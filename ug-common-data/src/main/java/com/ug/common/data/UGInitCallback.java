package com.ug.common.data;

/**
 * 简单回调接口（无返回数据）
 * 用于gameInit等不需要返回数据的接口
 */
public interface UGInitCallback {

    /**
     * 初始化成功回调
     */
    void onSuccess();

    /**
     * 初始化失败回调
     *
     * @param code 错误码
     * @param msg  错误信息
     */
    void onError(int code, String msg);
}
