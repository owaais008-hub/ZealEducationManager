package com.zeal.edumanager.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * PasswordUtil
 * -----------------------------------------------------------------------
 * Provides secure password hashing and verification using jBCrypt.
 * <p>
 * BCrypt automatically generates a unique random salt for every
 * password and embeds it inside the resulting hash string, so no salt
 * needs to be stored or managed separately. This makes stored password
 * hashes resistant to rainbow-table attacks even if the database is
 * ever compromised.
 * <p>
 * This class is stateless and cannot be instantiated - all methods are
 * static.
 * -----------------------------------------------------------------------
 */
public final class PasswordUtil {

    /** Work factor controlling how computationally expensive hashing is. */
    private static final int SALT_ROUNDS = 12;

    private PasswordUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Hashes a plaintext password using BCrypt with a freshly generated
     * salt. The returned string safely encodes both the salt and the
     * hash together, and is what should be stored in the database.
     *
     * @param password the plaintext password to hash
     * @return the salted BCrypt hash
     * @throws IllegalArgumentException if password is null or empty
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password must not be null or empty.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(SALT_ROUNDS));
    }

    /**
     * Verifies a plaintext password against a previously hashed BCrypt
     * password retrieved from the database.
     *
     * @param password       the plaintext password entered at login
     * @param hashedPassword the stored BCrypt hash to check against
     * @return true if the password matches the hash, false otherwise
     */
    public static boolean verifyPassword(String password, String hashedPassword) {
        if (password == null || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }
        return BCrypt.checkpw(password, hashedPassword);
    }
}
