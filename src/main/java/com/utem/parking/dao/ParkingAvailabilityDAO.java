
package com.utem.parking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.utem.parking.config.DatabaseConnection;
import com.utem.parking.model.ParkingAvailability;

public class ParkingAvailabilityDAO {

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }

        return connection;
    }

    // Retrieve all active parking slots with their current availability
    public List<ParkingAvailability> findAll() throws SQLException {

        List<ParkingAvailability> availabilityList = new ArrayList<>();

        String sql = """
                SELECT
                    ps.slot_id,
                    pa.area_name,
                    ps.slot_code,
                    ps.slot_type,

                    CASE
                        WHEN ps.slot_status = 'OCCUPIED'
                            THEN 'OCCUPIED'

                        WHEN EXISTS (
                            SELECT 1
                            FROM reservations r
                            WHERE r.slot_id = ps.slot_id
                            AND r.is_deleted = FALSE
                            AND r.reservation_status IN
                                ('PENDING', 'CONFIRMED')
                            AND r.start_time <= CURRENT_TIMESTAMP
                            AND r.end_time > CURRENT_TIMESTAMP
                        )
                            THEN 'OCCUPIED'

                        ELSE 'AVAILABLE'
                    END AS current_status

                FROM parking_slots ps

                INNER JOIN parking_areas pa
                    ON ps.area_id = pa.area_id

                WHERE ps.is_deleted = FALSE
                AND pa.is_deleted = FALSE

                ORDER BY pa.area_name, ps.slot_code
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                ParkingAvailability availability =
                        new ParkingAvailability(
                                result.getInt("slot_id"),
                                result.getString("area_name"),
                                result.getString("slot_code"),
                                result.getString("slot_type"),
                                result.getString("current_status")
                        );

                availabilityList.add(availability);
            }
        }

        return availabilityList;
    }

    // Search by parking area, slot code, slot type or status
    public List<ParkingAvailability> search(String keyword)
            throws SQLException {

        List<ParkingAvailability> availabilityList = new ArrayList<>();

        String sql = """
                SELECT
                    ps.slot_id,
                    pa.area_name,
                    ps.slot_code,
                    ps.slot_type,

                    CASE
                        WHEN ps.slot_status = 'OCCUPIED'
                            THEN 'OCCUPIED'

                        WHEN EXISTS (
                            SELECT 1
                            FROM reservations r
                            WHERE r.slot_id = ps.slot_id
                            AND r.is_deleted = FALSE
                            AND r.reservation_status IN
                                ('PENDING', 'CONFIRMED')
                            AND r.start_time <= CURRENT_TIMESTAMP
                            AND r.end_time > CURRENT_TIMESTAMP
                        )
                            THEN 'OCCUPIED'

                        ELSE 'AVAILABLE'
                    END AS current_status

                FROM parking_slots ps

                INNER JOIN parking_areas pa
                    ON ps.area_id = pa.area_id

                WHERE ps.is_deleted = FALSE
                AND pa.is_deleted = FALSE

                AND (
                    pa.area_name LIKE ?
                    OR ps.slot_code LIKE ?
                    OR ps.slot_type LIKE ?
                    OR ps.slot_status LIKE ?
                )

                ORDER BY pa.area_name, ps.slot_code
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String value = "%" + keyword.trim() + "%";

            for (int i = 1; i <= 4; i++) {
                statement.setString(i, value);
            }

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    ParkingAvailability availability =
                            new ParkingAvailability(
                                    result.getInt("slot_id"),
                                    result.getString("area_name"),
                                    result.getString("slot_code"),
                                    result.getString("slot_type"),
                                    result.getString("current_status")
                            );

                    availabilityList.add(availability);
                }
            }
        }

        return availabilityList;
    }
}
