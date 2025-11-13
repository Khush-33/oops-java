package com.ipl.auction.model;

/**
 * Model class for a Player.
 * This is a core data object.
 * Note: 'implements Serializable' is no longer needed.
 */
public class Player {
    
    // --- ATTRIBUTES ---
    private final int id;
    private final String name;
    private final String country;
    private final PlayerRole role;
    private final double basePrice;
    private PlayerStatus status;

    // --- CONSTRUCTOR ---
    public Player(int id, String name, String country, PlayerRole role, double basePrice, PlayerStatus status) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.role = role;
        this.basePrice = basePrice;
        this.status = status;
    }

    // --- GETTERS ---
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }
    public PlayerRole getRole() { return role; }
    public double getBasePrice() { return basePrice; }
    public PlayerStatus getStatus() { return status; }

    // --- SETTER ---
    // This is used by the application logic to update the state.
    public void setStatus(PlayerStatus status) {
        this.status = status;
    }

    // --- OVERRIDE ---
    @Override
    public String toString() {
        return String.format("ID: %-3d | Name: %-20s | Role: %-12s | Country: %-15s | Base Price: ₹%,.0f | Status: %s",
                id, name, role, country, basePrice, status);
    }
}