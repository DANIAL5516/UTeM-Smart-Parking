
package com.utem.parking.controller;

import java.sql.SQLException;

import com.utem.parking.dao.DashboardDAO;

public class DashboardController {

    private final DashboardDAO dashboardDAO;

    public DashboardController() {
        dashboardDAO = new DashboardDAO();
    }

    public int getTotalSlots() throws SQLException {
        return dashboardDAO.getTotalSlots();
    }

    public int getAvailableSlots() throws SQLException {
        return dashboardDAO.getAvailableSlots();
    }

    public int getOccupiedSlots() throws SQLException {
        return dashboardDAO.getOccupiedSlots();
    }

    public int getTotalReservations() throws SQLException {
        return dashboardDAO.getTotalReservations();
    }
}
