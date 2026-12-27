package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.ParkingArea;

public class ParkingAreaDAO {

    private Connection getConnection() throws SQLException {
        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }

        return connection;
    }

    public List<ParkingArea> findAll() throws SQLException {

        List<ParkingArea> areas = new ArrayList<>();

        String sql = """
                SELECT area_id, area_name, location_description,
                       user_category, is_deleted
                FROM parking_areas
                WHERE is_deleted = FALSE
                ORDER BY area_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                areas.add(mapArea(result));
            }
        }

        return areas;
    }

    public List<ParkingArea> search(String keyword)
            throws SQLException {

        List<ParkingArea> areas = new ArrayList<>();

        String sql = """
                SELECT area_id, area_name, location_description,
                       user_category, is_deleted
                FROM parking_areas
                WHERE is_deleted = FALSE
                AND (area_name LIKE ?
                     OR location_description LIKE ?
                     OR user_category LIKE ?)
                ORDER BY area_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String searchValue = "%" + keyword + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    areas.add(mapArea(result));
                }
            }
        }

        return areas;
    }

    public boolean add(ParkingArea area) throws SQLException {

        String sql = """
                INSERT INTO parking_areas
                (area_name, location_description, user_category,
                 is_deleted)
                VALUES (?, ?, ?, FALSE)
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, area.getAreaName());
            statement.setString(2, area.getLocationDescription());
            statement.setString(3, area.getUserCategory());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean update(ParkingArea area) throws SQLException {

        String sql = """
                UPDATE parking_areas
                SET area_name = ?,
                    location_description = ?,
                    user_category = ?
                WHERE area_id = ?
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, area.getAreaName());
            statement.setString(2, area.getLocationDescription());
            statement.setString(3, area.getUserCategory());
            statement.setInt(4, area.getAreaId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean softDelete(int areaId) throws SQLException {

        String sql = """
                UPDATE parking_areas
                SET is_deleted = TRUE
                WHERE area_id = ?
                AND is_deleted = FALSE
                AND NOT EXISTS (
                    SELECT 1
                    FROM parking_slots
                    WHERE parking_slots.area_id = parking_areas.area_id
                    AND parking_slots.is_deleted = FALSE
                )
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, areaId);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "This area cannot be deleted because it either "
                        + "does not exist or still contains active parking slots."
                );
            }

            return true;
        }
    }

    private ParkingArea mapArea(ResultSet result)
            throws SQLException {

        ParkingArea area = new ParkingArea();

        area.setAreaId(result.getInt("area_id"));
        area.setAreaName(result.getString("area_name"));
        area.setLocationDescription(
                result.getString("location_description"));
        area.setUserCategory(result.getString("user_category"));
        area.setDeleted(result.getBoolean("is_deleted"));

        return area;
    }
}