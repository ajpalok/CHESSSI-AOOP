package com.chesssi.network;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a player discovered on the network
 */
public class NetworkPlayer {
    private String playerId;
    private String playerName;
    private String ipAddress;
    private int port;
    private Instant lastSeen;
    private boolean available;
    
    public NetworkPlayer(String playerId, String playerName, String ipAddress) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.ipAddress = ipAddress;
        this.port = 4447; // Default game port
        this.lastSeen = Instant.now();
        this.available = true;
    }
    
    public NetworkPlayer(String playerName, String ipAddress) {
        this(UUID.randomUUID().toString(), playerName, ipAddress);
    }
    
    public void updateLastSeen() {
        this.lastSeen = Instant.now();
    }
    
    public boolean isStale(int maxAgeSeconds) {
        return Instant.now().getEpochSecond() - lastSeen.getEpochSecond() > maxAgeSeconds;
    }
    
    // Getters and Setters
    public String getPlayerId() {
        return playerId;
    }
    
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public int getPort() {
        return port;
    }
    
    public void setPort(int port) {
        this.port = port;
    }
    
    public Instant getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(Instant lastSeen) {
        this.lastSeen = lastSeen;
    }
    
    public boolean isAvailable() {
        return available;
    }
    
    public void setAvailable(boolean available) {
        this.available = available;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NetworkPlayer that = (NetworkPlayer) o;
        return Objects.equals(playerId, that.playerId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(playerId);
    }
    
    @Override
    public String toString() {
        return playerName + " (" + ipAddress + ")";
    }
}
