
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.ParkingAvailabilityDAO;
import com.utem.parking.model.ParkingAvailability;
import com.utem.parking.model.User;

public class ParkingAvailabilityController {

    private final ParkingAvailabilityDAO availabilityDAO;

    public ParkingAvailabilityController() {
        availabilityDAO = new ParkingAvailabilityDAO();
    }

    // View parking availability for Student and Staff
    public List<ParkingAvailability> getAllAvailability(
            User currentUser) throws SQLException {

        validateUser(currentUser);

        return availabilityDAO.findAll();
    }

    // Search parking availability
    public List<ParkingAvailability> searchAvailability(
            String keyword,
            User currentUser) throws SQLException {

        validateUser(currentUser);

        if (keyword == null || keyword.trim().isEmpty()) {
            return availabilityDAO.findAll();
        }

        return availabilityDAO.search(keyword.trim());
    }

    private void validateUser(User currentUser) {

        if (currentUser == null) {
            throw new IllegalArgumentException(
                    "User information is not available.");
        }

        String role = currentUser.getRole();

        if (!"STUDENT".equalsIgnoreCase(role)
                && !"STAFF".equalsIgnoreCase(role)) {

            throw new IllegalArgumentException(
                    "Only Students and Staff can access parking availability.");
        }

        if (!"ACTIVE".equalsIgnoreCase(
                currentUser.getAccountStatus())) {

            throw new IllegalArgumentException(
                    "Your account is not active.");
        }
    }
}
