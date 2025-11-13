package com.ipl.auction.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * NEW CLASS (The Main Entry Point for the JavaFX GUI)
 * This class launches the graphical user interface.
 * You will run this file instead of AuctionApp.java
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
        Parent root = loader.load();
        
        Scene scene = new Scene(root);
        
        stage.setTitle("IPL Auction System - Login");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * A helper method to change scenes (e.g., from Login to Dashboard).
     * This can be called from any controller.
     */
    public static void changeScene(String fxmlFile, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlFile));
        Parent newRoot = loader.load();
        Scene newScene = new Scene(newRoot);
        primaryStage.setScene(newScene);
        primaryStage.setTitle(title);
    }

    public static void main(String[] args) {
        // This is the command that starts the JavaFX application
        launch(args);
    }
}