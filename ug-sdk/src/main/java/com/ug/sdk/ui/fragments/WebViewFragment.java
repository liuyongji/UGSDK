package com.ug.sdk.ui.fragments;

import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

import com.ug.common.UGLog;
import com.ug.sdk.ui.base.BaseFragment;

/**
 * 通用WebView Fragment
 * 用于显示用户协议、隐私政策等H5页面
 */
public class WebViewFragment extends BaseFragment {

    private WebView mWebView;
    private ProgressBar mProgressBar;
    private String mUrl;

    @Override
    protected int getLayoutId() {
        return 0;
    }

    @Override
    protected void initViews(View view) {
        // 实际项目中使用XML布局
    }

    @Override
    protected void initData() {
        UGLog.d(mTag + " initData");
        mUrl = getStringArg("url");
        loadUrl();
    }

    public void setUrl(String url) {
        this.mUrl = url;
        loadUrl();
    }

    private void loadUrl() {
        if (mWebView != null && mUrl != null && !mUrl.isEmpty()) {
            WebSettings settings = mWebView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);

            mWebView.setWebViewClient(new WebViewClient());
            mWebView.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    if (mProgressBar != null) {
                        mProgressBar.setProgress(newProgress);
                        mProgressBar.setVisibility(newProgress == 100 ? View.GONE : View.VISIBLE);
                    }
                }
            });

            mWebView.loadUrl(mUrl);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (mWebView != null && mWebView.canGoBack()) {
            mWebView.goBack();
            return true;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        if (mWebView != null) {
            mWebView.destroy();
        }
        super.onDestroyView();
    }
}
