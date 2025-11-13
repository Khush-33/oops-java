package com.ipl.auction.service;

import com.ipl.auction.model.Player;
import com.ipl.auction.model.PlayerStats;

/**
 * (NEW FILE - The "AI" engine)
 * This service uses a rules-based model to predict a player's future base price.
 * It demonstrates Abstraction and the Single Responsibility Principle.
 */
public class PricePredictor {
    private static final double BASE_VALUE = 5000000; // A flat value for any player.
    private static final double INTERNATIONAL_PLAYER_BONUS = 1.2; // 20% bonus for non-Indian players.
    private static final double PERFORMANCE_SCALING_FACTOR = 5000; // Scales the performance score to a monetary value.

    /**
     * Predicts the next season's base price for a player based on their performance stats.
     * @param player The Player object.
     * @param stats The PlayerStats object (can be BattingStats or BowlingStats).
     * @return A predicted base price, rounded to the nearest 5 Lakh.
     */
    public double predictBasePrice(Player player, PlayerStats stats) {
        // If a player has no performance data, we return their original base price.
        if (stats == null) {
            return player.getBasePrice();
        }

        // 1. Get the performance score using POLYMORPHISM.
        // We call the exact same method, but it will execute the BattingStats or
        // BowlingStats version depending on the object's actual type.
        double performanceScore = stats.calculatePerformanceScore();
        
        // 2. Get a multiplier based on the player's primary role.
        double roleMultiplier = getRoleMultiplier(player);

        // 3. Calculate the predicted price using our formula.
        double predictedPrice = BASE_VALUE + (performanceScore * PERFORMANCE_SCALING_FACTOR * roleMultiplier);

        // 4. Apply a bonus if the player is not from India.
        if (!player.getCountry().equalsIgnoreCase("India")) {
            predictedPrice *= INTERNATIONAL_PLAYER_BONUS;
        }
        
        // 5. Round the final price to the nearest 500,000 (5 Lakh) for a realistic auction value.
        return Math.round(predictedPrice / 500000.0) * 500000.0;
    }

    /**
     * A helper method to assign a weight to different player roles.
     * All-rounders are considered the most valuable.
     */
    private double getRoleMultiplier(Player player) {
        switch (player.getRole()) {
            case ALL_ROUNDER: return 1.5;
            case WICKETKEEPER:
            case BATSMAN: return 1.2;
            case BOWLER: return 1.1;
            default: return 1.0;
        }
    }
}