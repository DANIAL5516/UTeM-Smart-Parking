package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.Vehicle;

public class VehicleDAO {

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }

        return connection;
    }

    // Convert database record into Vehicle object
    private Vehicle mapVehicle(ResultSet result) throws SQLException {

        return new Vehicle(
                result.getInt("vehicle_id"),
                result.getInt("user_id"),
                result.getString("plate_number"),
                result.getString("vehicle_type"),
                result.getString("vehicle_brand"),
                result.getString("vehicle_color"),
                result.getBoolean("is_deleted")
        );
    }

    // View all active vehicles
    public List<Vehicle> findAll() throws SQLException {

        List<Vehicle> vehicles = new ArrayList<>();

        String sql = """
                SELECT vehicle_id, user_id, plate_number,
                       vehicle_type, vehicle_brand, vehicle_color,
                       is_deleted
                FROM vehicles
                WHERE is_deleted = FALSE
                ORDER BY vehicle_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                vehicles.add(mapVehicle(result));
            }
        }

        return vehicles;
    }

    // Search vehicles by plate number, type or brand
    public List<Vehicle> search(String keyword) throws SQLException {

        List<Vehicle> vehicles = new ArrayList<>();

        String sql = """
                SELECT vehicle_id, user_id, plate_number,
                       vehicle_type, vehicle_brand, vehicle_color,
                       is_deleted
                FROM vehicles
                WHERE is_deleted = FALSE
                AND (
                    plate_number LIKE ?
                    OR vehicle_type LIKE ?
                    OR vehicle_brand LIKE ?
                )
                ORDER BY vehicle_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String searchValue = "%" + keyword.trim() + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    vehicles.add(mapVehicle(result));
                }
            }
        }

        return vehicles;
    }

    // Add a new vehicle
    public boolean add(Vehicle vehicle) throws SQLException {

        String sql = """
                INSERT INTO vehicles
                (user_id, plate_number, vehicle_type,
                 vehicle_brand, vehicle_color)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, vehicle.getUserId());
            statement.setString(2, vehicle.getPlateNumber());
            statement.setString(3, vehicle.getVehicleType());
            statement.setString(4, vehicle.getVehicleBrand());
            statement.setString(5, vehicle.getVehicleColor());

            return statement.executeUpdate() > 0;
        }
    }

    // Update vehicle information
    public boolean update(Vehicle vehicle) throws SQLException {

        String sql = """
                UPDATE vehicles
                SET user_id = ?,
                    plate_number = ?,
                    vehicle_type = ?,
                    vehicle_brand = ?,
                    vehicle_color = ?
                WHERE vehicle_id = ?
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, vehicle.getUserId());
            statement.setString(2, vehicle.getPlateNumber());
            statement.setString(3, vehicle.getVehicleType());
            statement.setString(4, vehicle.getVehicleBrand());
            statement.setString(5, vehicle.getVehicleColor());
            statement.setInt(6, vehicle.getVehicleId());

            return statement.executeUpdate() > 0;
        }
    }

    // Soft delete vehicle
    public boolean softDelete(int vehicleId) throws SQLException {

        String sql = """
                UPDATE vehicles
                SET is_deleted = TRUE
                WHERE vehicle_id = ?
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, vehicleId);

            return statement.executeUpdate() > 0;
        }
    }

    // Find active vehicles owned by a specific user
    public List<Vehicle> findByUserId(int userId) throws SQLException {

        List<Vehicle> vehicles = new ArrayList<>();

        String sql = """
                SELECT vehicle_id, user_id, plate_number,
                       vehicle_type, vehicle_brand, vehicle_color,
                       is_deleted
                FROM vehicles
                WHERE user_id = ?
                AND is_deleted = FALSE
                ORDER BY plate_number
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    vehicles.add(mapVehicle(result));
                }
            }
        }

        return vehicles;
    }
}