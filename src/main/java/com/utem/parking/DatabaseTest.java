
package com.utem.parking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.utem.parking.config.DatabaseConnection;

public class DatabaseTest {

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("       UTEM SMART PARKING");
        System.out.println("       DATABASE TEST");
        System.out.println("====================================");

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                System.out.println("Database connection failed!");
                return;
            }

            System.out.println("Database connection: SUCCESS");

            // Test users table
            String userSQL = "SELECT COUNT(*) FROM users";

            try (PreparedStatement statement =
                    connection.prepareStatement(userSQL);
                 ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    System.out.println("Total users: " + result.getInt(1));
                }
            }

            // Test parking slots table
            String slotSQL = "SELECT COUNT(*) FROM parking_slots";

            try (PreparedStatement statement =
                    connection.prepareStatement(slotSQL);
                 ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    System.out.println("Total parking slots: " + result.getInt(1));
                }
            }

            // Test available parking slots
            String availableSQL =
                    "SELECT COUNT(*) FROM parking_slots " +
                    "WHERE slot_status = 'AVAILABLE' AND is_deleted = FALSE";

            try (PreparedStatement statement =
                    connection.prepareStatement(availableSQL);
                 ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    System.out.println(
                            "Available parking slots: " + result.getInt(1));
                }
            }

            System.out.println("------------------------------------");
            System.out.println("DATABASE TEST COMPLETED!");

        } catch (SQLException e) {
            System.out.println("Database test failed!");
            e.printStackTrace();
        }
    }
}
