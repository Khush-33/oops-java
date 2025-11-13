package com.ipl.auction.service;

import com.ipl.auction.exception.InsufficientFundsException;
import com.ipl.auction.exception.InvalidBidException;
import com.ipl.auction.model.Player;
import com.ipl.auction.model.PlayerStatus;
import com.ipl.auction.model.Team;
import com.ipl.auction.persistence.AuctionDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * UPDATED CLASS
 * Now uses AuctionDAO for persistence and throws custom exceptions.
 * No longer loads data, just performs auction logic.
 */
public class AuctionService {

    private final AuctionDAO auctionDAO;
    private final Scanner scanner;
    private static final int CURRENT_AUCTION_ID = 1; // Assuming a static Auction ID

    public AuctionService(AuctionDAO auctionDAO) {
        this.auctionDAO = auctionDAO;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts and conducts the entire auction.
     */
    public void startAuction() throws SQLException {
        System.out.println("\n=================================");
        System.out.println("   THE IPL AUCTION BEGINS!");
        System.out.println("=================================");

        // Get all data *from the database*
        List<Player> availablePlayers = auctionDAO.getAvailablePlayers();
        List<Team> teams = auctionDAO.getAllTeams();

        if (availablePlayers.isEmpty()) {
            System.out.println("No players are available for auction. The auction will not start.");
            return;
        }

        for (Player player : availablePlayers) {
            // Conduct bidding for one player
            conductBiddingCycle(player, teams);
        }

        System.out.println("\n=================================");
        System.out.println("   THE IPL AUCTION HAS ENDED!");
        System.out.println("=================================");
    }

    /**
     * Manages the bidding loop for a single player.
     */
    private void conductBiddingCycle(Player player, List<Team> teams) throws SQLException {
        System.out.println("\n---------------------------------------------------------");
        System.out.println("Bidding starts for: " + player.getName() + " (" + player.getRole() + ")");
        System.out.println("Base Price: ₹" + String.format("%,.0f", player.getBasePrice()));
        System.out.println("---------------------------------------------------------");

        double currentBid = 0;
        Team highestBidder = null;
        boolean biddingActive = true;

        while (biddingActive) {
            System.out.println("\nEnter bid as 'TeamID Amount' (e.g., '1 5000000').");
            System.out.println("Type 'pass' to end bidding for this player.");
            System.out.print("Enter your bid > ");
            String input = scanner.nextLine();

            if ("pass".equalsIgnoreCase(input)) {
                biddingActive = false;
                continue; // Exit the loop
            }

            try {
                // --- Parse and Validate Input ---
                String[] parts = input.split(" ");
                if (parts.length != 2) {
                    throw new InvalidBidException("Invalid input. Please enter in the format 'TeamID Amount'.");
                }
                
                int teamId = Integer.parseInt(parts[0]);
                double bidAmount = Double.parseDouble(parts[1]);

                // Find the team object from the list
                Team biddingTeam = teams.stream()
                        .filter(t -> t.getId() == teamId)
                        .findFirst()
                        .orElseThrow(() -> new InvalidBidException("Error: Team ID " + teamId + " not found."));

                // --- Business Logic Validation ---
                // We fetch the *latest* budget for the team before validating
                double currentBudget = auctionDAO.getTeamById(teamId).getBudget();
                
                validateBid(player, biddingTeam, bidAmount, currentBid, currentBudget);

                // --- If bid is valid ---
                currentBid = bidAmount;
                highestBidder = biddingTeam;
                
                // Log the valid bid to the database
                // The 'sp_PlaceBid' procedure will do its own final validation
                auctionDAO.logBid(CURRENT_AUCTION_ID, player.getId(), teamId, bidAmount);
                System.out.println("New highest bid: ₹" + String.format("%,.0f", currentBid) + " by " + highestBidder.getName());

            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid number format. " + e.getMessage());
            } catch (InvalidBidException | InsufficientFundsException e) {
                // Catch our custom exceptions and show a friendly message
                System.out.println(e.getMessage());
            } catch (SQLException e) {
                // Catch SQL errors (e.g., from the 'sp_PlaceBid' trigger)
                System.err.println("Database Error: " + e.getMessage());
            }
            catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        }

        // --- Conclude the Bidding ---
        if (highestBidder != null) {
            // The 'after_bid_insert_finalize_sale' trigger handles the sale.
            // We just announce it.
            System.out.println(player.getName() + " is SOLD to " + highestBidder.getName() + " for ₹" + String.format("%,.0f", currentBid) + "!");
            
            // Update the team's budget in our local list to keep it in sync for the *next* player
            Team updatedTeam = auctionDAO.getTeamById(highestBidder.getId());
            highestBidder.setBudget(updatedTeam.getBudget());
            player.setStatus(PlayerStatus.SOLD);

        } else {
            // Set player as unsold
            try {
                auctionDAO.setPlayerUnsold(player.getId());
                System.out.println(player.getName() + " remains UNSOLD.");
                player.setStatus(PlayerStatus.UNSOLD);
            } catch (SQLException e) {
                System.err.println("CRITICAL: Failed to update player status to UNSOLD. " + e.getMessage());
            }
        }
    }

    /**
     * Helper method to validate a new bid against business rules.
     * Throws custom exceptions if a rule is violated.
     */
    private void validateBid(Player player, Team team, double bidAmount, double currentBid, double teamBudget) 
            throws InvalidBidException, InsufficientFundsException, SQLException {
        
        // Rule 1: Bid must be higher than current bid (if one exists)
        if (currentBid > 0 && bidAmount <= currentBid) {
            throw new InvalidBidException("Error: Bid must be higher than the current bid of ₹" + String.format("%,.0f", currentBid));
        }

        // Rule 2: Bid must be at least the base price
        if (bidAmount < player.getBasePrice()) {
            throw new InvalidBidException("Error: Bid must be at least the base price of ₹" + String.format("%,.0f", player.getBasePrice()));
        }

        // Rule 3: Team must have the budget
        if (bidAmount > teamBudget) {
            throw new InsufficientFundsException("Error: " + team.getName() + " does not have sufficient funds. (Budget: ₹" 
                    + String.format("%,.0f", teamBudget) + ")");
        }
    }
}