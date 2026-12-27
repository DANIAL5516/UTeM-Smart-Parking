
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.User;

public class UserDAO {

    // Get database connection
    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }

        return connection;
    }

    // Convert database record into User object
    private User mapUser(ResultSet result) throws SQLException {

        return new User(
                result.getInt("user_id"),
                result.getString("user_identifier"),
                result.getString("full_name"),
                result.getString("email"),
                null,
                result.getString("role"),
                result.getString("account_status"),
                result.getBoolean("is_deleted")
        );
    }

    // View all active users
    public List<User> findAll() throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = """
                SELECT user_id, user_identifier, full_name,
                       email, role, account_status, is_deleted
                FROM users
                WHERE is_deleted = FALSE
                ORDER BY user_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                users.add(mapUser(result));
            }
        }

        return users;
    }

    // Search users by ID, name, email or role
    public List<User> search(String keyword) throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = """
                SELECT user_id, user_identifier, full_name,
                       email, role, account_status, is_deleted
                FROM users
                WHERE is_deleted = FALSE
                AND (
                    user_identifier LIKE ?
                    OR full_name LIKE ?
                    OR email LIKE ?
                    OR role LIKE ?
                )
                ORDER BY user_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String searchValue = "%" + keyword.trim() + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);
            statement.setString(4, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    users.add(mapUser(result));
                }
            }
        }

        return users;
    }

    // Update user information
    public boolean update(User user) throws SQLException {

        String sql = """
                UPDATE users
                SET full_name = ?,
                    email = ?,
                    role = ?,
                    account_status = ?
                WHERE user_id = ?
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getRole());
            statement.setString(4, user.getAccountStatus());
            statement.setInt(5, user.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    // Soft delete user
    public boolean softDelete(int userId) throws SQLException {

        String sql = """
                UPDATE users
                SET is_deleted = TRUE
                WHERE user_id = ?
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // Find an active user by Student / Staff ID
    public User findByIdentifier(String identifier) throws SQLException {

        String sql = """
                SELECT user_id, user_identifier, full_name,
                       email, role, account_status, is_deleted
                FROM users
                WHERE user_identifier = ?
                AND is_deleted = FALSE
                LIMIT 1
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, identifier);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    // Retrieve stored password hash for authentication
    public String findPasswordHash(String identifier) throws SQLException {

        String sql = """
                SELECT password_hash
                FROM users
                WHERE user_identifier = ?
                AND is_deleted = FALSE
                LIMIT 1
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, identifier);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getString("password_hash");
                }
            }
        }

        return null;
    }

    // Register a new user
    public boolean createUser(
            User user,
            String passwordHash) throws SQLException {

        String sql = """
                INSERT INTO users
                (user_identifier, full_name, email, password_hash,
                 role, account_status, is_deleted)
                VALUES (?, ?, ?, ?, 'STUDENT', 'ACTIVE', FALSE)
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUserIdentifier());
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getEmail());
            statement.setString(4, passwordHash);

            return statement.executeUpdate() > 0;
        }
    }
 // Create a user with a selected role (Admin User Management)
    public boolean createUser(
            User user,
            String passwordHash,
            String role) throws SQLException {

        String sql = """
                INSERT INTO users
                (user_identifier, full_name, email, password_hash,
                 role, account_status, is_deleted)
                VALUES (?, ?, ?, ?, ?, 'ACTIVE', FALSE)
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUserIdentifier());
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getEmail());
            statement.setString(4, passwordHash);
            statement.setString(5, role);

            return statement.executeUpdate() > 0;
        }
    }

}
