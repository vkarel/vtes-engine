package net.vekn.vtes.registry;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Pure-JDK password hashing ({@code PBKDF2WithHmacSHA256}) and cryptographic token utilities used
 * by {@code vtes-registry} for local account authentication and opaque session storage. Designed
 * with zero native JNI dependencies for GraalVM native-image compatibility.
 */
final class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String SCHEME = "pbkdf2_sha256";
    private static final int DEFAULT_ITERATIONS = 210_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final int SESSION_TOKEN_BYTES = 32;

    private final SecureRandom secureRandom = new SecureRandom();
    private final int iterations;

    /**
     * Creates a password hasher using the OWASP-recommended PBKDF2-HMAC-SHA256 iteration count.
     */
    PasswordHasher() {
        this(DEFAULT_ITERATIONS);
    }

    /**
     * Creates a password hasher with a custom PBKDF2 iteration count (intended for fast unit tests).
     *
     * @param iterations positive iteration count
     */
    PasswordHasher(int iterations) {
        if (iterations < 1) {
            throw new IllegalArgumentException("iterations must be >= 1");
        }
        this.iterations = iterations;
    }

    /**
     * Hashes {@code rawPassword} with a freshly generated 128-bit random salt.
     *
     * @param rawPassword plaintext password, must not be null
     * @return encoded hash string ({@code pbkdf2_sha256$<iterations>$<saltB64>$<hashB64>})
     */
    String hash(String rawPassword) {
        Objects.requireNonNull(rawPassword, "rawPassword is null");
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] derived = derive(rawPassword.toCharArray(), salt, iterations);
        return SCHEME + "$" + iterations + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(derived);
    }

    /**
     * Verifies {@code rawPassword} against a previously encoded {@link #hash(String)} string using
     * constant-time comparison.
     *
     * @param rawPassword plaintext password candidate
     * @param encodedHash stored encoded hash string, may be null
     * @return {@code true} if the password matches
     */
    boolean verify(String rawPassword, String encodedHash) {
        if (rawPassword == null || encodedHash == null || encodedHash.isBlank()) {
            return false;
        }
        String[] parts = encodedHash.split("\\$");
        if (parts.length != 4 || !SCHEME.equals(parts[0])) {
            return false;
        }
        int parsedIterations;
        byte[] salt;
        byte[] expected;
        try {
            parsedIterations = Integer.parseInt(parts[1]);
            if (parsedIterations < 1) {
                return false;
            }
            salt = Base64.getDecoder().decode(parts[2]);
            expected = Base64.getDecoder().decode(parts[3]);
        } catch (IllegalArgumentException e) {
            return false;
        }
        byte[] actual = derive(rawPassword.toCharArray(), salt, parsedIterations);
        return MessageDigest.isEqual(expected, actual);
    }

    /**
     * Generates a cryptographically random 256-bit URL-safe opaque session token.
     *
     * @return base64url-encoded random token without padding
     */
    String generateSessionToken() {
        byte[] bytes = new byte[SESSION_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Computes the lowercase hex SHA-256 digest of {@code value} for storing session token hashes.
     *
     * @param value input string, must not be null
     * @return 64-character lowercase hex SHA-256 hash
     */
    static String sha256Hex(String value) {
        Objects.requireNonNull(value, "value is null");
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 password derivation failed", e);
        } finally {
            spec.clearPassword();
        }
    }
}
