package com.chesssi.controller;

import com.chesssi.ChessApplication;
import com.chesssi.model.*;
import com.chesssi.service.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;

public class GameEndController {
    
    @FXML private Label titleLabel;
    @FXML private Label resultIconLabel;
    @FXML private Label resultMessageLabel;
    @FXML private Label playerColorLabel;
    @FXML private Label totalMovesLabel;
    @FXML private Label gameDurationLabel;
    @FXML private Label engineLevelLabel;
    @FXML private Label userTotalGamesLabel;
    @FXML private Label userWinsLabel;
    @FXML private Label userDrawsLabel;
    @FXML private Label userLossesLabel;
    @FXML private Label userWinRateLabel;
    
    private GameState gameState;
    private GameResult gameResult;
    
    public void initializeGameEnd(GameState gameState, GameResult gameResult) {
        this.gameState = gameState;
        this.gameResult = gameResult;
        
        displayGameResult();
        displayUserStats();
    }
    
    private void displayGameResult() {
        // Set title and icon based on outcome
        switch (gameResult.getOutcome()) {
            case WIN -> {
                titleLabel.setText("Victory!");
                titleLabel.setStyle("-fx-text-fill: #00ff00;");
                resultIconLabel.setText("🏆");
                resultMessageLabel.setText("Congratulations! You won!");
                resultMessageLabel.setStyle("-fx-text-fill: #00ff00;");
            }
            case LOSS -> {
                titleLabel.setText("Defeat");
                titleLabel.setStyle("-fx-text-fill: #ff4444;");
                resultIconLabel.setText("😔");
                resultMessageLabel.setText("Better luck next time!");
                resultMessageLabel.setStyle("-fx-text-fill: #ff4444;");
            }
            case DRAW -> {
                titleLabel.setText("Draw");
                titleLabel.setStyle("-fx-text-fill: #ffaa00;");
                resultIconLabel.setText("🤝");
                resultMessageLabel.setText("Well played! Game drawn.");
                resultMessageLabel.setStyle("-fx-text-fill: #ffaa00;");
            }
        }
        
        // Set game statistics
        playerColorLabel.setText(gameResult.getPlayerColor() == PieceColor.WHITE ? "White" : "Black");
        totalMovesLabel.setText(String.valueOf(gameResult.getTotalMoves()));
        
        long duration = gameResult.getGameDurationSeconds();
        long minutes = duration / 60;
        long seconds = duration % 60;
        gameDurationLabel.setText(String.format("%d:%02d", minutes, seconds));
        
        if (gameState.isVsEngine()) {
            engineLevelLabel.setText(String.valueOf(gameResult.getEngineLevel()));
        } else {
            engineLevelLabel.setText("N/A (2 Player)");
        }
    }
    
    private void displayUserStats() {
        UserProfile user = UserService.getCurrentUser();
        
        userTotalGamesLabel.setText(String.valueOf(user.getTotalGames()));
        userWinsLabel.setText(String.valueOf(user.getWins()));
        userDrawsLabel.setText(String.valueOf(user.getDraws()));
        userLossesLabel.setText(String.valueOf(user.getLosses()));
        userWinRateLabel.setText(String.format("%.1f%%", user.getWinRate()));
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
        }
    }
    
    @FXML
    private void onViewStats() {
        // TODO: Navigate to statistics view (future enhancement)
        onMainMenu();
    }
    
    @FXML
    private void onMainMenu() {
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
}
