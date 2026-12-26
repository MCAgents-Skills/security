package dev.example.keys;

import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Compares a downloaded jar with the SHA-256 that the platform publishes. */
public final class JarCheck {

    public static boolean matches(Path jar, String published) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(jar));
        return MessageDigest.isEqual(hash, HexFormat.of().parseHex(published));
    }
}
