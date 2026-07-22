package com.zeal.edumanager.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.model.User;
import com.zeal.edumanager.util.DBConnection;
import com.zeal.edumanager.util.PasswordUtil;

/**
 * UserDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code users} table. Handles all SQL for
 * User Management: authentication plus full CRUD for the admin UI.
 * All queries use {@link PreparedStatement} with bound parameters.
 * -----------------------------------------------------------------------
 */
public class UserDAO {

    /**
     * Returns all users ordered by username.
     */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, email, role, status FROM users ORDER BY username";
        List<User> users = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    /**
     * Finds a user by primary key.
     */
    public Optional<User> findById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, email, role, status FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /**
     * Looks up a user by username.
     */
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, email, role, status FROM users WHERE username = ?";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /**
     * Authenticates a login attempt: finds the user, checks ACTIVE status,
     * and verifies the BCrypt password hash.
     */
    public Optional<User> authenticate(String username, String password) throws SQLException {
        Optional<User> userOpt = findByUsername(username);
        if (userOpt.isEmpty()) return Optional.empty();
        User user = userOpt.get();
        if (!"ACTIVE".equals(user.getStatus())) return Optional.empty();
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) return Optional.empty();
        return Optional.of(user);
    }

    /**
     * Inserts a new user. The passwordHash field must already be BCrypt-hashed.
     */
    public int createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, role, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Creating user failed, no generated ID obtained.");
    }

    /**
     * Updates an existing user. If newPassword is non-blank, it is hashed
     * and stored; otherwise the existing password hash is preserved.
     */
    public void update(User user, String newPassword) throws SQLException {
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            String sql = "UPDATE users SET username=?, full_name=?, email=?, role=?, status=?, password_hash=? WHERE user_id=?";
            try (Connection con = DBConnection.getInstance().getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getFullName());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getRole());
                ps.setString(5, user.getStatus());
                ps.setString(6, PasswordUtil.hashPassword(newPassword));
                ps.setInt(7, user.getUserId());
                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE users SET username=?, full_name=?, email=?, role=?, status=? WHERE user_id=?";
            try (Connection con = DBConnection.getInstance().getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getFullName());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getRole());
                ps.setString(5, user.getStatus());
                ps.setInt(6, user.getUserId());
                ps.executeUpdate();
            }
        }
    }

    /**
     * Deletes a user by ID.
     */
    public void delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Maps the current ResultSet row to a User object.
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        return user;
    }
}
