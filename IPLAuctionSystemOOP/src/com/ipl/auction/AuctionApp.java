package com.ipl.auction;

import com.ipl.auction.exception.AuctionException;
import com.ipl.auction.model.*;
import com.ipl.auction.persistence.AuctionDAO;
import com.ipl.auction.service.AuctionService;
import com.ipl.auction.service.AuthService;
import com.ipl.auction.service.PricePredictor;
import com.ipl.auction.service.ReportGenerator;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * FINAL, UPDATED Main Application Class.
 * This version includes:
 * 1. A new login system.
 * 2. Role-based menus for Admin and TeamOwner (Polymorphism).
 * 3. Integration of all new services (Auth, Report, Config).
 * 4. Improved error handling using custom exceptions.
 */
public class AuctionApp {

    // --- Services ---
    private static AuctionDAO auctionDAO;
    private static AuthService authService;
    private static AuctionService auctionService;
    private static PricePredictor pricePredictor;
    private static ReportGenerator reportGenerator;
    
    // --- Data (pre-loaded) ---
    private static Map<Integer, PlayerStats> statsMap;

    public static void main(String[] args) {
        // --- 1. Initialization ---
        try {
            auctionDAO = new AuctionDAO();
            authService = new AuthService(auctionDAO);
            auctionService = new AuctionService(auctionDAO);
            pricePredictor = new PricePredictor();
            reportGenerator = new ReportGenerator(auctionDAO);
            
            // Load stats map once at the start
            statsMap = auctionDAO.getAllPlayerStats();

        } catch (Exception e) {
            System.err.println("CRITICAL STARTUP FAILED: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("=========================================");
        System.out.println(" Welcome to the IPL Auction Management System");
        System.out.println("=========================================");
        
        // --- 2. Login Loop ---
        User currentUser = null;
        while (currentUser == null) {
            currentUser = showLoginScreen(scanner);
        }
        
        // --- 3. Main Application Loop ---
        System.out.println("\nLogin successful! Welcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ").");
        
        boolean keepRunning = true;
        while (keepRunning) {
            try {
                // --- POLYMORPHISM IN ACTION ---
                // The correct menu (Admin or TeamOwner) is displayed
                // based on the object's actual type.
                currentUser.displayMenu();
                
                System.out.print("Please enter your choice: ");
                int choice = parseUserChoice(scanner);
                
                // The correct menu handler is called.
                keepRunning = currentUser.handleMenuChoice(
                    choice, scanner, auctionDAO, 
                    auctionService, pricePredictor, reportGenerator
                );
                
            } catch (AuctionException e) {
                // Handle our custom, friendly exceptions
                System.err.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.err.println("A database error occurred: " + e.getMessage());
            } catch (IOException e) {
                System.err.println("A file error occurred (e.g., report generation failed): " + e.getMessage());
            } catch (Exception e) {
                System.err.println("An unexpected error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("You have been logged out. Thank you!");
        scanner.close();
    }
    
    /**
     * Handles the login process.
     */
    private static User showLoginScreen(Scanner scanner) {
        try {
            System.out.print("\nUsername: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine(); // In a real app, you'd use char[]
            
            return authService.login(username, password);
            
        } catch (AuctionException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    /**
     * A safe way to read an integer choice from the user.
     */
    private static int parseUserChoice(Scanner scanner) {
        try {
            String input = scanner.nextLine();
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // Invalid choice, will trigger default in switch
        }
    }

    // =================================================================
    // STATIC HELPER METHODS (Called by Admin/TeamOwner classes)
    // =================================================================

    public static void viewAllTeams(AuctionDAO dao) throws SQLException {
        List<Team> teams = dao.getAllTeams();
        System.out.println("\n--- All Teams (Current Budget) ---");
        for (Team team : teams) {
            System.out.println(team);
        }
    }

    public static void viewAvailablePlayers(AuctionDAO dao) throws SQLException {
        List<Player> players = dao.getAvailablePlayers();
        System.out.println("\n--- Available Players for Auction ---");
        for (Player player : players) {
            System.out.println(player);
        }
    }

    public static void viewTeamSquad(Scanner scanner, AuctionDAO dao) throws SQLException {
        System.out.print("Enter Team ID to view squad: ");
        int teamId = parseUserChoice(scanner);
        viewTeamSquad(scanner, dao, teamId);
    }
    
    // Overloaded method for TeamOwner to view their own squad
    public static void viewTeamSquad(Scanner scanner, AuctionDAO dao, int teamId) throws SQLException {
        if (teamId <= 0) {
            System.out.println("Invalid Team ID.");
            return;
        }
        
        List<Map<String, Object>> squad = dao.getSquadDetails(teamId);
        System.out.println("\n--- Squad Details ---");
        if (squad.isEmpty()) {
            System.out.println("This team has no players.");
            return;
        }
        for (Map<String, Object> player : squad) {
            System.out.println(String.format("  - %-25s (%-12s) | Price: ₹%,.0f",
                    player.get("name"),
                    player.get("role"),
                    player.get("price")));
        }
        System.out.println("---------------------");
    }

    public static void startAuction(AuctionService service) throws SQLException {
        service.startAuction();
    }

    public static void predictPlayerPrice(Scanner scanner, AuctionDAO dao) throws SQLException {
        System.out.print("Enter Player ID to predict price: ");
        int playerId = parseUserChoice(scanner);
        if (playerId <= 0) {
            System.out.println("Invalid Player ID.");
            return;
        }

        Player player = dao.getPlayerById(playerId);
        PlayerStats stats = statsMap.get(playerId); // Get pre-loaded stats

        if (player == null || stats == null) {
            System.out.println("Player or Player Stats not found for ID: " + playerId);
            return;
        }
        
        double predictedPrice = pricePredictor.predictBasePrice(player, stats);
        
        System.out.println("\n--- AI Price Prediction for " + player.getName() + " ---");
        System.out.println("Original Base Price: ₹" + String.format("%,.0f", player.getBasePrice()));
        System.out.println("AI Predicted Price:  ₹" + String.format("%,.0f", predictedPrice));
    }

    public static void calculatePerformanceScores(AuctionDAO dao) {
        System.out.println("\n--- Player Performance Scores (Demonstrating Polymorphism) ---");
        try {
            // We can re-load players here or use a pre-loaded list
            List<Player> allPlayers = dao.getAvailablePlayers(); // Or a new DAO method
            
            for (Player player : allPlayers) {
                PlayerStats stats = statsMap.get(player.getId());
                if (stats != null) {
                    // This one line calls DIFFERENT methods based on the object's type
                    double score = stats.calculatePerformanceScore();
                    System.out.println(String.format("Player: %-20s | Role: %-12s | Performance Score: %.2f",
                            player.getName(), player.getRole(), score));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching data for performance scores: " + e.getMessage());
        }
    }
}