package com.chesssi.network;

import javafx.collections.ObservableList;

import java.io.IOException;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Main network service coordinator for multiplayer chess
 */
public class NetworkService {
    private static NetworkService instance;
    
    private final String playerId;
    private String playerName;
    
    private PlayerDiscovery playerDiscovery;
    private GameSession gameSession;
    
    private NetworkService() {
        this.playerId = UUID.randomUUID().toString();
        this.playerName = System.getProperty("user.name", "Player");
    }
    
    /**
     * Get singleton instance
     */
    public static NetworkService getInstance() {
        if (instance == null) {
            instance = new NetworkService();
        }
        return instance;
    }
    
    /**
     * Start player discovery
     */
    public void startDiscovery() {
        if (playerDiscovery != null && playerDiscovery.isRunning()) {
            return;
        }
        
        playerDiscovery = new PlayerDiscovery(playerId, playerName);
        playerDiscovery.start();
    }
    
    /**
     * Stop player discovery
     */
    public void stopDiscovery() {
        if (playerDiscovery != null) {
            playerDiscovery.stop();
            playerDiscovery = null;
        }
    }
    
    /**
     * Get list of discovered players
     */
    public ObservableList<NetworkPlayer> getDiscoveredPlayers() {
        if (playerDiscovery == null) {
            throw new IllegalStateException("Discovery not started");
        }
        return playerDiscovery.getDiscoveredPlayers();
    }
    
    /**
     * Host a new game
     */
    public void hostGame(Consumer<NetworkMessage> messageHandler,
                         Consumer<Exception> errorHandler,
                         Runnable disconnectHandler) throws IOException {
        if (gameSession != null && gameSession.isRunning()) {
            throw new IllegalStateException("Game session already active");
        }
        
        gameSession = new GameSession(playerId, playerName, true);
        gameSession.setMessageHandler(messageHandler);
        gameSession.setErrorHandler(errorHandler);
        gameSession.setDisconnectHandler(disconnectHandler);
        
        gameSession.hostGame();
    }
    
    /**
     * Join a game
     */
    public void joinGame(String hostAddress,
                         Consumer<NetworkMessage> messageHandler,
                         Consumer<Exception> errorHandler,
                         Runnable disconnectHandler) throws IOException {
        if (gameSession != null && gameSession.isRunning()) {
            throw new IllegalStateException("Game session already active");
        }
        
        gameSession = new GameSession(playerId, playerName, false);
        gameSession.setMessageHandler(messageHandler);
        gameSession.setErrorHandler(errorHandler);
        gameSession.setDisconnectHandler(disconnectHandler);
        
        gameSession.joinGame(hostAddress);
    }
    
    /**
     * Join a game using a network player
     */
    public void joinGame(NetworkPlayer player,
                         Consumer<NetworkMessage> messageHandler,
                         Consumer<Exception> errorHandler,
                         Runnable disconnectHandler) throws IOException {
        joinGame(player.getIpAddress(), messageHandler, errorHandler, disconnectHandler);
    }
    
    /**
     * Send a message through the active game session
     */
    public void sendMessage(NetworkMessage message) {
        if (gameSession == null || !gameSession.isRunning()) {
            throw new IllegalStateException("No active game session");
        }
        gameSession.sendMessage(message);
    }
    
    /**
     * Send a chess move
     */
    public void sendMove(String fromSquare, String toSquare, String promotion) {
        if (gameSession == null || !gameSession.isRunning()) {
            throw new IllegalStateException("No active game session");
        }
        gameSession.sendMove(fromSquare, toSquare, promotion);
    }
    
    /**
     * Send draw offer
     */
    public void sendDrawOffer() {
        if (gameSession != null && gameSession.isRunning()) {
            gameSession.sendDrawOffer();
        }
    }
    
    /**
     * Accept draw
     */
    public void acceptDraw() {
        if (gameSession != null && gameSession.isRunning()) {
            gameSession.acceptDraw();
        }
    }
    
    /**
     * Decline draw
     */
    public void declineDraw() {
        if (gameSession != null && gameSession.isRunning()) {
            gameSession.declineDraw();
        }
    }
    
    /**
     * Send resignation
     */
    public void resign() {
        if (gameSession != null && gameSession.isRunning()) {
            gameSession.sendResignation();
        }
    }
    
    /**
     * Send game invitation
     */
    public void sendInvitation(String timeControl) {
        if (gameSession != null && gameSession.isRunning()) {
            gameSession.sendInvitation(timeControl);
        }
    }
    
    /**
     * Accept invitation
     */
    public void acceptInvitation() {
        if (gameSession != null && gameSession.isRunning()) {
            gameSession.acceptInvitation();
        }
    }
    
    /**
     * Decline invitation
     */
    public void declineInvitation() {
        if (gameSession != null && gameSession.isRunning()) {
            gameSession.declineInvitation();
        }
    }
    
    /**
     * Close current game session
     */
    public void closeSession() {
        if (gameSession != null) {
            gameSession.close();
            gameSession = null;
        }
    }
    
    /**
     * Shutdown all network services
     */
    public void shutdown() {
        stopDiscovery();
        closeSession();
    }
    
    /**
     * Check if game session is active
     */
    public boolean isSessionActive() {
        return gameSession != null && gameSession.isRunning();
    }
    
    /**
     * Check if discovery is running
     */
    public boolean isDiscoveryRunning() {
        return playerDiscovery != null && playerDiscovery.isRunning();
    }
    
    /**
     * Check if hosting a game
     */
    public boolean isHost() {
        return gameSession != null && gameSession.isHost();
    }
    
    /**
     * Get local player ID
     */
    public String getPlayerId() {
        return playerId;
    }
    
    /**
     * Get local player name
     */
    public String getPlayerName() {
        return playerName;
    }
    
    /**
     * Set player name
     */
    public void setPlayerName(String name) {
        this.playerName = name;
    }
    
    /**
     * Get local IP address
     */
    public String getLocalIP() {
        if (playerDiscovery != null) {
            return playerDiscovery.getLocalIP();
        }
        return null;
    }
    
    /**
     * Get opponent address (if connected)
     */
    public String getOpponentAddress() {
        if (gameSession != null) {
            return gameSession.getOpponentAddress();
        }
        return null;
    }
}
