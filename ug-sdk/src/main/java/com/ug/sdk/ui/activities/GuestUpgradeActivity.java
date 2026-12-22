package com.ug.sdk.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import com.ug.common.data.LoginResult;
import com.ug.sdk.ui.base.BaseActivity;
import com.ug.sdk.ui.fragments.BindAccountFragment;

/**
 * 游客升级Activity
 * 游客用户在此完成账号绑定，升级为正式账号
 */
public class GuestUpgradeActivity extends BaseActivity {

    private static final int CONTAINER_ID = 0x1003;

    public static void start(Context context) {
        Intent intent = new Intent(context, GuestUpgradeActivity.class);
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
        BindAccountFragment fragment = new BindAccountFragment();
        fragment.setBindCallback(new BindAccountFragment.BindCallback() {
            @Override
            public void onBindSuccess(LoginResult result) {
                finishWithResult(RESULT_OK, null);
            }

            @Override
            public void onBindError(int code, String msg) {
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
