package com.zeal.edumanager.model;

import java.io.Serializable;

/**
 * User
 * -----------------------------------------------------------------------
 * Java Bean representing a single row in the {@code users} table.
 * <p>
 * Carries only the fields required for authentication and authorization:
 * identity, credential, role, and account status. This object is stored
 * in the {@link jakarta.servlet.http.HttpSession} on successful login,
 * which is why it implements {@link Serializable}.
 * -----------------------------------------------------------------------
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private int userId;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String role;    // ADMIN | STAFF
    private String status;  // ACTIVE | INACTIVE

    /**
     * Default no-argument constructor, required for bean-style
     * instantiation (e.g. by the DAO before populating fields).
     */
    public User() {
    }

    /**
     * Constructs a fully populated User.
     *
     * @param userId       the unique user ID
     * @param username     the login username
     * @param passwordHash the BCrypt-hashed password
     * @param role         the user's role (ADMIN or STAFF)
     * @param status       the account status (ACTIVE or INACTIVE)
     */
    public User(int userId, String username, String passwordHash, String fullName, String email, String role, String status) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    /**
     * @return the unique user ID
     */
    public int getUserId() {
        return userId;
    }

    /**
     * @param userId the unique user ID to set
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * @return the login username
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param username the login username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @return the BCrypt-hashed password
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * @param passwordHash the BCrypt-hashed password to set
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /**
     * @return the user's role (ADMIN or STAFF)
     */
    public String getRole() {
        return role;
    }

    /**
     * @param role the user's role to set
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * @return the account status (ACTIVE or INACTIVE)
     */
    public String getStatus() {
        return status;
    }

    /**
     * @param status the account status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
