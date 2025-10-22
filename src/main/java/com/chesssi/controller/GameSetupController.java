package com.chesssi.controller;

import com.chesssi.ChessApplication;
import com.chesssi.model.GameState;
import com.chesssi.model.PieceColor;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;

public class GameSetupController {
    
    @FXML
    private RadioButton singlePlayerRadio;
    
    @FXML
    private RadioButton multiplayerRadio;
    
    @FXML
    private RadioButton networkMultiplayerRadio;
    
    @FXML
    private VBox whiteChoiceBox;
    
    @FXML
    private VBox blackChoiceBox;
    
    @FXML
    private VBox randomChoiceBox;
    
    @FXML
    private Slider engineLevelSlider;
    
    @FXML
    private Label engineLevelLabel;
    
    @FXML
    private ComboBox<String> timeControlChoice;
    
    @FXML
    private Button startGameButton;
    
    @FXML
    private Button backButton;
    
    private String selectedColor = "White"; // Default selection
    
    @FXML
    public void initialize() {
        ToggleGroup modeGroup = new ToggleGroup();
        singlePlayerRadio.setToggleGroup(modeGroup);
        multiplayerRadio.setToggleGroup(modeGroup);
        networkMultiplayerRadio.setToggleGroup(modeGroup);
        singlePlayerRadio.setSelected(true);
        
        // Set default color selection (White)
        updateColorSelection("White");
        
        timeControlChoice.getItems().addAll(
            "5 minutes",
            "10 minutes",
            "15 minutes",
            "30 minutes",
            "No limit"
        );
        timeControlChoice.setValue("10 minutes");
        
        engineLevelSlider.setMin(0);
        engineLevelSlider.setMax(20);
        engineLevelSlider.setValue(10);
        engineLevelSlider.setShowTickLabels(true);
        engineLevelSlider.setShowTickMarks(true);
        engineLevelSlider.setMajorTickUnit(5);
        engineLevelSlider.setMinorTickCount(4);
        
        engineLevelSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            engineLevelLabel.setText("Level: " + newVal.intValue());
        });
        
        // Enable/disable engine options based on game mode
        singlePlayerRadio.selectedProperty().addListener((obs, oldVal, newVal) -> {
            whiteChoiceBox.setDisable(!newVal);
            blackChoiceBox.setDisable(!newVal);
            randomChoiceBox.setDisable(!newVal);
            engineLevelSlider.setDisable(!newVal);
        });
        
        multiplayerRadio.selectedProperty().addListener((obs, oldVal, newVal) -> {
            whiteChoiceBox.setDisable(newVal);
            blackChoiceBox.setDisable(newVal);
            randomChoiceBox.setDisable(newVal);
            engineLevelSlider.setDisable(newVal);
        });
    }
    
    @FXML
    private void onSelectWhite() {
        if (!whiteChoiceBox.isDisabled()) {
            selectedColor = "White";
            updateColorSelection("White");
        }
    }
    
    @FXML
    private void onSelectBlack() {
        if (!blackChoiceBox.isDisabled()) {
            selectedColor = "Black";
            updateColorSelection("Black");
        }
    }
    
    @FXML
    private void onSelectRandom() {
        if (!randomChoiceBox.isDisabled()) {
            selectedColor = "Random";
            updateColorSelection("Random");
        }
    }
    
    private void updateColorSelection(String color) {
        // Remove 'selected' class from all boxes
        whiteChoiceBox.getStyleClass().remove("selected");
        blackChoiceBox.getStyleClass().remove("selected");
        randomChoiceBox.getStyleClass().remove("selected");
        
        // Add 'selected' class to the chosen box
        switch (color) {
            case "White" -> whiteChoiceBox.getStyleClass().add("selected");
            case "Black" -> blackChoiceBox.getStyleClass().add("selected");
            case "Random" -> randomChoiceBox.getStyleClass().add("selected");
        }
    }
    
    @FXML
    private void onStartGame() {
        // Check if network multiplayer is selected
        if (networkMultiplayerRadio.isSelected()) {
            openNetworkLobby();
            return;
        }
        
        try {
            GameState gameState = new GameState();
            
            // Set game mode
            boolean isSinglePlayer = singlePlayerRadio.isSelected();
            gameState.setVsEngine(isSinglePlayer);
            
            if (isSinglePlayer) {
                // Set engine level
                gameState.setEngineLevel((int) engineLevelSlider.getValue());
                
                // Set player color based on icon selection
                if (selectedColor.equals("Random")) {
                    gameState.setPlayerColor(Math.random() < 0.5 ? PieceColor.WHITE : PieceColor.BLACK);
                } else {
                    gameState.setPlayerColor(selectedColor.equals("White") ? PieceColor.WHITE : PieceColor.BLACK);
                }
            } else {
                gameState.setPlayerColor(PieceColor.WHITE); // Not used in multiplayer
            }
            
            // Set time control
            String timeControl = timeControlChoice.getValue();
            long seconds = switch (timeControl) {
                case "5 minutes" -> 300;
                case "10 minutes" -> 600;
                case "15 minutes" -> 900;
                case "30 minutes" -> 1800;
                case "No limit" -> Long.MAX_VALUE;
                default -> 600;
            };
            
            gameState.setWhiteTimeRemaining(seconds);
            gameState.setBlackTimeRemaining(seconds);
            
            // Load game board
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/game-board.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            GameBoardController controller = loader.getController();
            controller.initializeGame(gameState);
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error starting game", e.getMessage());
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
    
    private void openNetworkLobby() {
        try {
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/multiplayer-lobby.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error", "Failed to open multiplayer lobby");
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
