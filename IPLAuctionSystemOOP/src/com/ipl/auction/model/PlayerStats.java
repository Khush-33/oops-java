package com.ipl.auction.model;

/**
 * Abstract base class for Player Statistics.
 * This demonstrates Inheritance.
 * Note: 'implements Serializable' is no longer needed.
 */
public abstract class PlayerStats {
    private final int playerId;
    private final int matchesPlayed;

    public PlayerStats(int playerId, int matchesPlayed) {
        this.playerId = playerId;
        this.matchesPlayed = matchesPlayed;
    }

    // --- GETTERS ---
    public int getPlayerId() { return playerId; }
    public int getMatchesPlayed() { return matchesPlayed; }

    /**
     * Abstract method to calculate a performance score.
     * Each subclass must provide its own implementation (Polymorphism).
     * @return A calculated performance score.
     */
    public abstract double calculatePerformanceScore();
}