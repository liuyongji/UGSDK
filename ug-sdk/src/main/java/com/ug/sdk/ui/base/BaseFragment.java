package com.ug.sdk.ui.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ug.common.UGLog;

/**
 * Fragment基类
 * 提供统一的Fragment生命周期管理
 */
public abstract class BaseFragment extends Fragment {

    protected String mTag;

    public BaseFragment() {
        mTag = getClass().getSimpleName();
    }

    /**
     * 获取布局资源ID
     */
    protected abstract int getLayoutId();

    /**
     * 初始化视图
     */
    protected abstract void initViews(View view);

    /**
     * 初始化数据
     */
    protected abstract void initData();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        UGLog.d(mTag + " onCreateView");
        int layoutId = getLayoutId();
        if (layoutId != 0) {
            return inflater.inflate(layoutId, container, false);
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        initData();
    }

    @Override
    public void onResume() {
        super.onResume();
        UGLog.d(mTag + " onResume");
    }

    @Override
    public void onPause() {
        super.onPause();
        UGLog.d(mTag + " onPause");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        UGLog.d(mTag + " onDestroyView");
    }

    /**
     * 处理返回键事件
     *
     * @return true表示已处理，false表示未处理（由Activity处理）
     */
    public boolean onBackPressed() {
        return false;
    }

    /**
     * 从Bundle中安全获取String
     */
    protected String getStringArg(String key) {
        Bundle args = getArguments();
        if (args != null && args.containsKey(key)) {
            return args.getString(key, "");
        }
        return "";
    }

    /**
     * 从Bundle中安全获取int
     */
    protected int getIntArg(String key, int defaultValue) {
        Bundle args = getArguments();
        if (args != null && args.containsKey(key)) {
            return args.getInt(key, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 显示加载中（子类可重写）
     */
    protected void showLoading() {}

    /**
     * 隐藏加载中（子类可重写）
     */
    protected void hideLoading() {}

    /**
     * 显示Toast（子类可重写）
     */
    protected void showToast(String msg) {
        if (getActivity() instanceof BaseActivity) {
            ((BaseActivity) getActivity()).showToast(msg);
        }
    }
}
