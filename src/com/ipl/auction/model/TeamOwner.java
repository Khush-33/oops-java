package com.ipl.auction.model;

import com.ipl.auction.persistence.AuctionDAO;
import com.ipl.auction.service.AuctionService;
import com.ipl.auction.service.PricePredictor;
import com.ipl.auction.service.ReportGenerator;
import com.ipl.auction.AuctionApp; // Import main app for static helpers

import java.util.Scanner;

/**
 * NEW CLASS (Concrete Subclass)
 * Represents a Team Owner. Inherits from User and has a limited menu.
 */
public class TeamOwner extends User {
    
    private final Team myTeam; // A TeamOwner is associated with one team

    public TeamOwner(int userId, String username, Team myTeam) {
        super(userId, username, "TeamOwner");
        this.myTeam = myTeam;
    }

    @Override
    public void displayMenu() {
        System.out.println("\n--- Team Owner Menu (" + myTeam.getName() + ") ---");
        System.out.println("1. View My Team's Budget & Squad");
        System.out.println("2. View All Teams");
        System.out.println("3. View Available Players");
        System.out.println("4. Calculate Player Performance Scores");
        System.out.println("5. Predict Player Price (AI Feature)");
        System.out.println("6. Log Out");
    }

    @Override
    public boolean handleMenuChoice(
        int choice, 
        Scanner scanner, 
        AuctionDAO auctionDAO, 
        AuctionService auctionService, 
        PricePredictor pricePredictor,
        ReportGenerator reportGenerator
    ) throws Exception {
        
        switch (choice) {
            case 1:
                // Reload myTeam object from DB to get the latest budget
                Team updatedTeam = auctionDAO.getTeamById(myTeam.getId());
                System.out.println(updatedTeam); // Shows budget
                AuctionApp.viewTeamSquad(scanner, auctionDAO, myTeam.getId()); // Shows squad
                break;
            case 2:
                AuctionApp.viewAllTeams(auctionDAO);
                break;
            case 3:
                AuctionApp.viewAvailablePlayers(auctionDAO);
                break;
            case 4:
                AuctionApp.calculatePerformanceScores(auctionDAO);
                break;
            case 5:
                AuctionApp.predictPlayerPrice(scanner, auctionDAO);
                break;
            case 6:
                return false; // Log out
            default:
                System.out.println("Invalid choice. Please try again.");
        }
        return true; // Continue
    }
}