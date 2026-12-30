package com.liskovsoft.smartyoutubetv2.common.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SignInUrlHelperTest {
    @Test
    public void googleAddressesAreTrusted() {
        assertTrue(SignInUrlHelper.isTrusted("https://yt.be/activate"));
        assertTrue(SignInUrlHelper.isTrusted("https://youtube.com/qr/activate/ABC-DEF-GHI"));
        assertTrue(SignInUrlHelper.isTrusted("https://www.google.com/device"));
    }

    @Test
    public void otherAddressesAreNotTrusted() {
        assertFalse(SignInUrlHelper.isTrusted(null));
        assertFalse(SignInUrlHelper.isTrusted(""));
        assertFalse(SignInUrlHelper.isTrusted("http://www.google.com/device"));
        assertFalse(SignInUrlHelper.isTrusted("https://google.com.example.org/device"));
        assertFalse(SignInUrlHelper.isTrusted("https://www.google.com@example.org/device"));
        assertFalse(SignInUrlHelper.isTrusted("https://user@www.google.com/device"));
        assertFalse(SignInUrlHelper.isTrusted("https://www.google.com:8443/device"));
        assertFalse(SignInUrlHelper.isTrusted("https://example.org/www.google.com/device"));
    }

    @Test
    public void addressIsEasyToType() {
        assertEquals("yt.be/activate", SignInUrlHelper.toReadable("https://yt.be/activate"));
        assertEquals("google.com/device", SignInUrlHelper.toReadable("https://www.google.com/device"));
    }
}
