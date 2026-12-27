
package com.utem.parking;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.model.ParkingSlot;
import com.utem.parking.service.ParkingRecommendationService;

public class ParkingRecommendationTest {

    public static void main(String[] args) {

        ParkingRecommendationService recommendationService =
                new ParkingRecommendationService();

        try {

            System.out.println("====================================");
            System.out.println("       UTEM SMART PARKING");
            System.out.println("    INTELLIGENT RECOMMENDATION");
            System.out.println("====================================");

            // User preferences
            int preferredAreaId = 1;
            String preferredSlotType = "NORMAL";

            System.out.println("\nUSER PREFERENCES");
            System.out.println("Preferred Area ID: " + preferredAreaId);
            System.out.println("Preferred Slot Type: " + preferredSlotType);

            // Get recommendations
            List<ParkingSlot> recommendations =
                    recommendationService.recommendSlots(
                            preferredAreaId,
                            preferredSlotType);

            System.out.println("\nRECOMMENDED PARKING SLOTS");
            System.out.println("------------------------------------");

            int rank = 1;

            for (ParkingSlot slot : recommendations) {

                int score =
                        recommendationService.calculateScore(
                                slot,
                                preferredAreaId,
                                preferredSlotType);

                String reason =
                        recommendationService.getRecommendationReason(
                                slot,
                                preferredAreaId,
                                preferredSlotType);

                System.out.println(
                        "Rank: " + rank +
                        " | Slot: " + slot.getSlotCode() +
                        " | Area: " + slot.getAreaId() +
                        " | Type: " + slot.getSlotType() +
                        " | Score: " + score + "/100"
                );

                System.out.println("Reason: " + reason);
                System.out.println("------------------------------------");

                rank++;
            }

            System.out.println("\nTotal recommendations: "
                    + recommendations.size());

            System.out.println("\nRECOMMENDATION TEST COMPLETED!");

        } catch (SQLException e) {

            System.out.println("RECOMMENDATION TEST FAILED!");
            e.printStackTrace();
        }
    }
}
