package com.ug.sdk.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import com.ug.sdk.ui.base.BaseActivity;

/**
 * 重置密码流程Activity
 */
public class ResetPasswordActivity extends BaseActivity {

    private static final int CONTAINER_ID = 0x1005;

    public static void start(Context context) {
        Intent intent = new Intent(context, ResetPasswordActivity.class);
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
        // 重置密码流程可以使用专门的Fragment
        // 这里简化处理，实际项目应实现ResetPasswordFragment
        return new Fragment();
    }

    @Override
    protected int getFragmentContainerId() {
        return CONTAINER_ID;
    }
}
