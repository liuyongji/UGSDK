package com.ug.sdk.ui.base;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.ug.common.UGLog;

/**
 * Activity基类
 * 提供Fragment切换管理、返回栈管理
 */
public abstract class BaseActivity extends AppCompatActivity {

    private static final String TAG = "BaseActivity";

    protected FlowManager mFlowManager;

    /**
     * 获取第一个要显示的Fragment
     */
    protected abstract Fragment getFirstFragment();

    /**
     * 获取Fragment容器View的ID
     */
    protected abstract int getFragmentContainerId();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFlowManager = new FlowManager(getSupportFragmentManager(), getFragmentContainerId());
        UILifecycleManager.getInstance().onActivityCreated(this);
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (savedInstanceState == null) {
            Fragment firstFragment = getFirstFragment();
            if (firstFragment != null) {
                mFlowManager.showFragment(firstFragment, false);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        UILifecycleManager.getInstance().onActivityResumed(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        UILifecycleManager.getInstance().onActivityPaused(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        UILifecycleManager.getInstance().onActivityDestroyed(this);
    }

    @Override
    public void onBackPressed() {
        // 先让当前Fragment处理
        Fragment currentFragment = mFlowManager.getCurrentFragment();
        if (currentFragment instanceof BaseFragment) {
            if (((BaseFragment) currentFragment).onBackPressed()) {
                return;
            }
        }

        // Fragment返回栈
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
            return;
        }

        super.onBackPressed();
    }

    /**
     * 获取FlowManager
     */
    public FlowManager getFlowManager() {
        return mFlowManager;
    }

    /**
     * 显示Toast
     */
    public void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /**
     * 设置Activity结果并关闭
     */
    public void finishWithResult(int resultCode, Bundle data) {
        if (data != null) {
            setResult(resultCode, getIntent().putExtras(data));
        } else {
            setResult(resultCode);
        }
        finish();
    }
}
