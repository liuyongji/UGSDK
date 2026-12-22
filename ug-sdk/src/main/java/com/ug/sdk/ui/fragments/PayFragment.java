package com.ug.sdk.ui.fragments;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.ug.common.UGLog;
import com.ug.common.data.OrderInfo;
import com.ug.common.data.PayResult;
import com.ug.common.data.UGCallback;
import com.ug.sdk.service.PayService;
import com.ug.sdk.ui.base.BaseFragment;

/**
 * 支付确认界面Fragment
 */
public class PayFragment extends BaseFragment {

    private TextView mTvProductName;
    private TextView mTvProductDesc;
    private TextView mTvPrice;
    private Button mBtnConfirmPay;
    private Button mBtnCancel;

    private OrderInfo mOrderInfo;
    private PayCallback mPayCallback;

    public interface PayCallback {
        void onPaySuccess(PayResult result);
        void onPayError(int code, String msg);
        void onPayCancel();
    }

    public void setPayCallback(PayCallback callback) {
        this.mPayCallback = callback;
    }

    public void setOrderInfo(OrderInfo orderInfo) {
        this.mOrderInfo = orderInfo;
        updateUI();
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
        updateUI();
    }

    private void updateUI() {
        if (mOrderInfo != null && mTvProductName != null) {
            mTvProductName.setText(mOrderInfo.getProductName());
            mTvProductDesc.setText(mOrderInfo.getProductDesc());
            mTvPrice.setText(mOrderInfo.getPrice() + " " + mOrderInfo.getCurrency());
        }
    }

    /**
     * 确认支付（拉起Google Play或第三方支付）
     */
    public void performPay() {
        if (mOrderInfo == null) {
            showToast("Order info is null");
            return;
        }

        // 这里实际会调用 Google Play Billing 或其他支付SDK
        // 简化实现：直接通知服务端支付结果
        showLoading();
        PayService.getInstance().notifyPayResult(mOrderInfo.getOrderId(), "",
                new UGCallback<PayResult>() {
            @Override
            public void onSuccess(PayResult data) {
                hideLoading();
                if (mPayCallback != null) {
                    mPayCallback.onPaySuccess(data);
                }
            }

            @Override
            public void onError(int code, String msg) {
                hideLoading();
                showToast(msg);
                if (mPayCallback != null) {
                    mPayCallback.onPayError(code, msg);
                }
            }
        });
    }

    public void cancelPay() {
        if (mPayCallback != null) {
            mPayCallback.onPayCancel();
        }
    }
}
