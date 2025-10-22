package com.chesssi.service;

import com.chesssi.model.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GameDataService {
    private static final String DATA_DIR = "data/games";
    private static final String TEMP_DIR = "data/temp";
    private static final String STATS_FILE = "data/stats.txt";
    private static final DateTimeFormatter FILE_NAME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            Files.createDirectories(Paths.get(TEMP_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void saveGame(GameState gameState, String fileName) throws IOException {
        if (fileName == null || fileName.isEmpty()) {
            fileName = "game_" + gameState.getStartTime().format(FILE_NAME_FORMAT) + ".txt";
        }
        
        Path filePath = Paths.get(DATA_DIR, fileName);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()))) {
            // Write game metadata
            writer.write("[Event \"CHESSSI Game\"]\n");
            writer.write("[Date \"" + gameState.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE) + "\"]\n");
            writer.write("[Time \"" + gameState.getStartTime().format(DateTimeFormatter.ISO_LOCAL_TIME) + "\"]\n");
            
            if (gameState.isVsEngine()) {
                writer.write("[White \"" + (gameState.getPlayerColor() == PieceColor.WHITE ? "Player" : "Stockfish") + "\"]\n");
                writer.write("[Black \"" + (gameState.getPlayerColor() == PieceColor.BLACK ? "Player" : "Stockfish") + "\"]\n");
                writer.write("[EngineLevel \"" + gameState.getEngineLevel() + "\"]\n");
            } else {
                writer.write("[White \"Player 1\"]\n");
                writer.write("[Black \"Player 2\"]\n");
            }
            
            writer.write("[Result \"" + getResultString(gameState.getStatus()) + "\"]\n");
            writer.write("\n");
            
            // Write moves in UCI format
            writer.write("[Moves]\n");
            List<Move> moves = gameState.getMoveHistory();
            for (int i = 0; i < moves.size(); i++) {
                if (i % 2 == 0) {
                    writer.write((i / 2 + 1) + ". ");
                }
                writer.write(moves.get(i).toUCI() + " ");
                if (i % 2 == 1) {
                    writer.write("\n");
                }
            }
            writer.write("\n");
        }
        
        updateStats(gameState);
    }
    
    public static void autoSaveGame(GameState gameState) throws IOException {
        Path tempFile = Paths.get(TEMP_DIR, "autosave.txt");
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile.toFile()))) {
            // Write game state
            writer.write("VS_ENGINE:" + gameState.isVsEngine() + "\n");
            writer.write("ENGINE_LEVEL:" + gameState.getEngineLevel() + "\n");
            writer.write("PLAYER_COLOR:" + gameState.getPlayerColor() + "\n");
            writer.write("CURRENT_PLAYER:" + gameState.getCurrentPlayer() + "\n");
            writer.write("WHITE_TIME:" + gameState.getWhiteTimeRemaining() + "\n");
            writer.write("BLACK_TIME:" + gameState.getBlackTimeRemaining() + "\n");
            writer.write("START_TIME:" + gameState.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "\n");
            writer.write("STATUS:" + gameState.getStatus() + "\n");
            writer.write("MOVES:" + gameState.toUCI() + "\n");
        }
    }
    
    public static GameState loadAutoSavedGame() throws IOException {
        Path tempFile = Paths.get(TEMP_DIR, "autosave.txt");
        if (!Files.exists(tempFile)) {
            return null;
        }
        
        GameState gameState = new GameState();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(tempFile.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length != 2) continue;
                
                String key = parts[0];
                String value = parts[1];
                
                switch (key) {
                    case "VS_ENGINE" -> gameState.setVsEngine(Boolean.parseBoolean(value));
                    case "ENGINE_LEVEL" -> gameState.setEngineLevel(Integer.parseInt(value));
                    case "PLAYER_COLOR" -> gameState.setPlayerColor(PieceColor.valueOf(value));
                    case "WHITE_TIME" -> gameState.setWhiteTimeRemaining(Long.parseLong(value));
                    case "BLACK_TIME" -> gameState.setBlackTimeRemaining(Long.parseLong(value));
                    case "STATUS" -> gameState.setStatus(GameStatus.valueOf(value));
                    case "MOVES" -> {
                        if (!value.isEmpty()) {
                            String[] moves = value.split(" ");
                            for (String moveUci : moves) {
                                applyUCIMove(gameState, moveUci);
                            }
                        }
                    }
                }
            }
        }
        
        return gameState;
    }
    
    public static void deleteAutoSave() {
        try {
            Path tempFile = Paths.get(TEMP_DIR, "autosave.txt");
            Files.deleteIfExists(tempFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static boolean hasAutoSavedGame() {
        return Files.exists(Paths.get(TEMP_DIR, "autosave.txt"));
    }
    
    public static List<String> getSavedGamesList() throws IOException {
        List<String> games = new ArrayList<>();
        
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(DATA_DIR), "*.txt")) {
            for (Path path : stream) {
                games.add(path.getFileName().toString());
            }
        }
        
        return games;
    }
    
    public static GameState loadGame(String fileName) throws IOException {
        Path filePath = Paths.get(DATA_DIR, fileName);
        GameState gameState = new GameState();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath.toFile()))) {
            String line;
            boolean inMoves = false;
            
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("[Moves]")) {
                    inMoves = true;
                    continue;
                }
                
                if (inMoves && !line.trim().isEmpty()) {
                    // Parse moves
                    String[] tokens = line.split("\\s+");
                    for (String token : tokens) {
                        if (!token.matches("\\d+\\.")) { // Skip move numbers
                            applyUCIMove(gameState, token);
                        }
                    }
                } else if (line.startsWith("[EngineLevel")) {
                    String value = line.substring(line.indexOf("\"") + 1, line.lastIndexOf("\""));
                    gameState.setEngineLevel(Integer.parseInt(value));
                    gameState.setVsEngine(true);
                }
            }
        }
        
        return gameState;
    }
    
    private static void applyUCIMove(GameState gameState, String uciMove) {
        if (uciMove.length() < 4) return;
        
        Position from = Position.fromAlgebraic(uciMove.substring(0, 2));
        Position to = Position.fromAlgebraic(uciMove.substring(2, 4));
        
        if (from == null || to == null) return;
        
        ChessBoard board = gameState.getBoard();
        ChessPiece piece = board.getPiece(from);
        if (piece == null) return;
        
        ChessPiece captured = board.getPiece(to);
        
        // Handle promotion
        PieceType promotionType = null;
        if (uciMove.length() == 5) {
            char promChar = uciMove.charAt(4);
            promotionType = switch (promChar) {
                case 'q' -> PieceType.QUEEN;
                case 'r' -> PieceType.ROOK;
                case 'b' -> PieceType.BISHOP;
                case 'n' -> PieceType.KNIGHT;
                default -> null;
            };
        }
        
        Move move = new Move(from, to, piece, captured, false, false, promotionType);
        
        // Apply move
        board.setPiece(to, piece);
        board.setPiece(from, null);
        piece.setPosition(to);
        
        if (captured != null) {
            board.removePiece(to);
        }
        
        gameState.addMove(move);
        gameState.switchPlayer();
    }
    
    private static void updateStats(GameState gameState) throws IOException {
        Path statsPath = Paths.get(STATS_FILE);
        
        // Load existing stats
        int totalGames = 0;
        int wins = 0;
        int losses = 0;
        int draws = 0;
        
        if (Files.exists(statsPath)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(statsPath.toFile()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(":");
                    if (parts.length == 2) {
                        int value = Integer.parseInt(parts[1].trim());
                        switch (parts[0].trim()) {
                            case "TOTAL_GAMES" -> totalGames = value;
                            case "WINS" -> wins = value;
                            case "LOSSES" -> losses = value;
                            case "DRAWS" -> draws = value;
                        }
                    }
                }
            }
        }
        
        // Update stats
        totalGames++;
        
        if (gameState.isVsEngine()) {
            PieceColor playerColor = gameState.getPlayerColor();
            GameStatus status = gameState.getStatus();
            
            if ((status == GameStatus.CHECKMATE_WHITE && playerColor == PieceColor.WHITE) ||
                (status == GameStatus.CHECKMATE_BLACK && playerColor == PieceColor.BLACK)) {
                wins++;
            } else if ((status == GameStatus.CHECKMATE_WHITE && playerColor == PieceColor.BLACK) ||
                       (status == GameStatus.CHECKMATE_BLACK && playerColor == PieceColor.WHITE)) {
                losses++;
            } else if (status == GameStatus.STALEMATE || status == GameStatus.DRAW_BY_AGREEMENT ||
                       status == GameStatus.DRAW_BY_REPETITION || status == GameStatus.DRAW_BY_50_MOVE_RULE) {
                draws++;
            }
        }
        
        // Save updated stats
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(statsPath.toFile()))) {
            writer.write("TOTAL_GAMES: " + totalGames + "\n");
            writer.write("WINS: " + wins + "\n");
            writer.write("LOSSES: " + losses + "\n");
            writer.write("DRAWS: " + draws + "\n");
        }
    }
    
    public static String getStats() throws IOException {
        Path statsPath = Paths.get(STATS_FILE);
        
        if (!Files.exists(statsPath)) {
            return "No games played yet.";
        }
        
        StringBuilder stats = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(statsPath.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                stats.append(line).append("\n");
            }
        }
        
        return stats.toString();
    }
    
    private static String getResultString(GameStatus status) {
        return switch (status) {
            case CHECKMATE_WHITE -> "1-0";
            case CHECKMATE_BLACK -> "0-1";
            case STALEMATE, DRAW_BY_AGREEMENT, DRAW_BY_REPETITION, DRAW_BY_50_MOVE_RULE -> "1/2-1/2";
            case RESIGNED_WHITE, TIME_OUT_WHITE -> "0-1";
            case RESIGNED_BLACK, TIME_OUT_BLACK -> "1-0";
            default -> "*";
        };
    }
}
