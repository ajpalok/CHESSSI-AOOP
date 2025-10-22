package com.chesssi.controller;

import com.chesssi.ChessApplication;
import com.chesssi.model.GameState;
import com.chesssi.service.GameDataService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;
import java.util.List;

public class LoadGameController {
    
    @FXML
    private ListView<String> gamesList;
    
    @FXML
    private Button loadButton;
    
    @FXML
    private Button deleteButton;
    
    @FXML
    private Button backButton;
    
    @FXML
    public void initialize() {
        try {
            List<String> games = GameDataService.getSavedGamesList();
            gamesList.getItems().addAll(games);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error", "Failed to load games list: " + e.getMessage());
        }
        
        loadButton.setDisable(true);
        deleteButton.setDisable(true);
        
        gamesList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            loadButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });
    }
    
    @FXML
    private void onLoadGame() {
        String selectedGame = gamesList.getSelectionModel().getSelectedItem();
        if (selectedGame == null) return;
        
        try {
            GameState gameState = GameDataService.loadGame(selectedGame);
            
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/game-board.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            GameBoardController controller = loader.getController();
            controller.initializeGame(gameState);
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Load Error", "Failed to load game: " + e.getMessage());
        }
    }
    
    @FXML
    private void onDeleteGame() {
        String selectedGame = gamesList.getSelectionModel().getSelectedItem();
        if (selectedGame == null) return;
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Game");
        alert.setHeaderText("Delete saved game?");
        alert.setContentText("Are you sure you want to delete " + selectedGame + "?");
        
        var result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                java.nio.file.Files.deleteIfExists(
                    java.nio.file.Paths.get("data/games", selectedGame));
                gamesList.getItems().remove(selectedGame);
            } catch (IOException e) {
                e.printStackTrace();
                showError("Delete Error", "Failed to delete game: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void onBack() {
        try {
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/main-menu.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
