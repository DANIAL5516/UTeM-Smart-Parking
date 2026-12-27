
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.QRCodeVerification;

public class QRCodeScannerDAO {

    public QRCodeVerification findByReservationId(int reservationId)
            throws SQLException {

        String sql = """
            SELECT
                r.reservation_id,
                u.full_name,
                u.user_identifier,
                v.plate_number,
                pa.area_name,
                ps.slot_code,
                r.start_time,
                r.end_time,
                r.reservation_status,
                sess.session_status
            FROM reservations r
            JOIN users u ON r.user_id = u.user_id
            JOIN vehicles v ON r.vehicle_id = v.vehicle_id
            JOIN parking_slots ps ON r.slot_id = ps.slot_id
            JOIN parking_areas pa ON ps.area_id = pa.area_id
            LEFT JOIN parking_sessions sess
                ON r.reservation_id = sess.reservation_id
            WHERE r.reservation_id = ?
              AND r.is_deleted = FALSE
            """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Unable to connect to database.");
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setInt(1, reservationId);

                try (ResultSet rs = statement.executeQuery()) {

                    if (!rs.next()) {
                        return null;
                    }

                    QRCodeVerification result =
                            new QRCodeVerification();

                    result.setReservationId(
                            rs.getInt("reservation_id"));

                    result.setCustomerName(
                            rs.getString("full_name"));

                    result.setUserIdentifier(
                            rs.getString("user_identifier"));

                    result.setPlateNumber(
                            rs.getString("plate_number"));

                    result.setAreaName(
                            rs.getString("area_name"));

                    result.setSlotCode(
                            rs.getString("slot_code"));

                    result.setStartTime(
                            rs.getString("start_time"));

                    result.setEndTime(
                            rs.getString("end_time"));

                    result.setReservationStatus(
                            rs.getString("reservation_status"));

                    result.setSessionStatus(
                            rs.getString("session_status"));

                    return result;
                }
            }
        }
    }
}
