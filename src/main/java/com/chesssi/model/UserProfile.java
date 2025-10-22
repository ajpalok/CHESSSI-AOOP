package com.chesssi.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserProfile implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String userId;
    private String pcName;
    private String macAddress;
    private int totalGames;
    private int wins;
    private int losses;
    private int draws;
    private int highestEngineLevel;
    private List<GameResult> recentGames;
    private LocalDateTime lastPlayed;
    
    public UserProfile(String userId, String pcName, String macAddress) {
        this.userId = userId;
        this.pcName = pcName;
        this.macAddress = macAddress;
        this.totalGames = 0;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
        this.highestEngineLevel = 0;
        this.recentGames = new ArrayList<>();
        this.lastPlayed = LocalDateTime.now();
    }
    
    public void addGameResult(GameResult result) {
        this.totalGames++;
        switch (result.getOutcome()) {
            case WIN -> this.wins++;
            case LOSS -> this.losses++;
            case DRAW -> this.draws++;
        }
        this.recentGames.add(0, result);
        if (this.recentGames.size() > 20) {
            this.recentGames.remove(20);
        }
        this.lastPlayed = LocalDateTime.now();
        if (result.getEngineLevel() > this.highestEngineLevel) {
            this.highestEngineLevel = result.getEngineLevel();
        }
    }
    
    public double getWinRate() {
        if (totalGames == 0) return 0.0;
        return (double) wins / totalGames * 100;
    }
    
    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getPcName() { return pcName; }
    public void setPcName(String pcName) { this.pcName = pcName; }
    
    public String getMacAddress() { return macAddress; }
    public void setMacAddress(String macAddress) { this.macAddress = macAddress; }
    
    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }
    
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    
    public int getLosses() { return losses; }
    public void setLosses(int losses) { this.losses = losses; }
    
    public int getDraws() { return draws; }
    public void setDraws(int draws) { this.draws = draws; }
    
    public int getHighestEngineLevel() { return highestEngineLevel; }
    public void setHighestEngineLevel(int level) { this.highestEngineLevel = level; }
    
    public List<GameResult> getRecentGames() { return recentGames; }
    public void setRecentGames(List<GameResult> games) { this.recentGames = games; }
    
    public LocalDateTime getLastPlayed() { return lastPlayed; }
    public void setLastPlayed(LocalDateTime lastPlayed) { this.lastPlayed = lastPlayed; }
}
