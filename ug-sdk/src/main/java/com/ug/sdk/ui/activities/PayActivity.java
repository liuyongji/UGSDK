package com.ug.sdk.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import com.ug.common.data.PayResult;
import com.ug.sdk.ui.base.BaseActivity;
import com.ug.sdk.ui.fragments.PayFragment;

/**
 * 支付流程Activity
 */
public class PayActivity extends BaseActivity {

    private static final int CONTAINER_ID = 0x1004;

    private static final String EXTRA_PRODUCT_ID = "product_id";
    private static final String EXTRA_PRODUCT_NAME = "product_name";
    private static final String EXTRA_PRICE = "price";
    private static final String EXTRA_CURRENCY = "currency";
    private static final String EXTRA_CP_ORDER_ID = "cp_order_id";
    private static final String EXTRA_CP_EXT_DATA = "cp_ext_data";
    private static final String EXTRA_SERVER_ID = "server_id";
    private static final String EXTRA_ROLE_ID = "role_id";
    private static final String EXTRA_ROLE_NAME = "role_name";
    private static final String EXTRA_ROLE_LEVEL = "role_level";

    /**
     * 启动支付流程
     */
    public static void start(Context context, String productId, String productName,
                             double price, String currency, String cpOrderId,
                             String cpExtData, String serverId, String roleId,
                             String roleName, int roleLevel) {
        Intent intent = new Intent(context, PayActivity.class);
        intent.putExtra(EXTRA_PRODUCT_ID, productId);
        intent.putExtra(EXTRA_PRODUCT_NAME, productName);
        intent.putExtra(EXTRA_PRICE, price);
        intent.putExtra(EXTRA_CURRENCY, currency);
        intent.putExtra(EXTRA_CP_ORDER_ID, cpOrderId);
        intent.putExtra(EXTRA_CP_EXT_DATA, cpExtData);
        intent.putExtra(EXTRA_SERVER_ID, serverId);
        intent.putExtra(EXTRA_ROLE_ID, roleId);
        intent.putExtra(EXTRA_ROLE_NAME, roleName);
        intent.putExtra(EXTRA_ROLE_LEVEL, roleLevel);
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
        PayFragment fragment = new PayFragment();
        fragment.setPayCallback(new PayFragment.PayCallback() {
            @Override
            public void onPaySuccess(PayResult result) {
                finishWithResult(RESULT_OK, null);
            }

            @Override
            public void onPayError(int code, String msg) {
                // 错误已在Fragment中处理
            }

            @Override
            public void onPayCancel() {
                finishWithResult(RESULT_CANCELED, null);
            }
        });
        return fragment;
    }

    @Override
    protected int getFragmentContainerId() {
        return CONTAINER_ID;
    }
}
