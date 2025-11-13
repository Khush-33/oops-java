package com.ipl.auction.model;

/**
 * Model class for a Team.
 * Note: This class now primarily holds the data loaded from the DB.
 * The 'addPlayer' logic is now handled by the DAO and database triggers.
 */
public class Team {

    // --- ATTRIBUTES ---
    private final int id;
    private final String name;
    private double budget;
    
    // The 'players' list has been removed as it is no longer used.
    // The database (via AuctionDAO) is now the source of truth for squad data.

    // --- CONSTRUCTOR ---
    public Team(int id, String name, double budget) {
        this.id = id;
        this.name = name;
        this.budget = budget;
        // The 'this.players = new ArrayList<>()' line has been removed.
    }

    // --- GETTERS ---
    public int getId() { return id; }
    public String getName() { return name; }
    public double getBudget() { return budget; }

    // --- SETTER ---
    // This allows the AuctionService to update the budget in memory
    // after a purchase, to match the database state.
    public void setBudget(double budget) {
        this.budget = budget;
    }

    // --- OVERRIDE ---
    @Override
    public String toString() {
        return String.format("ID: %-3d | Team: %-25s | Budget Remaining: ₹%,.0f",
                id, name, budget);
    }
}