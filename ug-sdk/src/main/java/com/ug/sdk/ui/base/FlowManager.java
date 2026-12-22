package com.ug.sdk.ui.base;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.ug.common.UGLog;

/**
 * 业务流程管理器
 * 控制Fragment的切换、跳转、参数传递和结果回调
 * 核心：管理一个业务流程内多个Fragment的入栈/出栈/替换
 */
public class FlowManager {

    private static final String TAG = "FlowManager";

    private final FragmentManager mFragmentManager;
    private final int mContainerId;
    private Fragment mCurrentFragment;

    public FlowManager(FragmentManager fragmentManager, int containerId) {
        this.mFragmentManager = fragmentManager;
        this.mContainerId = containerId;
    }

    /**
     * 显示Fragment（添加到回退栈）
     *
     * @param fragment 目标Fragment
     * @param args     传递参数
     */
    public void goToFragment(Fragment fragment, Bundle args) {
        if (fragment == null) {
            UGLog.e(TAG + " goToFragment: fragment is null");
            return;
        }

        if (args != null) {
            fragment.setArguments(args);
        }

        String tag = fragment.getClass().getSimpleName();
        FragmentTransaction transaction = mFragmentManager.beginTransaction();
        transaction.setCustomAnimations(
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right,
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right
        );

        transaction.add(mContainerId, fragment, tag);
        if (mCurrentFragment != null) {
            transaction.hide(mCurrentFragment);
        }
        transaction.addToBackStack(tag);
        transaction.commitAllowingStateLoss();

        mCurrentFragment = fragment;
        UGLog.d(TAG + " goToFragment: " + tag);
    }

    /**
     * 显示Fragment（不添加到回退栈）
     *
     * @param fragment 目标Fragment
     * @param addToBackStack 是否加入回退栈
     */
    public void showFragment(Fragment fragment, boolean addToBackStack) {
        if (fragment == null) {
            UGLog.e(TAG + " showFragment: fragment is null");
            return;
        }

        String tag = fragment.getClass().getSimpleName();
        FragmentTransaction transaction = mFragmentManager.beginTransaction();

        if (mCurrentFragment != null) {
            transaction.hide(mCurrentFragment);
        }

        Fragment existingFragment = mFragmentManager.findFragmentByTag(tag);
        if (existingFragment != null) {
            transaction.show(existingFragment);
            mCurrentFragment = existingFragment;
        } else {
            transaction.add(mContainerId, fragment, tag);
            mCurrentFragment = fragment;
        }

        if (addToBackStack) {
            transaction.addToBackStack(tag);
        }

        transaction.commitAllowingStateLoss();
        UGLog.d(TAG + " showFragment: " + tag);
    }

    /**
     * 替换当前Fragment（清除回退栈）
     *
     * @param fragment 目标Fragment
     */
    public void replaceFragment(Fragment fragment) {
        if (fragment == null) return;

        // 清除回退栈
        int backStackCount = mFragmentManager.getBackStackEntryCount();
        for (int i = 0; i < backStackCount; i++) {
            mFragmentManager.popBackStackImmediate();
        }

        String tag = fragment.getClass().getSimpleName();
        FragmentTransaction transaction = mFragmentManager.beginTransaction();
        transaction.replace(mContainerId, fragment, tag);
        transaction.commitAllowingStateLoss();

        mCurrentFragment = fragment;
        UGLog.d(TAG + " replaceFragment: " + tag);
    }

    /**
     * 返回上一个Fragment
     */
    public void goBack() {
        if (mFragmentManager.getBackStackEntryCount() > 0) {
            mFragmentManager.popBackStack();
            UGLog.d(TAG + " goBack");
        }
    }

    /**
     * 获取当前显示的Fragment
     */
    public Fragment getCurrentFragment() {
        return mCurrentFragment;
    }

    /**
     * 获取FragmentManager
     */
    public FragmentManager getFragmentManager() {
        return mFragmentManager;
    }
}
