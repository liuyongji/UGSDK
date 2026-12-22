package com.ug.sdk.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import com.ug.sdk.ui.base.BaseActivity;
import com.ug.sdk.ui.fragments.WebViewFragment;

/**
 * 通用WebView容器Activity
 */
public class WebViewActivity extends BaseActivity {

    private static final int CONTAINER_ID = 0x1006;

    private static final String EXTRA_URL = "url";
    private static final String EXTRA_TITLE = "title";

    /**
     * 启动WebView页面
     */
    public static void start(Context context, String url, String title) {
        Intent intent = new Intent(context, WebViewActivity.class);
        intent.putExtra(EXTRA_URL, url);
        intent.putExtra(EXTRA_TITLE, title);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout container = new FrameLayout(this);
        container.setId(CONTAINER_ID);
        setContentView(container);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (title != null && !title.isEmpty()) {
            setTitle(title);
        }
    }

    @Override
    protected Fragment getFirstFragment() {
        WebViewFragment fragment = new WebViewFragment();
        Bundle args = new Bundle();
        args.putString("url", getIntent().getStringExtra(EXTRA_URL));
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected int getFragmentContainerId() {
        return CONTAINER_ID;
    }
}
