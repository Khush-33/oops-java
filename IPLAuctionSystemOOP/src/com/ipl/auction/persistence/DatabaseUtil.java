package com.ipl.auction.persistence;

import com.ipl.auction.util.ConfigLoader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * UPDATED CLASS
 * Manages the JDBC connection using the new ConfigLoader.
 */
public class DatabaseUtil {
    
    private final String url;
    private final String username;
    private final String password;

    public DatabaseUtil() {
        // Load credentials from the config.properties file
        this.url = ConfigLoader.getProperty("db.url");
        this.username = ConfigLoader.getProperty("db.username");
        this.password = ConfigLoader.getProperty("db.password");

        if (this.url == null || this.username == null || this.password == null) {
            throw new RuntimeException("Database configuration is missing from config.properties.");
        }
        
        // Ensure the JDBC driver is loaded
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Please add it to your project's lib folder.", e);
        }
    }

    /**
     * Establishes and returns a new connection to the database.
     * @return A new Connection object.
     * @throws SQLException if a database access error occurs.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(this.url, this.username, this.password);
    }
}