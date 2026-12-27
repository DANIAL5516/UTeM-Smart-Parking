
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.ParkingNotification;

public class NotificationDAO {

    private Connection getConnection() throws SQLException {
        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }

        return connection;
    }

    // Get all notifications (Admin)
    public List<ParkingNotification> findAll() throws SQLException {
        List<ParkingNotification> notifications = new ArrayList<>();

        String sql = """
                SELECT *
                FROM notifications
                ORDER BY created_at DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                notifications.add(mapNotification(result));
            }
        }

        return notifications;
    }

    // Get notifications belonging to a specific user
    public List<ParkingNotification> findByUserId(int userId)
            throws SQLException {

        List<ParkingNotification> notifications = new ArrayList<>();

        String sql = """
                SELECT *
                FROM notifications
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    notifications.add(mapNotification(result));
                }
            }
        }

        return notifications;
    }

    // Search notifications (Admin)
    public List<ParkingNotification> search(String keyword)
            throws SQLException {

        List<ParkingNotification> notifications = new ArrayList<>();

        String sql = """
                SELECT *
                FROM notifications
                WHERE CAST(notification_id AS CHAR) LIKE ?
                OR CAST(user_id AS CHAR) LIKE ?
                OR title LIKE ?
                OR message LIKE ?
                ORDER BY created_at DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String value = "%" + keyword.trim() + "%";

            for (int i = 1; i <= 4; i++) {
                statement.setString(i, value);
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    notifications.add(mapNotification(result));
                }
            }
        }

        return notifications;
    }

    // Create notification
    public boolean createNotification(ParkingNotification notification)
            throws SQLException {

        String sql = """
                INSERT INTO notifications
                (user_id, title, message, is_read)
                VALUES (?, ?, ?, FALSE)
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notification.getUserId());
            statement.setString(2, notification.getTitle());
            statement.setString(3, notification.getMessage());

            return statement.executeUpdate() > 0;
        }
    }

    // Mark notification as read
    public boolean markAsRead(int notificationId, int userId)
            throws SQLException {

        String sql = """
                UPDATE notifications
                SET is_read = TRUE
                WHERE notification_id = ?
                AND user_id = ?
                AND is_read = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notificationId);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // Mark all notifications as read for a user
    public boolean markAllAsRead(int userId) throws SQLException {

        String sql = """
                UPDATE notifications
                SET is_read = TRUE
                WHERE user_id = ?
                AND is_read = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() >= 0;
        }
    }

    // Delete notification (Admin only)
    public boolean deleteNotification(int notificationId)
            throws SQLException {

        String sql = """
                DELETE FROM notifications
                WHERE notification_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notificationId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert database record into ParkingNotification object
    private ParkingNotification mapNotification(ResultSet result)
            throws SQLException {

        ParkingNotification notification = new ParkingNotification();

        notification.setNotificationId(
                result.getInt("notification_id"));

        notification.setUserId(
                result.getInt("user_id"));

        notification.setTitle(
                result.getString("title"));

        notification.setMessage(
                result.getString("message"));

        notification.setRead(
                result.getBoolean("is_read"));

        Timestamp createdAt = result.getTimestamp("created_at");

        if (createdAt != null) {
            notification.setCreatedAt(createdAt.toLocalDateTime());
        }

        return notification;
    }
}
