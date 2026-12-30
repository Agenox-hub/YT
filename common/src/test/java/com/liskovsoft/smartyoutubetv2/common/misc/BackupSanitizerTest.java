package com.liskovsoft.smartyoutubetv2.common.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class BackupSanitizerTest {
    private static final String PREFS_NAME = "com.liskovsoft.sharedutils.prefs.GlobalPreferences.xml";
    @Rule
    public TemporaryFolder mTemp = new TemporaryFolder();
    private File mSource;
    private File mTarget;

    @Before
    public void setUp() throws Exception {
        mSource = mTemp.newFolder("source");
        mTarget = mTemp.newFolder("target");
    }

    @Test
    public void credentialFilesAreNotCopied() {
        assertFalse(BackupSanitizer.isSafeToCopy(new File(mSource, "media_service_account_data")));
        assertFalse(BackupSanitizer.isSafeToCopy(new File(mSource, "oauth2_account_data.tmp")));
        assertFalse(BackupSanitizer.isSafeToCopy(new File(mSource, "media_service_tokens")));
        assertFalse(BackupSanitizer.isSafeToCopy(new File(mSource, PREFS_NAME)));
        assertTrue(BackupSanitizer.isSafeToCopy(new File(mSource, "media_service_data")));
        assertTrue(BackupSanitizer.isSafeToCopy(new File(mSource, "yt_service_prefs")));
    }

    @Test
    public void credentialsAreRemovedFromLegacyPrefs() throws Exception {
        write(PREFS_NAME, "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n"
                + "<string name=\"media_service_account_data\">SECRET1</string>\n"
                + "<string name=\"oauth2_account_data\">SECRET2</string>\n"
                + "<string name=\"preferred_language\">es &amp; en</string>\n<boolean name=\"flag\" value=\"true\" />\n</map>");

        BackupSanitizer.copyPrefs(mSource, mTarget);

        String result = read(new File(mTarget, PREFS_NAME));
        assertFalse(result.contains("SECRET"));
        assertTrue(result.contains("es &amp; en"));
        assertTrue(result.contains("name=\"flag\""));
    }

    @Test
    public void brokenAndRecoveryPrefsAreSkipped() throws Exception {
        write(PREFS_NAME, "<map><string name=\"oauth2_account_data\">SECRET");
        write(PREFS_NAME + ".bak", "<map><string name=\"oauth2_account_data\">SECRET</string></map>");

        BackupSanitizer.copyPrefs(mSource, mTarget);

        assertEquals(0, mTarget.list().length);
    }

    private void write(String name, String data) throws Exception {
        Files.write(new File(mSource, name).toPath(), data.getBytes(StandardCharsets.UTF_8));
    }

    private String read(File file) throws Exception {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }
}
