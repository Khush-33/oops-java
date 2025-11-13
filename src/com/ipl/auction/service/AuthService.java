package com.ipl.auction.service;

import com.ipl.auction.exception.AuctionException;
import com.ipl.auction.model.Admin;
import com.ipl.auction.model.Team;
import com.ipl.auction.model.TeamOwner;
import com.ipl.auction.model.User;
import com.ipl.auction.persistence.AuctionDAO;

import java.sql.SQLException;
import java.util.Map;

/**
 * NEW CLASS (Service)
 * Handles all business logic related to authentication.
 */
public class AuthService {
    
    private final AuctionDAO auctionDAO;

    public AuthService(AuctionDAO auctionDAO) {
        this.auctionDAO = auctionDAO;
    }

    /**
     * Authenticates a user and returns the correct (Admin or TeamOwner) User object.
     * This demonstrates polymorphism, as it returns a different subclass of User
     * based on the database role.
     */
    public User login(String username, String password) throws AuctionException {
        try {
            Map<String, Object> userData = auctionDAO.findUserByUsername(username);
            
            if (userData == null) {
                throw new AuctionException("Login failed: User '" + username + "' not found.");
            }
            
            // NOTE: In a real app, use a hashing library like BCrypt.
            // e.g., if (BCrypt.checkpw(password, passwordHash)) { ... }
            String passwordHash = (String) userData.get("passwordHash");
            if (!passwordHash.equals(password)) {
                throw new AuctionException("Login failed: Incorrect password.");
            }
            
            // --- Polymorphism ---
            // Create the correct subclass based on the role
            String role = (String) userData.get("role");
            int userId = (int) userData.get("userId");

            if ("Admin".equalsIgnoreCase(role)) {
                return new Admin(userId, username);
            } 
            
            if ("TeamOwner".equalsIgnoreCase(role)) {
                Integer teamId = (Integer) userData.get("teamId");
                if (teamId == null) {
                    throw new AuctionException("Login failed: TeamOwner account is not linked to a team.");
                }
                Team myTeam = auctionDAO.getTeamById(teamId);
                if (myTeam == null) {
                     throw new AuctionException("Login failed: Could not find team with ID " + teamId);
                }
                return new TeamOwner(userId, username, myTeam);
            }

            throw new AuctionException("Login failed: Unknown user role '" + role + "'.");

        } catch (SQLException e) {
            throw new AuctionException("Database error during login.", e);
        }
    }
}