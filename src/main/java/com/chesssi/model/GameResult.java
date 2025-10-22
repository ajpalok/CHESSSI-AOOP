package com.chesssi.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class GameResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum Outcome {
        WIN, LOSS, DRAW
    }
    
    private LocalDateTime dateTime;
    private Outcome outcome;
    private PieceColor playerColor;
    private int engineLevel;
    private int totalMoves;
    private GameStatus finalStatus;
    private long gameDurationSeconds;
    
    public GameResult(Outcome outcome, PieceColor playerColor, int engineLevel, 
                     int totalMoves, GameStatus finalStatus, long gameDurationSeconds) {
        this.dateTime = LocalDateTime.now();
        this.outcome = outcome;
        this.playerColor = playerColor;
        this.engineLevel = engineLevel;
        this.totalMoves = totalMoves;
        this.finalStatus = finalStatus;
        this.gameDurationSeconds = gameDurationSeconds;
    }
    
    // Getters and Setters
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    
    public Outcome getOutcome() { return outcome; }
    public void setOutcome(Outcome outcome) { this.outcome = outcome; }
    
    public PieceColor getPlayerColor() { return playerColor; }
    public void setPlayerColor(PieceColor color) { this.playerColor = color; }
    
    public int getEngineLevel() { return engineLevel; }
    public void setEngineLevel(int level) { this.engineLevel = level; }
    
    public int getTotalMoves() { return totalMoves; }
    public void setTotalMoves(int moves) { this.totalMoves = moves; }
    
    public GameStatus getFinalStatus() { return finalStatus; }
    public void setFinalStatus(GameStatus status) { this.finalStatus = status; }
    
    public long getGameDurationSeconds() { return gameDurationSeconds; }
    public void setGameDurationSeconds(long duration) { this.gameDurationSeconds = duration; }
}
