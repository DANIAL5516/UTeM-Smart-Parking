
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.ParkingSlot;

public class ParkingSlotDAO {

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }

        return connection;
    }

    // Convert database record into ParkingSlot object
    private ParkingSlot mapParkingSlot(ResultSet result)
            throws SQLException {

        return new ParkingSlot(
                result.getInt("slot_id"),
                result.getInt("area_id"),
                result.getString("slot_code"),
                result.getString("slot_type"),
                result.getString("slot_status"),
                result.getBoolean("is_deleted")
        );
    }

    // View all active parking slots
    public List<ParkingSlot> findAll() throws SQLException {

        List<ParkingSlot> slots = new ArrayList<>();

        String sql = """
                SELECT slot_id, area_id, slot_code,
                       slot_type, slot_status, is_deleted
                FROM parking_slots
                WHERE is_deleted = FALSE
                ORDER BY area_id, slot_code
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                slots.add(mapParkingSlot(result));
            }
        }

        return slots;
    }

    // Search by slot code, slot type or status
    public List<ParkingSlot> search(String keyword)
            throws SQLException {

        List<ParkingSlot> slots = new ArrayList<>();

        String sql = """
                SELECT slot_id, area_id, slot_code,
                       slot_type, slot_status, is_deleted
                FROM parking_slots
                WHERE is_deleted = FALSE
                AND (
                    slot_code LIKE ?
                    OR slot_type LIKE ?
                    OR slot_status LIKE ?
                )
                ORDER BY area_id, slot_code
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String searchValue = "%" + keyword.trim() + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    slots.add(mapParkingSlot(result));
                }
            }
        }

        return slots;
    }

    // View available parking slots
    public List<ParkingSlot> findAvailable() throws SQLException {

        List<ParkingSlot> slots = new ArrayList<>();

        String sql = """
                SELECT slot_id, area_id, slot_code,
                       slot_type, slot_status, is_deleted
                FROM parking_slots
                WHERE slot_status = 'AVAILABLE'
                AND is_deleted = FALSE
                ORDER BY area_id, slot_code
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                slots.add(mapParkingSlot(result));
            }
        }

        return slots;
    }

    // Smart recommendation:
    // Check user category and overlapping reservations
    public List<ParkingSlot> findAvailableForRecommendation(
            String userCategory,
            java.time.LocalDateTime startTime,
            java.time.LocalDateTime endTime) throws SQLException {

        List<ParkingSlot> slots = new ArrayList<>();

        String sql = """
                SELECT ps.slot_id, ps.area_id, ps.slot_code,
                       ps.slot_type, ps.slot_status, ps.is_deleted
                FROM parking_slots ps
                INNER JOIN parking_areas pa
                    ON ps.area_id = pa.area_id
                WHERE ps.slot_status = 'AVAILABLE'
                AND ps.is_deleted = FALSE
                AND pa.is_deleted = FALSE
                AND UPPER(COALESCE(pa.user_category, 'ALL'))
                    IN ('ALL', UPPER(?))
                AND NOT EXISTS (
                    SELECT 1
                    FROM reservations r
                    WHERE r.slot_id = ps.slot_id
                    AND r.is_deleted = FALSE
                    AND r.reservation_status
                        IN ('PENDING', 'CONFIRMED')
                    AND r.start_time < ?
                    AND r.end_time > ?
                )
                ORDER BY ps.area_id, ps.slot_code
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userCategory.trim());

            statement.setTimestamp(
                    2, Timestamp.valueOf(endTime));

            statement.setTimestamp(
                    3, Timestamp.valueOf(startTime));

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    slots.add(mapParkingSlot(result));
                }
            }
        }

        return slots;
    }

    // Add a new parking slot
    public boolean add(ParkingSlot slot) throws SQLException {

        String sql = """
                INSERT INTO parking_slots
                (area_id, slot_code, slot_type, slot_status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, slot.getAreaId());
            statement.setString(2, slot.getSlotCode());
            statement.setString(3, slot.getSlotType());
            statement.setString(4, slot.getSlotStatus());

            return statement.executeUpdate() > 0;
        }
    }

    // Update parking slot information
    public boolean update(ParkingSlot slot) throws SQLException {

        String sql = """
                UPDATE parking_slots
                SET area_id = ?,
                    slot_code = ?,
                    slot_type = ?,
                    slot_status = ?
                WHERE slot_id = ?
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, slot.getAreaId());
            statement.setString(2, slot.getSlotCode());
            statement.setString(3, slot.getSlotType());
            statement.setString(4, slot.getSlotStatus());
            statement.setInt(5, slot.getSlotId());

            return statement.executeUpdate() > 0;
        }
    }

    // Soft delete parking slot
    public boolean softDelete(int slotId) throws SQLException {

        String sql = """
                UPDATE parking_slots
                SET is_deleted = TRUE
                WHERE slot_id = ?
                AND is_deleted = FALSE
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, slotId);

            return statement.executeUpdate() > 0;
        }
    }
}
