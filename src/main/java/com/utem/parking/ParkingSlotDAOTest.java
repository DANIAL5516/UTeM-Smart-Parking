
package com.utem.parking;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.ParkingSlotDAO;
import com.utem.parking.model.ParkingSlot;

public class ParkingSlotDAOTest {

    public static void main(String[] args) {

        ParkingSlotDAO slotDAO = new ParkingSlotDAO();

        try {

            System.out.println("====================================");
            System.out.println("       UTEM SMART PARKING");
            System.out.println("       PARKING SLOT DAO TEST");
            System.out.println("====================================");

            // Test View All Slots
            System.out.println("\n--- ALL PARKING SLOTS ---");

            List<ParkingSlot> slots = slotDAO.findAll();

            for (ParkingSlot slot : slots) {

                System.out.println(
                        "Slot ID: " + slot.getSlotId() +
                        " | Area ID: " + slot.getAreaId() +
                        " | Code: " + slot.getSlotCode() +
                        " | Type: " + slot.getSlotType() +
                        " | Status: " + slot.getSlotStatus()
                );
            }

            System.out.println("\nTotal parking slots: " + slots.size());

            // Test Available Slots
            System.out.println("\n--- AVAILABLE PARKING SLOTS ---");

            List<ParkingSlot> availableSlots =
                    slotDAO.findAvailable();

            System.out.println(
                    "Available slots: " + availableSlots.size());

            // Test Search
            System.out.println("\n--- SEARCH: AVAILABLE ---");

            List<ParkingSlot> searchResults =
                    slotDAO.search("AVAILABLE");

            System.out.println(
                    "Search results: " + searchResults.size());

            System.out.println("\n====================================");
            System.out.println("          TEST COMPLETED");
            System.out.println("====================================");

        } catch (SQLException e) {

            System.out.println("PARKING SLOT DAO TEST FAILED!");
            e.printStackTrace();
        }
    }
}
