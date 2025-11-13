package com.ipl.auction.service;

import com.ipl.auction.model.Team;
import com.ipl.auction.persistence.AuctionDAO;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * NEW CLASS (Service)
 * Handles the logic for generating a plain text (.txt) summary report
 * of the completed auction. Demonstrates Java File I/O.
 */
public class ReportGenerator {
    
    private final AuctionDAO auctionDAO;
    private static final String REPORT_FILE = "auction_summary.txt";

    public ReportGenerator(AuctionDAO auctionDAO) {
        this.auctionDAO = auctionDAO;
    }

    public void generateAuctionSummaryReport() throws IOException, SQLException {
        // Use try-with-resources to ensure the writer is closed automatically
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REPORT_FILE))) {
            
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            
            writer.write("========================================\n");
            writer.write(" IPL AUCTION SUMMARY REPORT\n");
            writer.write(" Generated on: " + timestamp + "\n");
            writer.write("========================================\n\n");

            // 1. Get Team Data
            List<Team> teams = auctionDAO.getAllTeams();
            
            writer.write("--- TEAM FINANCIAL SUMMARY ---\n");
            double totalSpent = 0;
            for (Team team : teams) {
                double remainingBudget = team.getBudget(); // This is the *current* remaining budget
                List<Map<String, Object>> squad = auctionDAO.getSquadDetails(team.getId());
                double spent = squad.stream().mapToDouble(p -> (Double) p.get("price")).sum();
                totalSpent += spent;
                
                writer.write(String.format("Team: %s\n", team.getName()));
                writer.write(String.format("  - Budget Remaining: ₹%,.0f\n", remainingBudget));
                writer.write(String.format("  - Total Spent:      ₹%,.0f\n", spent));
                writer.write(String.format("  - Players Bought:   %d\n", squad.size()));
                writer.write("\n");
            }
            
            writer.write(String.format("--- AUCTION TOTAL SPENT: ₹%,.0f ---\n\n", totalSpent));

            // 2. Get Sold Player List
            writer.write("--- SOLD PLAYER ROSTER ---\n");
            for (Team team : teams) {
                writer.write(String.format("\nTeam: [%s]\n", team.getName()));
                List<Map<String, Object>> squad = auctionDAO.getSquadDetails(team.getId());
                if (squad.isEmpty()) {
                    writer.write("  (No players bought)\n");
                } else {
                    for (Map<String, Object> player : squad) {
                        writer.write(String.format("  - %-25s (%-12s) | Price: ₹%,.0f\n", 
                            player.get("name"), 
                            player.get("role"), 
                            player.get("price")
                        ));
                    }
                }
            }

        } // The BufferedWriter is automatically closed here
    }
}