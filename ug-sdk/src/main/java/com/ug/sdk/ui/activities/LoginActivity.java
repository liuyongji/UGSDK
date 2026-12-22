package com.ug.sdk.ui.activities;

import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import com.ug.common.UGLog;
import com.ug.common.data.LoginResult;
import com.ug.sdk.ui.base.BaseActivity;
import com.ug.sdk.ui.fragments.LoginFragment;

/**
 * 登录流程Activity
 * 作为登录流程的容器，承载LoginFragment及其子流程
 */
public class LoginActivity extends BaseActivity {

    private static final int CONTAINER_ID = 0x1001;

    private LoginResult mLoginResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建容器布局（实际项目应使用XML布局）
        FrameLayout container = new FrameLayout(this);
        container.setId(CONTAINER_ID);
        setContentView(container);
    }

    @Override
    protected Fragment getFirstFragment() {
        LoginFragment fragment = new LoginFragment();
        fragment.setLoginCallback(new LoginFragment.LoginCallback() {
            @Override
            public void onLoginSuccess(LoginResult result) {
                mLoginResult = result;
                finishWithResult(RESULT_OK, null);
            }

            @Override
            public void onLoginError(int code, String msg) {
                // 错误已在Fragment中处理
            }

            @Override
            public void onRegisterClick() {
                // 跳转到注册页面
                RegisterActivity.start(LoginActivity.this);
            }

            @Override
            public void onForgotPwdClick() {
                // 跳转到重置密码页面
                ResetPasswordActivity.start(LoginActivity.this);
            }

            @Override
            public void onGoogleLoginClick() {
                // 启动Google登录流程
                UGLog.d("Google login clicked");
            }

            @Override
            public void onFacebookLoginClick() {
                // 启动Facebook登录流程
                UGLog.d("Facebook login clicked");
            }
        });
        return fragment;
    }

    @Override
    protected int getFragmentContainerId() {
        return CONTAINER_ID;
    }

    public LoginResult getLoginResult() {
        return mLoginResult;
    }
}
