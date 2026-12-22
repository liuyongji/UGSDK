package com.ug.common.data;

import com.google.gson.annotations.SerializedName;

/**
 * 支付订单信息数据模型
 */
public class OrderInfo {

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("product_id")
    private String productId;

    @SerializedName("product_name")
    private String productName;

    @SerializedName("product_desc")
    private String productDesc;

    @SerializedName("price")
    private double price;          // 单位：元

    @SerializedName("currency")
    private String currency;       // 货币类型：USD/CNY 等

    @SerializedName("server_id")
    private String serverId;

    @SerializedName("role_id")
    private String roleId;

    @SerializedName("role_name")
    private String roleName;

    @SerializedName("role_level")
    private int roleLevel;

    @SerializedName("cp_order_id")
    private String cpOrderId;      // 游戏方订单号

    @SerializedName("cp_ext_data")
    private String cpExtData;      // 游戏方扩展数据，支付结果会原样返回

    @SerializedName("notify_url")
    private String notifyUrl;

    @SerializedName("sign")
    private String sign;

    @SerializedName("sign_type")
    private String signType;

    @SerializedName("timestamp")
    private long timestamp;

    @SerializedName("status")
    private int status;            // 0=待支付 1=支付成功 2=支付失败 3=已取消

    public OrderInfo() {}

    // ===== Getters =====
    public String getOrderId() { return orderId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductDesc() { return productDesc; }
    public double getPrice() { return price; }
    public String getCurrency() { return currency; }
    public String getServerId() { return serverId; }
    public String getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public int getRoleLevel() { return roleLevel; }
    public String getCpOrderId() { return cpOrderId; }
    public String getCpExtData() { return cpExtData; }
    public String getNotifyUrl() { return notifyUrl; }
    public String getSign() { return sign; }
    public String getSignType() { return signType; }
    public long getTimestamp() { return timestamp; }
    public int getStatus() { return status; }

    // ===== Setters =====
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setProductId(String productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setProductDesc(String productDesc) { this.productDesc = productDesc; }
    public void setPrice(double price) { this.price = price; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setServerId(String serverId) { this.serverId = serverId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public void setRoleLevel(int roleLevel) { this.roleLevel = roleLevel; }
    public void setCpOrderId(String cpOrderId) { this.cpOrderId = cpOrderId; }
    public void setCpExtData(String cpExtData) { this.cpExtData = cpExtData; }
    public void setNotifyUrl(String notifyUrl) { this.notifyUrl = notifyUrl; }
    public void setSign(String sign) { this.sign = sign; }
    public void setSignType(String signType) { this.signType = signType; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setStatus(int status) { this.status = status; }

    @Override
    public String toString() {
        return "OrderInfo{" +
                "orderId='" + orderId + '\'' +
                ", productId='" + productId + '\'' +
                ", price=" + price +
                ", status=" + status +
                '}';
    }
}
