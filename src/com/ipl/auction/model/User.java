package com.ipl.auction.model;

import com.ipl.auction.persistence.AuctionDAO;
import com.ipl.auction.service.AuctionService;
import com.ipl.auction.service.PricePredictor;
import com.ipl.auction.service.ReportGenerator;

import java.util.Scanner;

/**
 * NEW CLASS (Abstract Base Class for Inheritance)
 * Defines the common properties and behaviors for all user types.
 */
public abstract class User {
    
    protected final int userId;
    protected final String username;
    protected final String role;

    public User(int userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    // --- Getters ---
    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    // --- Abstract Methods (for Polymorphism) ---
    
    /**
     * Prints the menu specific to this user's role.
     */
    public abstract void displayMenu();

    /**
     * Processes the user's menu choice for this role.
     * @return true if the app should continue, false if the user wants to log out.
     */
    public abstract boolean handleMenuChoice(
        int choice, 
        Scanner scanner, 
        AuctionDAO auctionDAO, 
        AuctionService auctionService, 
        PricePredictor pricePredictor,
        ReportGenerator reportGenerator
    ) throws Exception; // Can throw exceptions from services
}