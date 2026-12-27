
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import com.utem.parking.config.DatabaseConnection;

public class ReportDAO {

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to the database.");
        }

        return connection;
    }

    // Reservation count grouped by reservation status
    public Map<String, Integer> getReservationReport()
            throws SQLException {

        Map<String, Integer> report = new LinkedHashMap<>();

        String sql =
                "SELECT reservation_status, COUNT(*) AS total "
                + "FROM reservations "
                + "WHERE is_deleted = FALSE "
                + "GROUP BY reservation_status "
                + "ORDER BY reservation_status";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                String status = result.getString("reservation_status");
                int total = result.getInt("total");

                report.put(status, total);
            }
        }

        return report;
    }

    // Parking session count grouped by session status
    public Map<String, Integer> getParkingSessionReport()
            throws SQLException {

        Map<String, Integer> report = new LinkedHashMap<>();

        String sql =
                "SELECT ps.session_status, COUNT(*) AS total "
                + "FROM parking_sessions ps "
                + "INNER JOIN reservations r "
                + "ON ps.reservation_id = r.reservation_id "
                + "WHERE r.is_deleted = FALSE "
                + "GROUP BY ps.session_status "
                + "ORDER BY ps.session_status";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                String status = result.getString("session_status");
                int total = result.getInt("total");

                report.put(status, total);
            }
        }

        return report;
    }

    // Reservation count grouped by parking area
    public Map<String, Integer> getParkingAreaReport()
            throws SQLException {

        Map<String, Integer> report = new LinkedHashMap<>();

        String sql =
                "SELECT pa.area_name, COUNT(r.reservation_id) AS total "
                + "FROM parking_areas pa "
                + "LEFT JOIN parking_slots ps "
                + "ON pa.area_id = ps.area_id "
                + "AND ps.is_deleted = FALSE "
                + "LEFT JOIN reservations r "
                + "ON ps.slot_id = r.slot_id "
                + "AND r.is_deleted = FALSE "
                + "WHERE pa.is_deleted = FALSE "
                + "GROUP BY pa.area_id, pa.area_name "
                + "ORDER BY pa.area_name";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                String areaName = result.getString("area_name");
                int total = result.getInt("total");

                report.put(areaName, total);
            }
        }

        return report;
    }

    // Total reservations
    public int getTotalReservations() throws SQLException {

        String sql =
                "SELECT COUNT(*) AS total "
                + "FROM reservations "
                + "WHERE is_deleted = FALSE";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt("total");
            }
        }

        return 0;
    }

    // Total parking sessions
    public int getTotalSessions() throws SQLException {

        String sql =
                "SELECT COUNT(*) AS total "
                + "FROM parking_sessions ps "
                + "INNER JOIN reservations r "
                + "ON ps.reservation_id = r.reservation_id "
                + "WHERE r.is_deleted = FALSE";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt("total");
            }
        }

        return 0;
    }

    // Total active parking areas
    public int getTotalParkingAreas() throws SQLException {

        String sql =
                "SELECT COUNT(*) AS total "
                + "FROM parking_areas "
                + "WHERE is_deleted = FALSE";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt("total");
            }
        }

        return 0;
    }
}
