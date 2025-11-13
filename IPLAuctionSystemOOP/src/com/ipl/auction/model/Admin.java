package com.ipl.auction.model;

import com.ipl.auction.persistence.AuctionDAO;
import com.ipl.auction.service.AuctionService;
import com.ipl.auction.service.PricePredictor;
import com.ipl.auction.service.ReportGenerator;
import com.ipl.auction.AuctionApp; // Import main app for static helpers

import java.util.Scanner;

/**
 * NEW CLASS (Concrete Subclass)
 * Represents an Admin user. Inherits from User and provides
 * its own menu and capabilities.
 */
public class Admin extends User {
    
    public Admin(int userId, String username) {
        super(userId, username, "Admin");
    }

    @Override
    public void displayMenu() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1. View All Teams");
        System.out.println("2. View Available Players");
        System.out.println("3. View Squad of a Specific Team");
        System.out.println("4. Start Auction");
        System.out.println("5. Predict Player Price (AI Feature)");
        System.out.println("6. Calculate Player Performance Scores (Polymorphism Demo)");
        System.out.println("7. Generate Auction Summary Report (.txt)");
        System.out.println("8. Reset Auction Data (WARNING)");
        System.out.println("9. Log Out");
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
                AuctionApp.viewAllTeams(auctionDAO);
                break;
            case 2:
                AuctionApp.viewAvailablePlayers(auctionDAO);
                break;
            case 3:
                AuctionApp.viewTeamSquad(scanner, auctionDAO);
                break;
            case 4:
                AuctionApp.startAuction(auctionService);
                break;
            case 5:
                AuctionApp.predictPlayerPrice(scanner, auctionDAO);
                break;
            case 6:
                AuctionApp.calculatePerformanceScores(auctionDAO);
                break;
            case 7:
                reportGenerator.generateAuctionSummaryReport();
                System.out.println("... Auction summary report generated as 'auction_summary.txt' ...");
                break;
            case 8:
                System.out.print("Are you sure you want to reset all auction data? This is irreversible. [yes/no]: ");
                String confirm = scanner.nextLine();
                if ("yes".equalsIgnoreCase(confirm)) {
                    auctionDAO.resetAuctionState();
                    System.out.println("... Auction state has been reset in the database ...");
                } else {
                    System.out.println("... Reset cancelled ...");
                }
                break;
            case 9:
                return false; // Tells the main loop to log out
            default:
                System.out.println("Invalid choice. Please try again.");
        }
        return true; // Tells the main loop to continue
    }
}