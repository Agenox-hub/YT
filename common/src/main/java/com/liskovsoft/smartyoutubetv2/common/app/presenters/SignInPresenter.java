package com.liskovsoft.smartyoutubetv2.common.app.presenters;

import android.text.TextUtils;
import com.liskovsoft.sharedutils.mylogger.Log;
import com.liskovsoft.smartyoutubetv2.common.utils.SignInUrlHelper;
import java.io.IOException;
import android.annotation.SuppressLint;
import android.content.Context;

import com.liskovsoft.smartyoutubetv2.common.app.presenters.base.BasePresenter;
import com.liskovsoft.smartyoutubetv2.common.app.views.SignInView;

public class SignInPresenter extends BasePresenter<SignInView> {
    private static final String TAG = SignInPresenter.class.getSimpleName();
    @SuppressLint("StaticFieldLeak")
    private static SignInPresenter sInstance;
    private SignInPresenter mPresenter;
    private boolean mIsWaiting;

    protected SignInPresenter(Context context) {
        super(context);
    }

    public static SignInPresenter instance(Context context) {
        if (sInstance == null) {
            sInstance = new SignInPresenter(context);
        }

        sInstance.setContext(context);

        return sInstance;
    }

    public void unhold() {
        sInstance = null;
    }

    @Override
    public void onViewDestroyed() {
        super.onViewDestroyed();
        unhold();
    }

    @Override
    public void onViewInitialized() {
        if (this.getClass() != SignInPresenter.class) {
            doWait(false);
            return;
        }

        if (YTSignInPresenter.instance(getContext()).isWaiting()) {
            mPresenter = YTSignInPresenter.instance(getContext());
        } else if (GoogleSignInPresenter.instance(getContext()).isWaiting()) {
            mPresenter = GoogleSignInPresenter.instance(getContext());
        }

        if (mPresenter == null) {
            mPresenter = YTSignInPresenter.instance(getContext());
            //throw new IllegalStateException("At least one nested sign in presenter should be initialized.");
        }

        mPresenter.setView(getView());
        mPresenter.onViewInitialized();
    }

    /**
     * The user wants to use another code
     */
    public void onRetryClicked() {
        if (mPresenter != null) {
            mPresenter.onRetryClicked();
        }
    }

    /**
     * The user has left the screen. Don't wait for the confirmation anymore.
     */
    public void onCancel() {
        if (mPresenter != null) {
            mPresenter.onCancel();
        }
    }

    protected final void showCode(String userCode, String signInUrl, String qrCodeUrl) {
        if (getView() == null) {
            return;
        }

        if (TextUtils.isEmpty(userCode) || !SignInUrlHelper.isTrusted(signInUrl) || !SignInUrlHelper.isTrusted(qrCodeUrl)) {
            Log.e(TAG, "Sign in error: empty code or unknown sign in page");
            onCancel();
            getView().showConnectionError();
            return;
        }

        getView().showCode(userCode, signInUrl, qrCodeUrl);
    }

    /**
     * NOTE: don't log or show the message of the error, it may contain the device code
     */
    protected final void showError(Throwable error, boolean isCodeShown) {
        boolean isExpired = isCodeShown && !(error.getCause() instanceof IOException);

        Log.e(TAG, "Sign in error: %s", isExpired ? "the code isn't confirmed in time" : "the service isn't available");

        if (getView() == null) {
            return;
        }

        if (isExpired) {
            getView().showExpired();
        } else {
            getView().showConnectionError();
        }
    }

    private void doWait(boolean doWait) {
        mIsWaiting = doWait;
    }

    protected final boolean isWaiting() {
        return mIsWaiting;
    }

    public void start() {
        getViewManager().startView(SignInView.class);
        doWait(true);
    }
}
