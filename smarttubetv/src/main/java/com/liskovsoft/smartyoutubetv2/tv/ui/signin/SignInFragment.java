package com.liskovsoft.smartyoutubetv2.tv.ui.signin;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SignInPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.views.SignInView;
import com.liskovsoft.smartyoutubetv2.common.utils.SignInUrlHelper;
import com.liskovsoft.smartyoutubetv2.common.utils.Utils;
import com.liskovsoft.smartyoutubetv2.tv.R;

public class SignInFragment extends Fragment implements SignInView {
    private static final float QR_CODE_HEIGHT_PERCENT = 0.4f;
    private SignInPresenter mSignInPresenter;
    private String mQrCodeUrl;
    private TextView mTitle;
    private View mCodeContainer;
    private ImageView mQrCode;
    private TextView mUrl;
    private TextView mCode;
    private View mProgress;
    private TextView mMessage;
    private View mWaiting;
    private View mRetryButton;
    private View mBrowserButton;
    private View mCancelButton;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mSignInPresenter = SignInPresenter.instance(getContext());
        mSignInPresenter.setView(this);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_signin, container, false);

        mTitle = root.findViewById(R.id.signin_title);
        mCodeContainer = root.findViewById(R.id.signin_code_container);
        mQrCode = root.findViewById(R.id.signin_qr_code);
        mUrl = root.findViewById(R.id.signin_url);
        mCode = root.findViewById(R.id.signin_code);
        mProgress = root.findViewById(R.id.signin_progress);
        mMessage = root.findViewById(R.id.signin_message);
        mWaiting = root.findViewById(R.id.signin_waiting);
        mRetryButton = root.findViewById(R.id.signin_retry);
        mBrowserButton = root.findViewById(R.id.signin_browser);
        mCancelButton = root.findViewById(R.id.signin_cancel);

        ((TextView) root.findViewById(R.id.signin_notice)).setText(
                getString(R.string.signin_link_notice, getString(R.string.app_name)));
        setStep(root.findViewById(R.id.signin_step1), 1, R.string.signin_link_step1);
        setStep(root.findViewById(R.id.signin_step2), 2, R.string.signin_link_step2);
        setStep(root.findViewById(R.id.signin_step3), 3, R.string.signin_link_step3);

        // The interface scale is adjustable, so the size depends on the screen
        int qrCodeSize = (int) (getResources().getDisplayMetrics().heightPixels * QR_CODE_HEIGHT_PERCENT);
        mQrCode.getLayoutParams().width = qrCodeSize;
        mQrCode.getLayoutParams().height = qrCodeSize;

        mRetryButton.setOnClickListener(v -> mSignInPresenter.onRetryClicked());
        mBrowserButton.setOnClickListener(v -> {
            if (mQrCodeUrl != null) {
                Utils.openLinkExt(getContext(), mQrCodeUrl);
            }
        });
        mCancelButton.setOnClickListener(v -> close());

        return root;
    }

    private void setStep(View step, int number, int textResId) {
        ((TextView) step.findViewById(R.id.signin_step_number)).setText(String.valueOf(number));
        ((TextView) step.findViewById(R.id.signin_step_text)).setText(textResId);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mSignInPresenter.onViewInitialized();
    }

    @Override
    public void onPause() {
        super.onPause();

        // Cancel or back button. Continue to wait if the user has opened the browser.
        if (getActivity() != null && getActivity().isFinishing()) {
            mSignInPresenter.onCancel();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mSignInPresenter.onViewDestroyed();
    }

    @Override
    public void showLoading(String title) {
        if (getView() == null) {
            return;
        }

        mTitle.setText(title);
        clearCode();
        mProgress.setVisibility(View.VISIBLE);
        mMessage.setText(R.string.signin_link_loading);
        mMessage.setVisibility(View.VISIBLE);
        mCancelButton.requestFocus();
    }

    @Override
    public void showCode(String userCode, String signInUrl, String qrCodeUrl) {
        if (getView() == null) {
            return;
        }

        mQrCodeUrl = qrCodeUrl;
        Bitmap qrCode = Utils.toQrCodeBitmap(qrCodeUrl);
        mQrCode.setImageBitmap(qrCode);
        mUrl.setText(SignInUrlHelper.toReadable(signInUrl));
        mCode.setText(userCode);
        mCode.setContentDescription(TextUtils.join(" ", userCode.replace(" ", "").split("(?!^)"))); // spell the code
        mProgress.setVisibility(View.GONE);
        mMessage.setVisibility(View.GONE);
        mCodeContainer.setVisibility(View.VISIBLE);
        mWaiting.setVisibility(View.VISIBLE);
        mBrowserButton.setVisibility(View.VISIBLE);
    }

    @Override
    public void showExpired() {
        showError(R.string.signin_link_expired);
    }

    @Override
    public void showConnectionError() {
        showError(R.string.signin_link_connection_error);
    }

    private void showError(int messageResId) {
        if (getView() == null) {
            return;
        }

        mRetryButton.requestFocus();
        clearCode();
        mProgress.setVisibility(View.GONE);
        mMessage.setText(messageResId);
        mMessage.setVisibility(View.VISIBLE);
    }

    private void clearCode() {
        mQrCodeUrl = null;
        mCodeContainer.setVisibility(View.GONE);
        mWaiting.setVisibility(View.INVISIBLE);
        mBrowserButton.setVisibility(View.GONE);
        mQrCode.setImageDrawable(null);
        mCode.setText(null);
        mCode.setContentDescription(null);
    }

    @Override
    public void close() {
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
