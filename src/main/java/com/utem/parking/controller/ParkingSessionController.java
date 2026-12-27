
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.ParkingSessionDAO;
import com.utem.parking.model.ParkingSession;
import com.utem.parking.model.User;

public class ParkingSessionController {

    private final ParkingSessionDAO sessionDAO;
    private final ActivityLogController activityLogController;

    public ParkingSessionController() {

        this.sessionDAO = new ParkingSessionDAO();
        this.activityLogController = new ActivityLogController();
    }

    public boolean createSession(int reservationId)
            throws SQLException {

        if (reservationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid reservation ID.");
        }

        return sessionDAO.createSession(reservationId);
    }

    // Original Check In method retained for compatibility
    public boolean checkIn(int sessionId)
            throws SQLException {

        if (sessionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid session ID.");
        }

        return sessionDAO.checkIn(sessionId);
    }

    // Check In with Activity Log
    public boolean checkIn(int sessionId, User currentUser)
            throws SQLException {

        if (sessionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid session ID.");
        }

        validateUser(currentUser);

        boolean success = sessionDAO.checkIn(sessionId);

        if (success) {

            recordActivitySafely(
                    currentUser.getUserId(),
                    "PARKING_CHECK_IN",
                    "Parking session ID: " + sessionId
                            + " checked in."
            );
        }

        return success;
    }

    // Original Check Out method retained for compatibility
    public boolean checkOut(int sessionId)
            throws SQLException {

        if (sessionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid session ID.");
        }

        return sessionDAO.checkOut(sessionId);
    }

    // Check Out with Activity Log
    public boolean checkOut(int sessionId, User currentUser)
            throws SQLException {

        if (sessionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid session ID.");
        }

        validateUser(currentUser);

        boolean success = sessionDAO.checkOut(sessionId);

        if (success) {

            recordActivitySafely(
                    currentUser.getUserId(),
                    "PARKING_CHECK_OUT",
                    "Parking session ID: " + sessionId
                            + " checked out."
            );
        }

        return success;
    }

    public List<ParkingSession> getAllSessions()
            throws SQLException {

        return sessionDAO.findAll();
    }

    public ParkingSession getSessionById(int sessionId)
            throws SQLException {

        if (sessionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid session ID.");
        }

        return sessionDAO.findById(sessionId);
    }

    // Validate current user
    private void validateUser(User currentUser) {

        if (currentUser == null) {
            throw new IllegalArgumentException(
                    "User information is required.");
        }
    }

    // Record activity without interrupting parking operations
    private void recordActivitySafely(
            Integer userId,
            String activityType,
            String description) {

        try {

            activityLogController.recordActivity(
                    userId,
                    activityType,
                    description
            );

        } catch (SQLException | RuntimeException ex) {

            System.err.println(
                    "Activity Log Error: " + ex.getMessage());
        }
    }
}
