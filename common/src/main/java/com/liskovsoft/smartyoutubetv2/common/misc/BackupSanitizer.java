package com.liskovsoft.smartyoutubetv2.common.misc;

import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

/**
 * Keeps the credentials of the accounts out of the backups, both when they're made and when they're restored.<br/>
 * A backup lives in the shared storage or is sent by other apps, so it should never sign someone in.
 */
final class BackupSanitizer {
    private static final String GLOBAL_PREFS_XML = "GlobalPreferences.xml";
    /**
     * NOTE: should be in sync with GlobalPreferences (sharedutils)
     */
    private static final Set<String> CREDENTIALS = new HashSet<>(Arrays.asList(
            "media_service_account_data", "oauth2_account_data", "media_service_tokens"));

    private BackupSanitizer() {
    }

    /**
     * A filter for the files that can be copied as is, in both directions
     */
    static boolean isSafeToCopy(File file) {
        String name = file.getName();

        for (String credential : CREDENTIALS) {
            if (name.startsWith(credential)) { // including the temp files of the atomic write
                return false;
            }
        }

        // Older versions kept the credentials here. See copyPrefs
        return !isGlobalPrefs(file);
    }

    /**
     * Copy the preferences that may have credentials without them
     */
    static void copyPrefs(File sourceDir, File targetDir) {
        File[] files = sourceDir.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {
            if (isGlobalPrefs(file)) {
                copyWithoutCredentials(file, new File(targetDir, file.getName()));
            }
        }
    }

    private static boolean isGlobalPrefs(File file) {
        return file.getName().contains(GLOBAL_PREFS_XML); // including *.xml.bak
    }

    private static void copyWithoutCredentials(File source, File target) {
        if (!source.getName().endsWith(".xml")) {
            return;
        }

        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            // Don't read other files or urls on behalf of the backup
            builder.setEntityResolver((publicId, systemId) -> {
                throw new org.xml.sax.SAXException("External entities aren't allowed");
            });
            org.w3c.dom.Document document = builder.parse(source);
            Element root = document.getDocumentElement();
            Collection<Node> removed = new HashSet<>();

            for (Node node = root.getFirstChild(); node != null; node = node.getNextSibling()) {
                if (node instanceof Element && CREDENTIALS.contains(((Element) node).getAttribute("name"))) {
                    removed.add(node);
                }
            }

            for (Node node : removed) {
                root.removeChild(node);
            }

            TransformerFactory.newInstance().newTransformer().transform(new DOMSource(document), new StreamResult(target.toURI().getPath()));
        } catch (Exception e) { // can't be sure what's inside, skip it
            e.printStackTrace();
            target.delete();
        }
    }
}
