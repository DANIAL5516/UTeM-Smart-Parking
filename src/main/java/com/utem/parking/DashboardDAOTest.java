
package com.utem.parking;

import java.sql.SQLException;

import com.utem.parking.dao.DashboardDAO;

public class DashboardDAOTest {

    public static void main(String[] args) {

        DashboardDAO dashboardDAO = new DashboardDAO();

        try {
            System.out.println("==================================");
            System.out.println("      DASHBOARD STATISTICS");
            System.out.println("==================================");

            System.out.println("Total Parking Slots: "
                    + dashboardDAO.getTotalSlots());

            System.out.println("Available Slots: "
                    + dashboardDAO.getAvailableSlots());

            System.out.println("Occupied Slots: "
                    + dashboardDAO.getOccupiedSlots());

            System.out.println("Reserved Slots: "
                    + dashboardDAO.getReservedSlots());

            System.out.println("Active Reservations: "
                    + dashboardDAO.getTotalReservations());

            System.out.println("==================================");
            System.out.println("DASHBOARD DAO TEST SUCCESSFUL!");

        } catch (SQLException e) {
            System.out.println("Dashboard DAO Test Failed!");
            e.printStackTrace();
        }
    }
}
