package com.liskovsoft.smartyoutubetv2.common.utils;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The user enters the account password on the sign in page, so only the Google addresses are allowed
 */
public final class SignInUrlHelper {
    private static final List<String> TRUSTED_HOSTS = Arrays.asList(
            "yt.be", "youtube.com", "www.youtube.com", "google.com", "www.google.com", "accounts.google.com");

    private SignInUrlHelper() {
    }

    public static boolean isTrusted(String url) {
        if (url == null) {
            return false;
        }

        try {
            URI uri = new URI(url);

            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && TRUSTED_HOSTS.contains(uri.getHost().toLowerCase(Locale.US))
                    && uri.getRawUserInfo() == null
                    && uri.getPort() == -1;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /**
     * @return the address without the scheme, easier to type
     */
    public static String toReadable(String url) {
        return url.replaceFirst("(?i)^https://(www\\.)?", "");
    }
}
