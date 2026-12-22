package com.ug.common.data;

/**
 * 统一回调接口
 * 游戏层通过此接口接收SDK的异步回调结果
 *
 * @param <T> 回调数据类型
 */
public interface UGCallback<T> {

    /**
     * 操作成功回调
     *
     * @param data 返回数据
     */
    void onSuccess(T data);

    /**
     * 操作失败回调
     *
     * @param code 错误码
     * @param msg  错误信息
     */
    void onError(int code, String msg);
}
