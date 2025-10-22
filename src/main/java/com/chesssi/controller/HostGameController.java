package com.chesssi.controller;

import com.chesssi.network.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the host game dialog
 */
public class HostGameController {
    
    @FXML private Label gameCodeLabel;
    @FXML private ToggleGroup timeControlGroup;
    @FXML private ProgressIndicator waitingIndicator;
    @FXML private Label statusLabel;
    
    private NetworkService networkService;
    private String gameCode;
    private Runnable onGameStarted;
    
    @FXML
    public void initialize() {
        networkService = NetworkService.getInstance();
        startHosting();
    }
    
    /**
     * Start hosting a game
     */
    private void startHosting() {
        try {
            // Generate game code
            gameCode = GameCodeGenerator.generateAndRegister(
                networkService.getPlayerId(),
                networkService.getPlayerName(),
                networkService.getLocalIP(),
                4447
            );
            
            gameCodeLabel.setText(gameCode);
            
            // Start hosting
            networkService.hostGame(
                this::handleNetworkMessage,
                this::handleNetworkError,
                this::handleDisconnect
            );
            
            statusLabel.setText("Waiting for opponent to join...");
            
        } catch (IOException e) {
            showError("Failed to Host Game", e.getMessage());
            e.printStackTrace();
            close();
        }
    }
    
    /**
     * Copy game code to clipboard
     */
    @FXML
    private void onCopyCode() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(gameCode);
        clipboard.setContent(content);
        
        // Show confirmation
        statusLabel.setText("Code copied to clipboard!");
        
        // Reset status after 2 seconds
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                Platform.runLater(() -> statusLabel.setText("Waiting for opponent to join..."));
            } catch (InterruptedException e) {
                // Ignore
            }
        }).start();
    }
    
    /**
     * Cancel hosting
     */
    @FXML
    private void onCancel() {
        // Unregister game code
        if (gameCode != null) {
            GameCodeGenerator.unregister(gameCode);
        }
        
        // Close session
        networkService.closeSession();
        
        close();
    }
    
    /**
     * Handle network messages
     */
    private void handleNetworkMessage(NetworkMessage message) {
        System.out.println("Host received: " + message);
        
        Platform.runLater(() -> {
            switch (message.getType()) {
                case GAME_ACCEPT:
                    statusLabel.setText("Opponent accepted! Starting game...");
                    waitingIndicator.setVisible(false);
                    
                    // Unregister code (game is starting)
                    if (gameCode != null) {
                        GameCodeGenerator.unregister(gameCode);
                    }
                    
                    // Notify that game is starting
                    if (onGameStarted != null) {
                        new Thread(() -> {
                            try {
                                Thread.sleep(500);
                                Platform.runLater(onGameStarted);
                            } catch (InterruptedException e) {
                                // Ignore
                            }
                        }).start();
                    }
                    break;
                    
                case GAME_DECLINE:
                    statusLabel.setText("Opponent declined. Waiting for another player...");
                    break;
                    
                default:
                    // Other messages
                    break;
            }
        });
    }
    
    /**
     * Handle network errors
     */
    private void handleNetworkError(Exception e) {
        Platform.runLater(() -> {
            showError("Network Error", e.getMessage());
        });
    }
    
    /**
     * Handle disconnection
     */
    private void handleDisconnect() {
        Platform.runLater(() -> {
            statusLabel.setText("Connection lost. Waiting for new player...");
        });
    }
    
    /**
     * Get selected time control
     */
    public String getSelectedTimeControl() {
        RadioButton selected = (RadioButton) timeControlGroup.getSelectedToggle();
        return selected.getText();
    }
    
    /**
     * Set callback for when game starts
     */
    public void setOnGameStarted(Runnable callback) {
        this.onGameStarted = callback;
    }
    
    /**
     * Close the dialog
     */
    private void close() {
        Stage stage = (Stage) gameCodeLabel.getScene().getWindow();
        stage.close();
    }
    
    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
