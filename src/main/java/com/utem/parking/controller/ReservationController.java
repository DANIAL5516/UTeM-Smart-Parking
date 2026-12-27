
package com.utem.parking.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.dao.ReservationDAO;
import com.utem.parking.model.Reservation;
import com.utem.parking.model.User;

public class ReservationController {

    private final ReservationDAO reservationDAO;
    private final ActivityLogController activityLogController;

    public ReservationController() {

        reservationDAO = new ReservationDAO();
        activityLogController = new ActivityLogController();
    }

    // Get reservations according to user role
    public List<Reservation> getReservations(User user)
            throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return reservationDAO.findAll();
        }

        return reservationDAO.findByUserId(user.getUserId());
    }

    // Search reservations according to user role
    public List<Reservation> searchReservations(
            String keyword, User user) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }

        String search = keyword == null ? "" : keyword.trim();

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            if (search.isEmpty()) {
                return reservationDAO.findAll();
            }

            return reservationDAO.search(search);
        }

        List<Reservation> userReservations =
                reservationDAO.findByUserId(user.getUserId());

        if (search.isEmpty()) {
            return userReservations;
        }

        List<Reservation> filtered = new ArrayList<>();

        for (Reservation reservation : userReservations) {

            String value = search.toLowerCase();

            if (String.valueOf(reservation.getReservationId())
                    .contains(value)
                    || String.valueOf(reservation.getVehicleId())
                    .contains(value)
                    || String.valueOf(reservation.getSlotId())
                    .contains(value)
                    || reservation.getReservationStatus()
                    .toLowerCase().contains(value)) {

                filtered.add(reservation);
            }
        }

        return filtered;
    }

    // Create reservation
    public boolean createReservation(Reservation reservation)
            throws SQLException {

        if (reservation == null) {
            throw new IllegalArgumentException(
                    "Reservation information is required.");
        }

        if (reservation.getUserId() <= 0
                || reservation.getVehicleId() <= 0
                || reservation.getSlotId() <= 0) {

            throw new IllegalArgumentException(
                    "Please select a valid vehicle and parking slot.");
        }

        LocalDateTime start = reservation.getStartTime();
        LocalDateTime end = reservation.getEndTime();

        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Please enter the reservation date and time.");
        }

        if (!start.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Reservation start time must be in the future.");
        }

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException(
                    "End time must be after start time.");
        }

        long durationMinutes =
                ChronoUnit.MINUTES.between(start, end);

        if (durationMinutes < 30) {
            throw new IllegalArgumentException(
                    "Minimum reservation duration is 30 minutes.");
        }

        if (durationMinutes > 1440) {
            throw new IllegalArgumentException(
                    "Maximum reservation duration is 24 hours.");
        }

        boolean created =
                reservationDAO.createReservation(reservation);

        // Record activity only after successful creation
        if (created) {

            recordActivitySafely(
                    reservation.getUserId(),
                    "RESERVATION_CREATED",
                    "New reservation created. Vehicle ID: "
                    + reservation.getVehicleId()
                    + ", Parking Slot ID: "
                    + reservation.getSlotId()
            );
        }

        return created;
    }

    // Cancel reservation according to user role
    public boolean cancelReservation(
            int reservationId, User user) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }

        if (reservationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid reservation ID.");
        }

        boolean cancelled;

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            cancelled =
                    reservationDAO.cancelReservation(reservationId);

        } else {

            cancelled = reservationDAO.cancelReservation(
                    reservationId, user.getUserId());
        }

        // Record activity only after successful cancellation
        if (cancelled) {

            recordActivitySafely(
                    user.getUserId(),
                    "RESERVATION_CANCELLED",
                    "Reservation ID: "
                    + reservationId
                    + " was cancelled."
            );
        }

        return cancelled;
    }

    // Safely record activity without interrupting main operation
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
                    "Unable to record activity log: "
                    + ex.getMessage()
            );
        }
    }

    // Calculate reservation duration in hours
    public double calculateDurationHours(
            LocalDateTime start, LocalDateTime end) {

        if (start == null || end == null || !end.isAfter(start)) {
            return 0;
        }

        long minutes =
                ChronoUnit.MINUTES.between(start, end);

        return minutes / 60.0;
    }
}
