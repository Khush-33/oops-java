package com.ipl.auction.gui;

import com.ipl.auction.exception.AuctionException;
import com.ipl.auction.model.User;
import com.ipl.auction.service.AuthService;
import com.ipl.auction.persistence.AuctionDAO;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * NEW CLASS (GUI Controller)
 * This class handles the logic for the Login.fxml screen.
 * It connects the JavaFX components to your backend AuthService.
 */
public class LoginController {

    // These @FXML tags link to the components in Login.fxml
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    // We instantiate our *existing* backend services.
    // This is the bridge between the frontend and backend.
    private final AuthService authService;
    private final AuctionDAO auctionDAO;

    public LoginController() {
        // We create the services just like the console app did.
        // This is why your OOP design is so powerful - the services can be
        // reused by any frontend (console or GUI).
        this.auctionDAO = new AuctionDAO();
        this.authService = new AuthService(this.auctionDAO);
    }

    /**
     * This method is called when the loginButton (defined in FXML) is clicked.
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password cannot be empty.");
            return;
        }

        try {
            // --- THIS IS THE KEY ---
            // The GUI is calling the *exact same* service as your console app.
            User user = authService.login(username, password);

            // If login is successful, hide the error and change the scene
            hideError();
            System.out.println("Login Successful: " + user.getUsername());
            
            // TODO: Change to the main dashboard scene
            // For now, we'll just show a success message
            // MainApp.changeScene("Dashboard.fxml", "IPL Auction Dashboard");
            
            errorLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            showError("Login successful! Welcome, " + user.getUsername());
            loginButton.setDisable(true); // Disable button after success

        } catch (AuctionException e) {
            // If login fails, show the custom exception message
            showError(e.getMessage());
        } catch (Exception e) {
            // Catch any other unexpected errors
            showError("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    private void hideError() {
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);
    }
}