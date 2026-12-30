package com.liskovsoft.smartyoutubetv2.common.app.views;

public interface SignInView {
    /**
     * A new code is being requested
     */
    void showLoading(String title);

    /**
     * @param qrCodeUrl the address inside the QR code (could contain the user code)
     */
    void showCode(String userCode, String signInUrl, String qrCodeUrl);

    /**
     * The code can't be used anymore
     */
    void showExpired();

    /**
     * The code can't be obtained or confirmed
     */
    void showConnectionError();

    void close();
}
