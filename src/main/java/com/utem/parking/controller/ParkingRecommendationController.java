
package com.utem.parking.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.utem.parking.model.ParkingSlot;
import com.utem.parking.model.User;
import com.utem.parking.service.ParkingRecommendationService;

public class ParkingRecommendationController {

    private final ParkingRecommendationService recommendationService;

    public ParkingRecommendationController() {
        recommendationService = new ParkingRecommendationService();
    }

    public List<ParkingSlot> getRecommendations(
            User user,
            int preferredAreaId,
            String preferredSlotType,
            LocalDateTime startTime,
            LocalDateTime endTime) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User information is missing.");
        }

        String role = user.getRole();

        if (role == null ||
                (!role.equalsIgnoreCase("STUDENT")
                && !role.equalsIgnoreCase("STAFF"))) {
            throw new IllegalArgumentException(
                    "Only Student and Staff can use this feature.");
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Please enter the parking date and time.");
        }

        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Start time must be in the future.");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be later than start time.");
        }

        return recommendationService.recommendSlots(
                role.toUpperCase(),
                preferredAreaId,
                preferredSlotType,
                startTime,
                endTime);
    }

    public int calculateScore(
            ParkingSlot slot,
            int preferredAreaId,
            String preferredSlotType) {

        return recommendationService.calculateScore(
                slot, preferredAreaId, preferredSlotType);
    }

    public String getRecommendationReason(
            ParkingSlot slot,
            int preferredAreaId,
            String preferredSlotType) {

        return recommendationService.getRecommendationReason(
                slot, preferredAreaId, preferredSlotType);
    }
}
