
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.utem.parking.config.DatabaseConnection;

public class DashboardDAO {

    private Connection getConnection() throws SQLException {
        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to the database.");
        }

        return connection;
    }

    public int getTotalSlots() throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM parking_slots
                WHERE is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }

    public int getAvailableSlots() throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM parking_slots
                WHERE slot_status = 'AVAILABLE'
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }

    public int getOccupiedSlots() throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM parking_slots
                WHERE slot_status = 'OCCUPIED'
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }

    public int getReservedSlots() throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM parking_slots
                WHERE slot_status = 'RESERVED'
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }

    public int getTotalReservations() throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM reservations
                WHERE reservation_status IN ('PENDING', 'CONFIRMED')
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }
}
