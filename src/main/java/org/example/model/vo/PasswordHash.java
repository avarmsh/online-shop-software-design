package org.example.model.vo;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.example.model.exception.ValidationException;

/** An encrypted password (PBKDF2 with a random salt); the plain text is never stored. */
public final class PasswordHash {

    private static final int MIN_LENGTH = 8;
    private static final int ITERATIONS = 65_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final byte[] salt;
    private final byte[] hash;

    private PasswordHash(byte[] salt, byte[] hash) {
        this.salt = salt;
        this.hash = hash;
    }

    public static PasswordHash fromPlainText(String plainText) {
        if (plainText == null || plainText.length() < MIN_LENGTH) {
            throw new ValidationException("Password must have at least " + MIN_LENGTH + " characters");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return new PasswordHash(salt, derive(plainText, salt));
    }

    public boolean matches(String plainText) {
        if (plainText == null) {
            return false;
        }
        return MessageDigest.isEqual(hash, derive(plainText, salt));
    }

    private static byte[] derive(String plainText, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(plainText.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }

    @Override
    public String toString() {
        return "[PROTECTED]";
    }
}
