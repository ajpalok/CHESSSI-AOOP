package com.chesssi.controller;

import com.chesssi.ChessApplication;
import com.chesssi.service.GameDataService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;
import java.util.Optional;

public class MainMenuController {
    
    @FXML
    private Button newGameButton;
    
    @FXML
    private Button loadGameButton;
    
    @FXML
    private Button settingsButton;
    
    @FXML
    private Button statsButton;
    
    @FXML
    private Button exitButton;
    
    @FXML
    public void initialize() {
        // Removed autosave dialog - users start fresh each time
    }
    
    @FXML
    private void onNewGame() {
        try {
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/game-setup.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading game setup", e.getMessage());
        }
    }
    
    @FXML
    private void onLoadGame() {
        try {
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/load-game.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading games list", e.getMessage());
        }
    }
    
    @FXML
    private void onSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/settings.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading settings", e.getMessage());
        }
    }
    
    @FXML
    private void onStats() {
        try {
            String stats = GameDataService.getStats();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Player Statistics");
            alert.setHeaderText("Your Chess Statistics");
            alert.setContentText(stats);
            alert.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading statistics", e.getMessage());
        }
    }
    
    @FXML
    private void onExit() {
        System.exit(0);
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
