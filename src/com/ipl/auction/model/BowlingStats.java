package com.ipl.auction.model;

/**
 * Specialized stats class for Bowlers.
 * This demonstrates Inheritance.
 */
public class BowlingStats extends PlayerStats {
    
    private final int wicketsTaken;
    private final double economy;

    public BowlingStats(int playerId, int matchesPlayed, int wicketsTaken, double economy) {
        super(playerId, matchesPlayed); // Call the parent constructor
        this.wicketsTaken = wicketsTaken;
        this.economy = economy;
    }

    // --- GETTERS ---
    public int getWicketsTaken() { return wicketsTaken; }
    public double getEconomy() { return economy; }

    /**
     * Polymorphic implementation for a Bowler.
     * Calculates score based on wickets and economy.
     */
    @Override
    public double calculatePerformanceScore() {
        // A simple weighted formula (low economy is good)
        return (this.wicketsTaken * 25.0) - (this.economy * 5.0);
    }
}