package com.ug.common.data;

/**
 * 支付结果数据模型
 */
public class PayResult {

    private int code;            // 0=成功 其他=失败
    private String msg;
    private OrderInfo orderInfo;
    private String cpExtData;    // 游戏方扩展数据，原样返回

    public PayResult() {}

    public PayResult(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public PayResult(int code, String msg, OrderInfo orderInfo) {
        this.code = code;
        this.msg = msg;
        this.orderInfo = orderInfo;
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
    public OrderInfo getOrderInfo() { return orderInfo; }
    public String getCpExtData() { return cpExtData; }

    public void setCode(int code) { this.code = code; }
    public void setMsg(String msg) { this.msg = msg; }
    public void setOrderInfo(OrderInfo orderInfo) { this.orderInfo = orderInfo; }
    public void setCpExtData(String cpExtData) { this.cpExtData = cpExtData; }

    public boolean isSuccess() {
        return code == 0;
    }

    @Override
    public String toString() {
        return "PayResult{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", orderInfo=" + orderInfo +
                '}';
    }
}
