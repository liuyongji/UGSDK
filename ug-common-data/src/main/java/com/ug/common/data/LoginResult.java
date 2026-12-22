package com.ug.common.data;

/**
 * 登录结果数据模型
 */
public class LoginResult {

    private int code;            // 0=成功 其他=失败
    private String msg;
    private UserInfo userInfo;
    private String thirdPartyToken;  // 第三方平台token（第三方登录时返回）

    public LoginResult() {}

    public LoginResult(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public LoginResult(int code, String msg, UserInfo userInfo) {
        this.code = code;
        this.msg = msg;
        this.userInfo = userInfo;
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
    public UserInfo getUserInfo() { return userInfo; }
    public String getThirdPartyToken() { return thirdPartyToken; }

    public void setCode(int code) { this.code = code; }
    public void setMsg(String msg) { this.msg = msg; }
    public void setUserInfo(UserInfo userInfo) { this.userInfo = userInfo; }
    public void setThirdPartyToken(String thirdPartyToken) { this.thirdPartyToken = thirdPartyToken; }

    public boolean isSuccess() {
        return code == 0;
    }

    @Override
    public String toString() {
        return "LoginResult{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", userInfo=" + userInfo +
                '}';
    }
}
