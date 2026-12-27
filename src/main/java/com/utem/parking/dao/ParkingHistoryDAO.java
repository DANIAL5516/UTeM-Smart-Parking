
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.ParkingHistory;

public class ParkingHistoryDAO {

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }

        return connection;
    }

    // Retrieve parking history belonging to one user
    public List<ParkingHistory> findByUserId(int userId)
            throws SQLException {

        List<ParkingHistory> historyList = new ArrayList<>();

        String sql = """
                SELECT
                    r.reservation_id,
                    v.plate_number,
                    pa.area_name,
                    ps.slot_code,
                    r.start_time,
                    r.end_time,
                    r.reservation_status,
                    pss.check_in_time,
                    pss.check_out_time,
                    pss.session_status

                FROM reservations r

                LEFT JOIN vehicles v
                    ON r.vehicle_id = v.vehicle_id

                LEFT JOIN parking_slots ps
                    ON r.slot_id = ps.slot_id

                LEFT JOIN parking_areas pa
                    ON ps.area_id = pa.area_id

                LEFT JOIN parking_sessions pss
                    ON r.reservation_id = pss.reservation_id

                WHERE r.user_id = ?
                AND r.is_deleted = FALSE

                ORDER BY r.reservation_id DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Timestamp start =
                            result.getTimestamp("start_time");

                    Timestamp end =
                            result.getTimestamp("end_time");

                    Timestamp checkIn =
                            result.getTimestamp("check_in_time");

                    Timestamp checkOut =
                            result.getTimestamp("check_out_time");

                    ParkingHistory history = new ParkingHistory(
                            result.getInt("reservation_id"),
                            result.getString("plate_number"),
                            result.getString("area_name"),
                            result.getString("slot_code"),
                            formatTimestamp(start),
                            formatTimestamp(end),
                            result.getString("reservation_status"),
                            formatTimestamp(checkIn),
                            formatTimestamp(checkOut),
                            result.getString("session_status")
                    );

                    historyList.add(history);
                }
            }
        }

        return historyList;
    }

    private String formatTimestamp(Timestamp timestamp) {

        if (timestamp == null) {
            return "-";
        }

        return timestamp.toLocalDateTime()
                .toString()
                .replace("T", " ");
    }
}
