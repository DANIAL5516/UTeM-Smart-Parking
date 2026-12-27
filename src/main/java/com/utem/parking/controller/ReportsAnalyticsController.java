
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.Map;

import com.utem.parking.dao.ReportDAO;
import com.utem.parking.model.User;

public class ReportsAnalyticsController {

    private final ReportDAO reportDAO;

    public ReportsAnalyticsController() {
        reportDAO = new ReportDAO();
    }

    private void requireAdmin(User user) {

        if (user == null ||
                user.getRole() == null ||
                !user.getRole().equalsIgnoreCase("ADMIN")) {

            throw new SecurityException(
                    "Only administrators can access Reports & Analytics.");
        }
    }

    public Map<String, Integer> getReservationReport(User user)
            throws SQLException {

        requireAdmin(user);
        return reportDAO.getReservationReport();
    }

    public Map<String, Integer> getParkingSessionReport(User user)
            throws SQLException {

        requireAdmin(user);
        return reportDAO.getParkingSessionReport();
    }

    public Map<String, Integer> getParkingAreaReport(User user)
            throws SQLException {

        requireAdmin(user);
        return reportDAO.getParkingAreaReport();
    }

    public int getTotalReservations(User user)
            throws SQLException {

        requireAdmin(user);
        return reportDAO.getTotalReservations();
    }

    public int getTotalSessions(User user)
            throws SQLException {

        requireAdmin(user);
        return reportDAO.getTotalSessions();
    }

    public int getTotalParkingAreas(User user)
            throws SQLException {

        requireAdmin(user);
        return reportDAO.getTotalParkingAreas();
    }
}
