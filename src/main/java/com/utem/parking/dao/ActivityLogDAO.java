
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.ActivityLog;

public class ActivityLogDAO {

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Database connection failed.");
        }

        return connection;
    }

    public List<ActivityLog> findAll() throws SQLException {

        List<ActivityLog> logs = new ArrayList<>();

        String sql = """
            SELECT log_id, user_id, activity_type,
                   description, created_at
            FROM activity_logs
            ORDER BY created_at DESC, log_id DESC
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                logs.add(mapLog(rs));
            }
        }

        return logs;
    }

    public List<ActivityLog> search(String keyword)
            throws SQLException {

        List<ActivityLog> logs = new ArrayList<>();

        String sql = """
            SELECT log_id, user_id, activity_type,
                   description, created_at
            FROM activity_logs
            WHERE CAST(log_id AS CHAR) LIKE ?
               OR CAST(user_id AS CHAR) LIKE ?
               OR activity_type LIKE ?
               OR description LIKE ?
            ORDER BY created_at DESC, log_id DESC
            """;

        String searchValue = "%" + keyword + "%";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);
            statement.setString(4, searchValue);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    logs.add(mapLog(rs));
                }
            }
        }

        return logs;
    }

    public void createLog(Integer userId,
            String activityType, String description)
            throws SQLException {

        String sql = """
            INSERT INTO activity_logs
                (user_id, activity_type, description)
            VALUES (?, ?, ?)
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            if (userId == null) {
                statement.setNull(1, java.sql.Types.INTEGER);
            } else {
                statement.setInt(1, userId);
            }

            statement.setString(2, activityType);
            statement.setString(3, description);

            statement.executeUpdate();
        }
    }

    private ActivityLog mapLog(ResultSet rs)
            throws SQLException {

        int userIdValue = rs.getInt("user_id");

        Integer userId = rs.wasNull() ? null : userIdValue;

        Timestamp timestamp = rs.getTimestamp("created_at");

        LocalDateTimeValue dateValue =
                new LocalDateTimeValue(timestamp);

        return new ActivityLog(
                rs.getInt("log_id"),
                userId,
                rs.getString("activity_type"),
                rs.getString("description"),
                dateValue.getValue()
        );
    }

    private static class LocalDateTimeValue {

        private final Timestamp timestamp;

        LocalDateTimeValue(Timestamp timestamp) {
            this.timestamp = timestamp;
        }

        java.time.LocalDateTime getValue() {
            return timestamp == null
                    ? null
                    : timestamp.toLocalDateTime();
        }
    }
}
