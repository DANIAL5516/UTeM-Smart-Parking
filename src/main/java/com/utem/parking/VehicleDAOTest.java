
package com.utem.parking;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.VehicleDAO;
import com.utem.parking.model.Vehicle;

public class VehicleDAOTest {

    public static void main(String[] args) {

        VehicleDAO vehicleDAO = new VehicleDAO();

        try {

            System.out.println("====================================");
            System.out.println("       UTEM SMART PARKING");
            System.out.println("        VEHICLE DAO TEST");
            System.out.println("====================================");

            // Test View All Vehicles
            System.out.println("\n--- ALL ACTIVE VEHICLES ---");

            List<Vehicle> vehicles = vehicleDAO.findAll();

            for (Vehicle vehicle : vehicles) {

                System.out.println(
                        "Vehicle ID: " + vehicle.getVehicleId() +
                        " | User ID: " + vehicle.getUserId() +
                        " | Plate: " + vehicle.getPlateNumber() +
                        " | Type: " + vehicle.getVehicleType() +
                        " | Brand: " + vehicle.getVehicleBrand() +
                        " | Color: " + vehicle.getVehicleColor()
                );
            }

            System.out.println("\nTotal active vehicles: " + vehicles.size());

            // Test Search Vehicle
            System.out.println("\n--- SEARCH VEHICLE: Honda ---");

            List<Vehicle> searchResults = vehicleDAO.search("Honda");

            for (Vehicle vehicle : searchResults) {
                System.out.println(vehicle);
            }

            System.out.println("\nSearch results: " + searchResults.size());

            System.out.println("\n====================================");
            System.out.println("          TEST COMPLETED");
            System.out.println("====================================");

        } catch (SQLException e) {

            System.out.println("VEHICLE DAO TEST FAILED!");
            e.printStackTrace();
        }
    }
}
