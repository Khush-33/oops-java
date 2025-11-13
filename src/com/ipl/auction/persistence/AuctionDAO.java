package com.ipl.auction.persistence;

// Add the import statement for ConfigLoader
import com.ipl.auction.util.ConfigLoader; 
import com.ipl.auction.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UPDATED CLASS
 * This is the single source of truth for all database operations.
 * It now includes methods for authentication and fetching all data.
 */
public class AuctionDAO {

    private DatabaseUtil dbUtil;

    public AuctionDAO() {
        this.dbUtil = new DatabaseUtil();
    }

    /**
     * Finds a user by their username. Used by AuthService.
     */
    public Map<String, Object> findUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM User_Accounts WHERE Username = ?";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> user = new HashMap<>();
                    user.put("userId", rs.getInt("User_ID"));
                    user.put("username", rs.getString("Username"));
                    user.put("passwordHash", rs.getString("Password_Hash"));
                    user.put("role", rs.getString("Role"));
                    user.put("teamId", rs.getObject("Team_ID")); // Can be null
                    return user;
                }
            }
        }
        return null; // User not found
    }

    /**
     * Fetches all teams from the database.
     */
    public List<Team> getAllTeams() throws SQLException {
        List<Team> teams = new ArrayList<>();
        // Use the simplified View to get correct, real-time budget
        String sql = "SELECT * FROM TeamBudgetSummary";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                teams.add(new Team(
                        rs.getInt("Team_ID"),
                        rs.getString("Team_Name"),
                        rs.getDouble("Budget_Remaining")
                ));
            }
        }
        return teams;
    }
    
    /**
     * Fetches a single team by its ID.
     */
    public Team getTeamById(int teamId) throws SQLException {
        String sql = "SELECT * FROM TeamBudgetSummary WHERE Team_ID = ?";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, teamId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Team(
                        rs.getInt("Team_ID"),
                        rs.getString("Team_Name"),
                        rs.getDouble("Budget_Remaining")
                    );
                }
            }
        }
        return null; // Team not found
    }

    /**
     * Fetches all players with the status 'Available'.
     */
    public List<Player> getAvailablePlayers() throws SQLException {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT * FROM Players WHERE Status = 'Available'";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                players.add(new Player(
                        rs.getInt("Player_ID"),
                        rs.getString("Name"),
                        rs.getString("Country"),
                        PlayerRole.valueOf(rs.getString("Role").toUpperCase().replace("-", "_")),
                        rs.getDouble("Base_Price"),
                        PlayerStatus.valueOf(rs.getString("Status").toUpperCase())
                ));
            }
        }
        return players;
    }

    /**
     * Fetches a single player by their ID.
     */
     public Player getPlayerById(int playerId) throws SQLException {
        String sql = "SELECT * FROM Players WHERE Player_ID = ?";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, playerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Player(
                        rs.getInt("Player_ID"),
                        rs.getString("Name"),
                        rs.getString("Country"),
                        PlayerRole.valueOf(rs.getString("Role").toUpperCase().replace("-", "_")),
                        rs.getDouble("Base_Price"),
                        PlayerStatus.valueOf(rs.getString("Status").toUpperCase())
                    );
                }
            }
        }
        return null;
    }

    /**
     * Fetches all player stats and creates the correct (Batting/Bowling) stats object.
     */
    public Map<Integer, PlayerStats> getAllPlayerStats() throws SQLException {
        Map<Integer, PlayerStats> statsMap = new HashMap<>();
        // Query the correct view
        String sql = "SELECT * FROM PlayerPerformanceSummary";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int playerId = rs.getInt("Player_ID");
                String role = rs.getString("Role");
                int matches = rs.getInt("Matches_Played");

                PlayerStats stats = null;
                // Use the player's role to decide which object to create
                if ("BOWLER".equalsIgnoreCase(role)) {
                    stats = new BowlingStats(
                            playerId, matches,
                            rs.getInt("Wickets"),
                            rs.getDouble("Economy")
                    );
                } else {
                    // Batsman, All-rounder, Wicketkeeper all use BattingStats
                    stats = new BattingStats(
                            playerId, matches,
                            rs.getInt("Runs"),
                            rs.getDouble("Strike_Rate")
                    );
                }
                statsMap.put(playerId, stats);
            }
        }
        return statsMap;
    }

    /**
     * Calls the GetTeamSquad stored procedure to get a team's roster.
     */
    public List<Map<String, Object>> getSquadDetails(int teamId) throws SQLException {
        List<Map<String, Object>> squad = new ArrayList<>();
        String sql = "CALL GetTeamSquad(?)";
        try (Connection conn = dbUtil.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, teamId);
            try (ResultSet rs = cstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> player = new HashMap<>();
                    player.put("name", rs.getString("Player_Name"));
                    player.put("role", rs.getString("Role"));
                    player.put("price", rs.getDouble("Price"));
                    squad.add(player);
                }
            }
        }
        return squad;
    }

    /**
     * Calls the sp_PlaceBid stored procedure to safely log a bid.
     */
    public void logBid(int auctionId, int playerId, int teamId, double amount) throws SQLException {
        String sql = "CALL sp_PlaceBid(?, ?, ?, ?)";
        try (Connection conn = dbUtil.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, auctionId);
            cstmt.setInt(2, playerId);
            cstmt.setInt(3, teamId);
            cstmt.setDouble(4, amount);
            cstmt.execute();
        }
    }

    /**
     * Manually sets a player to Unsold if no bids were placed.
     */
    public void setPlayerUnsold(int playerId) throws SQLException {
        String sql = "UPDATE Players SET Status = 'Unsold' WHERE Player_ID = ?";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, playerId);
            pstmt.executeUpdate();
        }
    }

    /**
     * Resets the auction by calling the sp_ResetAllTeamBudgets procedure.
     */
    public void resetAuctionState() throws SQLException {
        try (Connection conn = dbUtil.getConnection();
             CallableStatement cstmt = conn.prepareCall("CALL sp_ResetAllTeamBudgets(?)")) {
            
            // This line will now work because ConfigLoader is imported
            cstmt.setDouble(1, Double.parseDouble(ConfigLoader.getProperty("default.budget")));
            cstmt.execute();
        }
    }
}