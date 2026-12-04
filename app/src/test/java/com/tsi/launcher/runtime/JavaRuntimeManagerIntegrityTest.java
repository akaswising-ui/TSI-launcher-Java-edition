package com.tsi.launcher.runtime;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.util.Locale;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class JavaRuntimeManagerIntegrityTest {
    @Rule
    public final TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void acceptsCachedArtifactWhenSizeAndSha1Match() throws Exception {
        byte[] contents = "verified minecraft artifact".getBytes("UTF-8");
        File file = write("artifact.jar", contents);

        assertTrue(JavaRuntimeManager.isVerifiedGameFile(
                file, sha1(contents), contents.length));
    }

    @Test
    public void rejectsSameSizeArtifactWhenSha1DoesNotMatch() throws Exception {
        byte[] expected = "verified minecraft artifact".getBytes("UTF-8");
        byte[] tampered = "tampered minecraft artifact".getBytes("UTF-8");
        assertTrue(expected.length == tampered.length);
        File file = write("tampered.jar", tampered);

        assertFalse(JavaRuntimeManager.isVerifiedGameFile(
                file, sha1(expected), expected.length));
    }

    @Test
    public void rejectsWrongSizeEvenWhenHashIsNotAvailable() throws Exception {
        File file = write("wrong-size.jar", "short".getBytes("UTF-8"));

        assertFalse(JavaRuntimeManager.isVerifiedGameFile(file, "", 100L));
    }

    @Test
    public void allowsSizeOnlyFallbackWhenManifestOmitsSha1() throws Exception {
        byte[] contents = "legacy artifact".getBytes("UTF-8");
        File file = write("legacy.jar", contents);

        assertTrue(JavaRuntimeManager.isVerifiedGameFile(file, "", contents.length));
    }

    @Test
    public void rejectsEmptyCachedArtifact() throws Exception {
        File empty = write("empty.jar", new byte[0]);

        assertFalse(JavaRuntimeManager.isVerifiedGameFile(empty, "", 0L));
    }

    @Test
    public void rejectsMissingCachedArtifact() throws Exception {
        File missing = new File(temporary.getRoot(), "missing.jar");

        assertFalse(JavaRuntimeManager.isVerifiedGameFile(missing, "", -1L));
    }

    private File write(String name, byte[] contents) throws Exception {
        File file = new File(temporary.getRoot(), name);
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(contents);
            output.getFD().sync();
        }
        return file;
    }

    private static String sha1(byte[] contents) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-1").digest(contents);
        StringBuilder result = new StringBuilder(digest.length * 2);
        for (byte value : digest) {
            result.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        }
        return result.toString();
    }
}
