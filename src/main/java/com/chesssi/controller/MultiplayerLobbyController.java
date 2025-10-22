package com.chesssi.controller;

import com.chesssi.network.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller for the multiplayer lobby screen
 */
public class MultiplayerLobbyController {
    
    @FXML private TextField playerNameField;
    @FXML private TableView<NetworkPlayer> playersTable;
    @FXML private TableColumn<NetworkPlayer, String> nameColumn;
    @FXML private TableColumn<NetworkPlayer, String> ipColumn;
    @FXML private TableColumn<NetworkPlayer, String> statusColumn;
    @FXML private Button inviteButton;
    @FXML private TextField gameCodeField;
    @FXML private Button joinButton;
    @FXML private Label statusLabel;
    
    private NetworkService networkService;
    
    @FXML
    public void initialize() {
        networkService = NetworkService.getInstance();
        
        // Set initial player name
        playerNameField.setText(networkService.getPlayerName());
        
        // Update network service when name changes
        playerNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.trim().isEmpty()) {
                networkService.setPlayerName(newVal.trim());
            }
        });
        
        // Setup table columns
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("playerName"));
        ipColumn.setCellValueFactory(new PropertyValueFactory<>("ipAddress"));
        statusColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().isAvailable() ? "✓" : "Busy"
            )
        );
        
        // Enable invite button when a player is selected
        playersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            inviteButton.setDisable(newVal == null);
        });
        
        // Convert game code to uppercase automatically
        gameCodeField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String upper = newVal.toUpperCase();
                if (!upper.equals(newVal)) {
                    gameCodeField.setText(upper);
                }
            }
        });
        
        // Start player discovery
        startDiscovery();
    }
    
    /**
     * Start discovering players on the network
     */
    private void startDiscovery() {
        try {
            networkService.startDiscovery();
            playersTable.setItems(networkService.getDiscoveredPlayers());
            statusLabel.setText("Searching for players...");
            
            // Update status periodically
            new Thread(() -> {
                try {
                    Thread.sleep(3000);
                    Platform.runLater(() -> {
                        int count = networkService.getDiscoveredPlayers().size();
                        statusLabel.setText(count + " player(s) found");
                    });
                } catch (InterruptedException e) {
                    // Ignore
                }
            }).start();
            
        } catch (Exception e) {
            showError("Failed to start player discovery", e.getMessage());
        }
    }
    
    /**
     * Refresh the player list
     */
    @FXML
    private void onRefresh() {
        statusLabel.setText("Refreshing...");
        networkService.stopDiscovery();
        
        // Small delay before restarting
        new Thread(() -> {
            try {
                Thread.sleep(500);
                Platform.runLater(this::startDiscovery);
            } catch (InterruptedException e) {
                // Ignore
            }
        }).start();
    }
    
    /**
     * Invite selected player to a game
     */
    @FXML
    private void onInvitePlayer() {
        NetworkPlayer selectedPlayer = playersTable.getSelectionModel().getSelectedItem();
        if (selectedPlayer == null) {
            showError("No Player Selected", "Please select a player to invite.");
            return;
        }
        
        // Show time control selection dialog
        Optional<String> timeControl = showTimeControlDialog();
        if (timeControl.isEmpty()) {
            return;
        }
        
        try {
            // Connect to the player
            statusLabel.setText("Connecting to " + selectedPlayer.getPlayerName() + "...");
            
            networkService.joinGame(
                selectedPlayer,
                this::handleNetworkMessage,
                this::handleNetworkError,
                this::handleDisconnect
            );
            
            // Send invitation
            networkService.sendInvitation(timeControl.get());
            
            showInfo("Invitation Sent", "Waiting for " + selectedPlayer.getPlayerName() + " to accept...");
            
        } catch (IOException e) {
            showError("Connection Failed", "Failed to connect to " + selectedPlayer.getPlayerName());
            e.printStackTrace();
        }
    }
    
    /**
     * Join a game using a code
     */
    @FXML
    private void onJoinByCode() {
        String code = gameCodeField.getText().trim().toUpperCase();
        
        if (code.isEmpty()) {
            showError("No Code Entered", "Please enter a 6-character game code.");
            return;
        }
        
        if (!GameCodeGenerator.isValidFormat(code)) {
            showError("Invalid Code", "Game code must be 6 characters (letters and numbers only).");
            return;
        }
        
        // Lookup the code
        GameCodeGenerator.GameCodeInfo codeInfo = GameCodeGenerator.lookup(code);
        if (codeInfo == null) {
            showError("Code Not Found", "No active game found with code: " + code);
            return;
        }
        
        try {
            statusLabel.setText("Joining game...");
            
            networkService.joinGame(
                codeInfo.getHostIP(),
                this::handleNetworkMessage,
                this::handleNetworkError,
                this::handleDisconnect
            );
            
            showInfo("Joined Game", "Connected to " + codeInfo.getHostName());
            startGame(false); // Start as guest
            
        } catch (IOException e) {
            showError("Connection Failed", "Failed to join game with code: " + code);
            e.printStackTrace();
        }
    }
    
    /**
     * Host a new game
     */
    @FXML
    private void onHostGame() {
        try {
            // Show host game dialog
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/chesssi/views/host-game-dialog.fxml"));
            Parent root = loader.load();
            HostGameController controller = loader.getController();
            
            Stage dialog = new Stage();
            dialog.setTitle("Host Game");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            
            controller.setOnGameStarted(() -> {
                dialog.close();
                startGame(true); // Start as host
            });
            
            dialog.showAndWait();
            
        } catch (IOException e) {
            showError("Error", "Failed to open host game dialog");
            e.printStackTrace();
        }
    }
    
    /**
     * Go back to main menu
     */
    @FXML
    private void onBack() {
        // Stop discovery
        networkService.stopDiscovery();
        
        // Return to main menu
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/chesssi/views/main-menu.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) playerNameField.getScene().getWindow();
            stage.getScene().setRoot(root);
            
        } catch (IOException e) {
            showError("Error", "Failed to return to main menu");
            e.printStackTrace();
        }
    }
    
    /**
     * Show time control selection dialog
     */
    private Optional<String> showTimeControlDialog() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("10 minutes", 
            "5 minutes", "10 minutes", "15 minutes", "30 minutes", "No limit");
        dialog.setTitle("Select Time Control");
        dialog.setHeaderText("Choose time control for the game");
        dialog.setContentText("Time control:");
        
        return dialog.showAndWait();
    }
    
    /**
     * Handle network messages
     */
    private void handleNetworkMessage(NetworkMessage message) {
        System.out.println("Received: " + message);
        
        switch (message.getType()) {
            case GAME_ACCEPT:
                showInfo("Invitation Accepted", message.getSenderName() + " accepted your invitation!");
                startGame(true); // Start as host
                break;
                
            case GAME_DECLINE:
                showInfo("Invitation Declined", message.getSenderName() + " declined your invitation.");
                networkService.closeSession();
                break;
                
            case GAME_INVITE:
                handleGameInvitation(message);
                break;
                
            default:
                // Other message types handled by game board
                break;
        }
    }
    
    /**
     * Handle game invitation
     */
    private void handleGameInvitation(NetworkMessage message) {
        String inviterName = message.getSenderName();
        String timeControl = message.getString("timeControl");
        
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Game Invitation");
            alert.setHeaderText(inviterName + " invited you to play chess!");
            alert.setContentText("Time Control: " + timeControl + "\n\nDo you want to accept?");
            
            ButtonType acceptButton = new ButtonType("Accept");
            ButtonType declineButton = new ButtonType("Decline", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(acceptButton, declineButton);
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
                networkService.acceptInvitation();
                startGame(false); // Start as guest
            } else {
                networkService.declineInvitation();
                networkService.closeSession();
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
            showInfo("Disconnected", "Opponent disconnected from the game.");
        });
    }
    
    /**
     * Start the game
     */
    private void startGame(boolean isHost) {
        Platform.runLater(() -> {
            try {
                // Stop discovery
                networkService.stopDiscovery();
                
                // Load game board
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/chesssi/views/game-board.fxml"));
                Parent root = loader.load();
                GameBoardController controller = loader.getController();
                
                // Set network mode
                controller.setNetworkMode(true, isHost);
                
                Stage stage = (Stage) playerNameField.getScene().getWindow();
                stage.getScene().setRoot(root);
                
            } catch (IOException e) {
                showError("Error", "Failed to start game");
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    /**
     * Show info dialog
     */
    private void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}
