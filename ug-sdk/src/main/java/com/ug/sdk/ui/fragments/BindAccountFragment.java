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
 * 账号绑定界面Fragment
 * 用于游客账号绑定为正式账号，或绑定第三方账号
 */
public class BindAccountFragment extends BaseFragment {

    private EditText mEtAccount;
    private EditText mEtPassword;
    private Button mBtnBind;

    private BindCallback mBindCallback;

    public interface BindCallback {
        void onBindSuccess(LoginResult result);
        void onBindError(int code, String msg);
    }

    public void setBindCallback(BindCallback callback) {
        this.mBindCallback = callback;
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
    }

    /**
     * 执行游客升级绑定
     */
    public void performBind() {
        String account = mEtAccount != null ? mEtAccount.getText().toString().trim() : "";
        String password = mEtPassword != null ? mEtPassword.getText().toString().trim() : "";

        if (account.isEmpty() || password.isEmpty()) {
            showToast("Please enter account and password");
            return;
        }

        showLoading();
        RegisterService.getInstance().guestUpgrade(account, password,
                new UGCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult data) {
                hideLoading();
                if (mBindCallback != null) {
                    mBindCallback.onBindSuccess(data);
                }
            }

            @Override
            public void onError(int code, String msg) {
                hideLoading();
                showToast(msg);
                if (mBindCallback != null) {
                    mBindCallback.onBindError(code, msg);
                }
            }
        });
    }
}
