package com.liskovsoft.smartyoutubetv2.common.app.presenters;

import com.liskovsoft.smartyoutubetv2.common.R;
import android.annotation.SuppressLint;
import android.content.Context;

import com.liskovsoft.googleapi.oauth2.impl.GoogleSignInService;
import com.liskovsoft.sharedutils.rx.RxHelper;

import io.reactivex.disposables.Disposable;

public class GoogleSignInPresenter extends SignInPresenter {
    @SuppressLint("StaticFieldLeak")
    private static GoogleSignInPresenter sInstance;
    private final GoogleSignInService mSignInService;
    private Disposable mSignInAction;
    private boolean mIsCodeShown;
    private Runnable mCallback;

    private GoogleSignInPresenter(Context context) {
        super(context);
        mSignInService = GoogleSignInService.instance();
    }

    public static GoogleSignInPresenter instance(Context context) {
        if (sInstance == null) {
            sInstance = new GoogleSignInPresenter(context);
        }

        sInstance.setContext(context);

        return sInstance;
    }

    public void unhold() {
        RxHelper.disposeActions(mSignInAction);
        sInstance = null;
    }

    @Override
    public void onViewDestroyed() {
        super.onViewDestroyed();
        unhold();
    }

    @Override
    public void onViewInitialized() {
        super.onViewInitialized();
        updateUserCode();
    }

    @Override
    public void onRetryClicked() {
        updateUserCode();
    }

    @Override
    public void onCancel() {
        RxHelper.disposeActions(mSignInAction);
        mCallback = null;
    }

    private void updateUserCode() {
        RxHelper.disposeActions(mSignInAction);
        mIsCodeShown = false;

        if (getView() != null) {
            getView().showLoading(getContext().getString(R.string.signin_link_google_title));
        }

        mSignInAction = mSignInService.signInObserve()
                .subscribe(
                        code -> {
                            mIsCodeShown = true;
                            showCode(code.getSignInCode(), code.getSignInUrl(), code.getSignInUrl());
                        },
                        error -> showError(error, mIsCodeShown),
                        () -> {
                            // Success
                            if (getView() != null) {
                                getView().close();
                            }

                            if (mCallback != null) {
                                mCallback.run();
                            }
                        }
                 );
    }

    @Override
    public void start() {
        super.start();
        RxHelper.disposeActions(mSignInAction);
    }

    public void start(Runnable onSuccess) {
        super.start();
        mCallback = onSuccess;
        RxHelper.disposeActions(mSignInAction);
    }
}
