package com.ipl.auction.model;

/**
 * Specialized stats class for Batsmen.
 * This demonstrates Inheritance.
 */
public class BattingStats extends PlayerStats {
    
    private final int runsScored;
    private final double strikeRate;

    public BattingStats(int playerId, int matchesPlayed, int runsScored, double strikeRate) {
        super(playerId, matchesPlayed); // Call the parent constructor
        this.runsScored = runsScored;
        this.strikeRate = strikeRate;
    }

    // --- GETTERS ---
    public int getRunsScored() { return runsScored; }
    public double getStrikeRate() { return strikeRate; }

    /**
     * Polymorphic implementation for a Batsman.
     * Calculates score based on runs and strike rate.
     */
    @Override
    public double calculatePerformanceScore() {
        // A simple weighted formula
        return (this.runsScored * 1.0) + (this.strikeRate * 10);
    }
}