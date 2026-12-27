
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.Reservation;
import com.utem.parking.util.QRCodeUtil;

public class ReservationDAO {

    // Get database connection
    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException(
                    "Unable to connect to database.");
        }

        return connection;
    }

    // View all active reservations
    public List<Reservation> findAll() throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT *
                FROM reservations
                WHERE is_deleted = FALSE
                ORDER BY reservation_id DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                reservations.add(mapReservation(result));
            }
        }

        return reservations;
    }

    // Search reservations by ID, user, vehicle, slot or status
    public List<Reservation> search(String keyword)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT *
                FROM reservations
                WHERE is_deleted = FALSE
                AND (
                    CAST(reservation_id AS CHAR) LIKE ?
                    OR CAST(user_id AS CHAR) LIKE ?
                    OR CAST(vehicle_id AS CHAR) LIKE ?
                    OR CAST(slot_id AS CHAR) LIKE ?
                    OR reservation_status LIKE ?
                )
                ORDER BY reservation_id DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String value = "%" + keyword.trim() + "%";

            for (int i = 1; i <= 5; i++) {
                statement.setString(i, value);
            }

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    reservations.add(mapReservation(result));
                }
            }
        }

        return reservations;
    }

    // Create reservation and automatically:
    // 1. Generate Reservation ID
    // 2. Generate and save QR Code content
    // 3. Create Parking Session
    public boolean createReservation(Reservation reservation)
            throws SQLException {

        String lockSql = """
                SELECT slot_id
                FROM parking_slots
                WHERE slot_id = ?
                AND slot_status = 'AVAILABLE'
                AND is_deleted = FALSE
                FOR UPDATE
                """;

        String vehicleSql = """
                SELECT vehicle_id
                FROM vehicles
                WHERE vehicle_id = ?
                AND user_id = ?
                AND is_deleted = FALSE
                """;

        String overlapSql = """
                SELECT COUNT(*)
                FROM reservations
                WHERE slot_id = ?
                AND is_deleted = FALSE
                AND reservation_status IN ('PENDING', 'CONFIRMED')
                AND start_time < ?
                AND end_time > ?
                """;

        String insertSql = """
                INSERT INTO reservations
                (
                    user_id,
                    vehicle_id,
                    slot_id,
                    start_time,
                    end_time,
                    reservation_status,
                    is_deleted
                )
                VALUES (?, ?, ?, ?, ?, 'CONFIRMED', FALSE)
                """;

        String qrSql = """
                UPDATE reservations
                SET qr_code = ?
                WHERE reservation_id = ?
                AND is_deleted = FALSE
                """;

        String sessionSql = """
                INSERT INTO parking_sessions
                (reservation_id, session_status)
                VALUES (?, 'NOT_STARTED')
                """;

        try (Connection connection = getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Verify selected vehicle belongs to user
                try (PreparedStatement vehicleStatement =
                        connection.prepareStatement(vehicleSql)) {

                    vehicleStatement.setInt(
                            1, reservation.getVehicleId());

                    vehicleStatement.setInt(
                            2, reservation.getUserId());

                    try (ResultSet result =
                            vehicleStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Selected vehicle does not belong "
                                    + "to this user or is unavailable.");
                        }
                    }
                }

                // Lock and verify selected parking slot
                try (PreparedStatement lockStatement =
                        connection.prepareStatement(lockSql)) {

                    lockStatement.setInt(
                            1, reservation.getSlotId());

                    try (ResultSet result =
                            lockStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Selected parking slot is unavailable. "
                                    + "Please choose another slot.");
                        }
                    }
                }

                // Check overlapping reservations
                try (PreparedStatement overlapStatement =
                        connection.prepareStatement(overlapSql)) {

                    overlapStatement.setInt(
                            1, reservation.getSlotId());

                    overlapStatement.setTimestamp(
                            2, Timestamp.valueOf(
                                    reservation.getEndTime()));

                    overlapStatement.setTimestamp(
                            3, Timestamp.valueOf(
                                    reservation.getStartTime()));

                    try (ResultSet result =
                            overlapStatement.executeQuery()) {

                        if (result.next() && result.getInt(1) > 0) {
                            throw new SQLException(
                                    "This parking slot is already reserved "
                                    + "during the selected time.");
                        }
                    }
                }

                // Insert reservation
                try (PreparedStatement insertStatement =
                        connection.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    insertStatement.setInt(
                            1, reservation.getUserId());

                    insertStatement.setInt(
                            2, reservation.getVehicleId());

                    insertStatement.setInt(
                            3, reservation.getSlotId());

                    insertStatement.setTimestamp(
                            4, Timestamp.valueOf(
                                    reservation.getStartTime()));

                    insertStatement.setTimestamp(
                            5, Timestamp.valueOf(
                                    reservation.getEndTime()));

                    int affectedRows =
                            insertStatement.executeUpdate();

                    if (affectedRows == 0) {
                        throw new SQLException(
                                "Reservation could not be created.");
                    }

                    // Get generated Reservation ID
                    try (ResultSet keys =
                            insertStatement.getGeneratedKeys()) {

                        if (keys.next()) {

                            reservation.setReservationId(
                                    keys.getInt(1));

                        } else {

                            throw new SQLException(
                                    "Unable to retrieve reservation ID.");
                        }
                    }
                }

                // Generate unique QR Code content
                String qrCodeContent =
                        QRCodeUtil.createPayload(
                                reservation.getReservationId());

                // Save QR Code content into database
                try (PreparedStatement qrStatement =
                        connection.prepareStatement(qrSql)) {

                    qrStatement.setString(
                            1, qrCodeContent);

                    qrStatement.setInt(
                            2, reservation.getReservationId());

                    int qrRows = qrStatement.executeUpdate();

                    if (qrRows == 0) {
                        throw new SQLException(
                                "QR Code information could not be saved.");
                    }
                }

                reservation.setQrCode(qrCodeContent);

                // Automatically create parking session
                try (PreparedStatement sessionStatement =
                        connection.prepareStatement(sessionSql)) {

                    sessionStatement.setInt(
                            1, reservation.getReservationId());

                    int sessionRows =
                            sessionStatement.executeUpdate();

                    if (sessionRows == 0) {
                        throw new SQLException(
                                "Parking session could not be created.");
                    }
                }

                // Commit all operations
                connection.commit();

                return true;

            } catch (SQLException | RuntimeException ex) {

                connection.rollback();

                throw ex;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    // Cancel reservation (Admin use)
    public boolean cancelReservation(int reservationId)
            throws SQLException {

        String sql = """
                UPDATE reservations
                SET reservation_status = 'CANCELLED'
                WHERE reservation_id = ?
                AND is_deleted = FALSE
                AND reservation_status IN ('PENDING', 'CONFIRMED')
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            return statement.executeUpdate() > 0;
        }
    }

    // Cancel reservation belonging to a specific user
    public boolean cancelReservation(int reservationId, int userId)
            throws SQLException {

        String sql = """
                UPDATE reservations
                SET reservation_status = 'CANCELLED'
                WHERE reservation_id = ?
                AND user_id = ?
                AND is_deleted = FALSE
                AND reservation_status IN ('PENDING', 'CONFIRMED')
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // Find reservations belonging to a specific user
    public List<Reservation> findByUserId(int userId)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT reservation_id, user_id, vehicle_id, slot_id,
                       start_time, end_time, reservation_status,
                       qr_code, is_deleted
                FROM reservations
                WHERE user_id = ?
                AND is_deleted = FALSE
                ORDER BY reservation_id DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    reservations.add(mapReservation(result));
                }
            }
        }

        return reservations;
    }

    // Convert database record into Reservation object
    private Reservation mapReservation(ResultSet result)
            throws SQLException {

        Reservation reservation = new Reservation();

        reservation.setReservationId(
                result.getInt("reservation_id"));

        reservation.setUserId(
                result.getInt("user_id"));

        reservation.setVehicleId(
                result.getInt("vehicle_id"));

        reservation.setSlotId(
                result.getInt("slot_id"));

        Timestamp start = result.getTimestamp("start_time");
        Timestamp end = result.getTimestamp("end_time");

        if (start != null) {
            reservation.setStartTime(
                    start.toLocalDateTime());
        }

        if (end != null) {
            reservation.setEndTime(
                    end.toLocalDateTime());
        }

        reservation.setReservationStatus(
                result.getString("reservation_status"));

        reservation.setQrCode(
                result.getString("qr_code"));

        reservation.setDeleted(
                result.getBoolean("is_deleted"));

        return reservation;
    }
}
