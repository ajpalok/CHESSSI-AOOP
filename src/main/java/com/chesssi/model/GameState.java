package com.chesssi.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GameState {
    private final ChessBoard board;
    private PieceColor currentPlayer;
    private final List<Move> moveHistory;
    private GameStatus status;
    private final LocalDateTime startTime;
    private long whiteTimeRemaining; // in seconds
    private long blackTimeRemaining; // in seconds
    private boolean isVsEngine;
    private int engineLevel;
    private PieceColor playerColor;
    
    public GameState() {
        this.board = new ChessBoard();
        this.currentPlayer = PieceColor.WHITE;
        this.moveHistory = new ArrayList<>();
        this.status = GameStatus.IN_PROGRESS;
        this.startTime = LocalDateTime.now();
        this.whiteTimeRemaining = 600; // 10 minutes default
        this.blackTimeRemaining = 600;
    }
    
    public ChessBoard getBoard() {
        return board;
    }
    
    public PieceColor getCurrentPlayer() {
        return currentPlayer;
    }
    
    public void switchPlayer() {
        currentPlayer = currentPlayer.opposite();
    }
    
    public List<Move> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }
    
    public void addMove(Move move) {
        moveHistory.add(move);
    }
    
    public GameStatus getStatus() {
        return status;
    }
    
    public void setStatus(GameStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public long getWhiteTimeRemaining() {
        return whiteTimeRemaining;
    }
    
    public void setWhiteTimeRemaining(long whiteTimeRemaining) {
        this.whiteTimeRemaining = whiteTimeRemaining;
    }
    
    public long getBlackTimeRemaining() {
        return blackTimeRemaining;
    }
    
    public void setBlackTimeRemaining(long blackTimeRemaining) {
        this.blackTimeRemaining = blackTimeRemaining;
    }
    
    public boolean isVsEngine() {
        return isVsEngine;
    }
    
    public void setVsEngine(boolean vsEngine) {
        isVsEngine = vsEngine;
    }
    
    public int getEngineLevel() {
        return engineLevel;
    }
    
    public void setEngineLevel(int engineLevel) {
        this.engineLevel = engineLevel;
    }
    
    public PieceColor getPlayerColor() {
        return playerColor;
    }
    
    public void setPlayerColor(PieceColor playerColor) {
        this.playerColor = playerColor;
    }
    
    public String toUCI() {
        StringBuilder uci = new StringBuilder();
        for (Move move : moveHistory) {
            uci.append(move.toUCI()).append(" ");
        }
        return uci.toString().trim();
    }
}
