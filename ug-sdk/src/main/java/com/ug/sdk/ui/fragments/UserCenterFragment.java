package com.ug.sdk.ui.fragments;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.ug.common.UGLog;
import com.ug.common.data.UGCallback;
import com.ug.common.data.UserInfo;
import com.ug.sdk.service.LoginService;
import com.ug.sdk.ui.base.BaseFragment;

/**
 * 用户中心界面Fragment
 * 显示用户信息、提供切换账号、修改密码、客服等功能
 */
public class UserCenterFragment extends BaseFragment {

    private TextView mTvUserName;
    private TextView mTvUserId;
    private TextView mTvLoginType;
    private Button mBtnSwitchAccount;
    private Button mBtnChangePassword;
    private Button mBtnBindAccount;
    private Button mBtnCustomerService;
    private Button mBtnLogout;

    private UserCenterCallback mCallback;

    public interface UserCenterCallback {
        void onSwitchAccount();
        void onChangePassword();
        void onBindAccount();
        void onCustomerService();
        void onLogout();
    }

    public void setCallback(UserCenterCallback callback) {
        this.mCallback = callback;
    }

    @Override
    protected int getLayoutId() {
        return 0;
    }

    @Override
    protected void initViews(View view) {}

    @Override
    protected void initData() {
        UGLog.d(mTag + " initData");
        updateUserInfo();
    }

    private void updateUserInfo() {
        UserInfo userInfo = LoginService.getInstance().getCurrentUser();
        if (userInfo != null) {
            if (mTvUserName != null) mTvUserName.setText(userInfo.getUserName());
            if (mTvUserId != null) mTvUserId.setText("ID: " + userInfo.getUid());

            String loginTypeStr;
            switch (userInfo.getLoginType()) {
                case 1: loginTypeStr = "Guest"; break;
                case 2: loginTypeStr = "Account"; break;
                case 3: loginTypeStr = "Google"; break;
                case 4: loginTypeStr = "Facebook"; break;
                case 5: loginTypeStr = "Twitter"; break;
                case 6: loginTypeStr = "Apple"; break;
                default: loginTypeStr = "Unknown"; break;
            }
            if (mTvLoginType != null) mTvLoginType.setText("Login Type: " + loginTypeStr);
        }
    }

    /**
     * 登出
     */
    public void performLogout() {
        showLoading();
        LoginService.getInstance().logout(new UGCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                hideLoading();
                if (mCallback != null) mCallback.onLogout();
            }

            @Override
            public void onError(int code, String msg) {
                hideLoading();
                if (mCallback != null) mCallback.onLogout();
            }
        });
    }
}
