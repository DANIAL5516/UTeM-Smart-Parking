
package com.utem.parking.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import com.utem.parking.dao.ParkingSlotDAO;
import com.utem.parking.model.ParkingSlot;

public class ParkingRecommendationService {

    private final ParkingSlotDAO parkingSlotDAO;

    public ParkingRecommendationService() {
        this.parkingSlotDAO = new ParkingSlotDAO();
    }

    // Calculate recommendation score
    public int calculateScore(
            ParkingSlot slot,
            int preferredAreaId,
            String preferredSlotType) {

        int score = 0;

        if (slot.getAreaId() == preferredAreaId) {
            score += 60;
        }

        if (preferredSlotType != null
                && !preferredSlotType.isBlank()
                && slot.getSlotType() != null
                && slot.getSlotType().equalsIgnoreCase(
                        preferredSlotType.trim())) {
            score += 40;
        }

        return score;
    }

    // Existing recommendation method (kept for compatibility)
    public List<ParkingSlot> recommendSlots(
            int preferredAreaId,
            String preferredSlotType) throws SQLException {

        List<ParkingSlot> availableSlots =
                parkingSlotDAO.findAvailable();

        sortRecommendations(
                availableSlots,
                preferredAreaId,
                preferredSlotType);

        return availableSlots;
    }

    // Smart recommendation with user category and booking time
    public List<ParkingSlot> recommendSlots(
            String userCategory,
            int preferredAreaId,
            String preferredSlotType,
            LocalDateTime startTime,
            LocalDateTime endTime) throws SQLException {

        if (userCategory == null || userCategory.isBlank()) {
            throw new IllegalArgumentException(
                    "User category is required.");
        }

        if (startTime == null || endTime == null
                || !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Please provide a valid parking time.");
        }

        List<ParkingSlot> availableSlots =
                parkingSlotDAO.findAvailableForRecommendation(
                        userCategory,
                        startTime,
                        endTime);

        sortRecommendations(
                availableSlots,
                preferredAreaId,
                preferredSlotType);

        return availableSlots;
    }

    // Sort by score, highest first
    private void sortRecommendations(
            List<ParkingSlot> slots,
            int preferredAreaId,
            String preferredSlotType) {

        slots.sort(
                Comparator
                        .comparingInt((ParkingSlot slot) ->
                                calculateScore(
                                        slot,
                                        preferredAreaId,
                                        preferredSlotType))
                        .reversed()
                        .thenComparing(ParkingSlot::getSlotCode)
        );
    }

    // Get recommendation explanation
    public String getRecommendationReason(
            ParkingSlot slot,
            int preferredAreaId,
            String preferredSlotType) {

        boolean areaMatch =
                slot.getAreaId() == preferredAreaId;

        boolean typeMatch =
                preferredSlotType != null
                && !preferredSlotType.isBlank()
                && slot.getSlotType() != null
                && slot.getSlotType().equalsIgnoreCase(
                        preferredSlotType.trim());

        if (areaMatch && typeMatch) {
            return "Matches preferred area and parking type";
        }

        if (areaMatch) {
            return "Matches preferred parking area";
        }

        if (typeMatch) {
            return "Matches preferred parking type";
        }

        return "Other suitable available parking option";
    }
}
