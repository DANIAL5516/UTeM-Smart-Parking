
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.ParkingSession;

public class ParkingSessionDAO {

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    // Create a parking session for a confirmed reservation
    public boolean createSession(int reservationId) throws SQLException {

        String sql = """
                INSERT INTO parking_sessions
                (reservation_id, session_status)
                SELECT reservation_id, 'NOT_STARTED'
                FROM reservations
                WHERE reservation_id = ?
                AND reservation_status = 'CONFIRMED'
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            return statement.executeUpdate() > 0;
        }
    }

    // Check in a parking session
    public boolean checkIn(int sessionId) throws SQLException {

        String sql = """
                UPDATE parking_sessions
                SET check_in_time = CURRENT_TIMESTAMP,
                    session_status = 'IN_PROGRESS'
                WHERE session_id = ?
                AND session_status = 'NOT_STARTED'
                AND check_in_time IS NULL
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sessionId);

            return statement.executeUpdate() > 0;
        }
    }

    // Check out a parking session
    public boolean checkOut(int sessionId) throws SQLException {

        String sql = """
                UPDATE parking_sessions
                SET check_out_time = CURRENT_TIMESTAMP,
                    session_status = 'COMPLETED'
                WHERE session_id = ?
                AND session_status = 'IN_PROGRESS'
                AND check_in_time IS NOT NULL
                AND check_out_time IS NULL
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sessionId);

            return statement.executeUpdate() > 0;
        }
    }

    // Retrieve all parking sessions
    public List<ParkingSession> findAll() throws SQLException {

        List<ParkingSession> sessions = new ArrayList<>();

        String sql = """
                SELECT session_id, reservation_id,
                       check_in_time, check_out_time,
                       session_status
                FROM parking_sessions
                ORDER BY session_id DESC
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                sessions.add(mapSession(result));
            }
        }

        return sessions;
    }

    // Retrieve a parking session by ID
    public ParkingSession findById(int sessionId) throws SQLException {

        String sql = """
                SELECT session_id, reservation_id,
                       check_in_time, check_out_time,
                       session_status
                FROM parking_sessions
                WHERE session_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sessionId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapSession(result);
                }
            }
        }

        return null;
    }

    // Map database result to ParkingSession object
    private ParkingSession mapSession(ResultSet result)
            throws SQLException {

        ParkingSession session = new ParkingSession();

        session.setSessionId(result.getInt("session_id"));
        session.setReservationId(result.getInt("reservation_id"));

        if (result.getTimestamp("check_in_time") != null) {
            session.setCheckInTime(
                    result.getTimestamp("check_in_time").toLocalDateTime());
        }

        if (result.getTimestamp("check_out_time") != null) {
            session.setCheckOutTime(
                    result.getTimestamp("check_out_time").toLocalDateTime());
        }

        session.setSessionStatus(result.getString("session_status"));

        return session;
    }
}
