
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.ParkingHistoryDAO;
import com.utem.parking.model.ParkingHistory;
import com.utem.parking.model.User;

public class ParkingHistoryController {

    private final ParkingHistoryDAO historyDAO;

    public ParkingHistoryController() {
        historyDAO = new ParkingHistoryDAO();
    }

    // Retrieve history for the currently logged-in Student or Staff
    public List<ParkingHistory> getMyParkingHistory(User currentUser)
            throws SQLException {

        if (currentUser == null) {
            throw new IllegalArgumentException(
                    "User information is not available.");
        }

        String role = currentUser.getRole();

        if (!"STUDENT".equalsIgnoreCase(role)
                && !"STAFF".equalsIgnoreCase(role)) {

            throw new IllegalArgumentException(
                    "Only Students and Staff can access My Parking History.");
        }

        if (!"ACTIVE".equalsIgnoreCase(
                currentUser.getAccountStatus())) {

            throw new IllegalArgumentException(
                    "Your account is not active.");
        }

        return historyDAO.findByUserId(currentUser.getUserId());
    }
}
