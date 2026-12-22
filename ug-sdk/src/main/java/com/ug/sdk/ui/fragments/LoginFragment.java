package com.ug.sdk.ui.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ug.common.UGLog;
import com.ug.common.data.LoginResult;
import com.ug.common.data.UGCallback;
import com.ug.sdk.service.LoginService;
import com.ug.sdk.ui.base.BaseFragment;

/**
 * 登录界面Fragment
 * 支持账号密码登录、游客登录、第三方登录按钮
 */
public class LoginFragment extends BaseFragment {

    private EditText mEtAccount;
    private EditText mEtPassword;
    private Button mBtnLogin;
    private Button mBtnGuestLogin;
    private TextView mTvRegister;
    private TextView mTvForgotPwd;
    private LinearLayout mLayoutThirdParty;

    // 第三方登录按钮
    private Button mBtnGoogle;
    private Button mBtnFacebook;

    private LoginCallback mLoginCallback;

    public interface LoginCallback {
        void onLoginSuccess(LoginResult result);
        void onLoginError(int code, String msg);
        void onRegisterClick();
        void onForgotPwdClick();
        void onGoogleLoginClick();
        void onFacebookLoginClick();
    }

    public void setLoginCallback(LoginCallback callback) {
        this.mLoginCallback = callback;
    }

    @Override
    protected int getLayoutId() {
        // 实际项目应使用XML布局，这里返回0由Activity动态创建
        return 0;
    }

    @Override
    protected void initViews(View view) {
        // 实际项目中使用findViewById绑定
        // mEtAccount = view.findViewById(R.id.et_account);
        // mEtPassword = view.findViewById(R.id.et_password);
        // mBtnLogin = view.findViewById(R.id.btn_login);
        // mBtnGuestLogin = view.findViewById(R.id.btn_guest_login);
        // mTvRegister = view.findViewById(R.id.tv_register);
        // mTvForgotPwd = view.findViewById(R.id.tv_forgot_pwd);
        // mLayoutThirdParty = view.findViewById(R.id.layout_third_party);
        // mBtnGoogle = view.findViewById(R.id.btn_google);
        // mBtnFacebook = view.findViewById(R.id.btn_facebook);
    }

    @Override
    protected void initData() {
        UGLog.d(mTag + " initData");
    }

    /**
     * 账号密码登录
     */
    public void performLogin() {
        String account = mEtAccount != null ? mEtAccount.getText().toString().trim() : "";
        String password = mEtPassword != null ? mEtPassword.getText().toString().trim() : "";

        if (account.isEmpty() || password.isEmpty()) {
            showToast("Please enter account and password");
            if (mLoginCallback != null) {
                mLoginCallback.onLoginError(-1, "Account or password is empty");
            }
            return;
        }

        showLoading();
        LoginService.getInstance().login(account, password, new UGCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult data) {
                hideLoading();
                if (mLoginCallback != null) {
                    mLoginCallback.onLoginSuccess(data);
                }
            }

            @Override
            public void onError(int code, String msg) {
                hideLoading();
                showToast(msg);
                if (mLoginCallback != null) {
                    mLoginCallback.onLoginError(code, msg);
                }
            }
        });
    }

    /**
     * 游客登录
     */
    public void performGuestLogin() {
        showLoading();
        LoginService.getInstance().guestLogin(new UGCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult data) {
                hideLoading();
                if (mLoginCallback != null) {
                    mLoginCallback.onLoginSuccess(data);
                }
            }

            @Override
            public void onError(int code, String msg) {
                hideLoading();
                showToast(msg);
                if (mLoginCallback != null) {
                    mLoginCallback.onLoginError(code, msg);
                }
            }
        });
    }

    @Override
    public boolean onBackPressed() {
        // 登录界面按返回键退出Activity
        if (getActivity() != null) {
            getActivity().finish();
        }
        return true;
    }
}
