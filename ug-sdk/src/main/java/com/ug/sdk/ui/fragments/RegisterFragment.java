package com.ug.sdk.ui.fragments;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.ug.common.UGLog;
import com.ug.common.data.LoginResult;
import com.ug.common.data.UGCallback;
import com.ug.sdk.service.RegisterService;
import com.ug.sdk.ui.base.BaseFragment;

/**
 * 注册界面Fragment
 */
public class RegisterFragment extends BaseFragment {

    private EditText mEtAccount;
    private EditText mEtPassword;
    private EditText mEtConfirmPwd;
    private EditText mEtEmail;
    private Button mBtnRegister;

    private RegisterCallback mRegisterCallback;

    public interface RegisterCallback {
        void onRegisterSuccess(LoginResult result);
        void onRegisterError(int code, String msg);
    }

    public void setRegisterCallback(RegisterCallback callback) {
        this.mRegisterCallback = callback;
    }

    @Override
    protected int getLayoutId() {
        return 0;
    }

    @Override
    protected void initViews(View view) {
        // 实际项目中使用XML布局和findViewById
    }

    @Override
    protected void initData() {
        UGLog.d(mTag + " initData");
    }

    /**
     * 执行注册
     */
    public void performRegister() {
        String account = mEtAccount != null ? mEtAccount.getText().toString().trim() : "";
        String password = mEtPassword != null ? mEtPassword.getText().toString().trim() : "";
        String confirmPwd = mEtConfirmPwd != null ? mEtConfirmPwd.getText().toString().trim() : "";
        String email = mEtEmail != null ? mEtEmail.getText().toString().trim() : "";

        if (account.isEmpty() || password.isEmpty()) {
            showToast("Please enter account and password");
            return;
        }

        if (!password.equals(confirmPwd)) {
            showToast("Passwords do not match");
            return;
        }

        showLoading();
        RegisterService.getInstance().register(account, password, email,
                new UGCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult data) {
                hideLoading();
                if (mRegisterCallback != null) {
                    mRegisterCallback.onRegisterSuccess(data);
                }
            }

            @Override
            public void onError(int code, String msg) {
                hideLoading();
                showToast(msg);
                if (mRegisterCallback != null) {
                    mRegisterCallback.onRegisterError(code, msg);
                }
            }
        });
    }
}
