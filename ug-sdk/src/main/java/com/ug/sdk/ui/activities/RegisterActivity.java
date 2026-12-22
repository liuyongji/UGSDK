package com.ug.sdk.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import com.ug.common.data.LoginResult;
import com.ug.sdk.ui.base.BaseActivity;
import com.ug.sdk.ui.fragments.RegisterFragment;

/**
 * 注册流程Activity
 */
public class RegisterActivity extends BaseActivity {

    private static final int CONTAINER_ID = 0x1002;

    public static void start(Context context) {
        Intent intent = new Intent(context, RegisterActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout container = new FrameLayout(this);
        container.setId(CONTAINER_ID);
        setContentView(container);
    }

    @Override
    protected Fragment getFirstFragment() {
        RegisterFragment fragment = new RegisterFragment();
        fragment.setRegisterCallback(new RegisterFragment.RegisterCallback() {
            @Override
            public void onRegisterSuccess(LoginResult result) {
                finishWithResult(RESULT_OK, null);
            }

            @Override
            public void onRegisterError(int code, String msg) {
                // 错误已在Fragment中处理
            }
        });
        return fragment;
    }

    @Override
    protected int getFragmentContainerId() {
        return CONTAINER_ID;
    }
}
