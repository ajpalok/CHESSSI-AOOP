package com.chesssi.controller;

import com.chesssi.ChessApplication;
import com.chesssi.engine.MoveValidator;
import com.chesssi.engine.StockfishEngine;
import com.chesssi.model.*;
import com.chesssi.service.GameDataService;
import com.chesssi.service.SettingsService;
import com.chesssi.service.UserService;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GameBoardController {
    
    @FXML
    private GridPane chessBoard;
    
    @FXML
    private VBox whiteCapturedBox;
    
    @FXML
    private VBox blackCapturedBox;
    
    @FXML
    private Label whiteTimerLabel;
    
    @FXML
    private Label blackTimerLabel;
    
    @FXML
    private Label statusLabel;
    
    @FXML
    private Button resignButton;
    
    @FXML
    private Button drawButton;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button menuButton;
    
    private GameState gameState;
    private StockfishEngine engine;
    private final StackPane[][] boardSquares = new StackPane[8][8];
    private Position selectedPosition;
    private List<Position> validMoves = new ArrayList<>();
    private Timeline whiteTimer;
    private Timeline blackTimer;
    private boolean isAnimating = false;
    private long gameStartTime;
    
    @FXML
    public void initialize() {
        createChessBoard();
        gameStartTime = Instant.now().getEpochSecond();
    }
    
    public void initializeGame(GameState gameState) {
        this.gameState = gameState;
        
        // Initialize engine if playing vs computer
        if (gameState.isVsEngine()) {
            try {
                engine = new StockfishEngine("lib/stockfish.exe");
                engine.start();
                engine.setSkillLevel(gameState.getEngineLevel());
            } catch (IOException e) {
                e.printStackTrace();
                showError("Engine Error", "Failed to start Stockfish engine.");
                return;
            }
        }
        
        updateBoard();
        updateStatus();
        startTimers();
        
        // If engine plays white, make first move
        if (gameState.isVsEngine() && gameState.getPlayerColor() == PieceColor.BLACK) {
            makeEngineMove();
        }
        
        // Start autosave
    }
    
    /**
     * Set network mode for multiplayer games
     * @param networkMode true if this is a network game
     * @param isHost true if this player is the host
     */
    public void setNetworkMode(boolean networkMode, boolean isHost) {
        // Initialize default game state for network mode
        GameState gameState = new GameState();
        gameState.setVsEngine(false);
        gameState.setPlayerColor(isHost ? PieceColor.WHITE : PieceColor.BLACK);
        gameState.setWhiteTimeRemaining(600); // Default 10 minutes
        gameState.setBlackTimeRemaining(600);
        
        this.gameState = gameState;
        
        updateBoard();
        updateStatus();
        startTimers();
        
        // TODO: Set up network message handlers here
        // This will be implemented when integrating NetworkService
    }
    
    public void loadAutoSavedGame() {
        try {
            this.gameState = GameDataService.loadAutoSavedGame();
            if (gameState == null) {
                showError("Load Error", "Failed to load autosaved game.");
                return;
            }
            
            // Validate game state
            if (gameState.getBoard() == null) {
                showError("Load Error", "Invalid game state: board is null.");
                return;
            }
            
            // Initialize engine if playing against it
            if (gameState.isVsEngine()) {
                try {
                    engine = new StockfishEngine("lib/stockfish.exe");
                    engine.start();
                    engine.setSkillLevel(gameState.getEngineLevel());
                    System.out.println("Engine initialized successfully for loaded game");
                } catch (Exception e) {
                    e.printStackTrace();
                    showError("Engine Error", "Failed to start chess engine: " + e.getMessage());
                    return;
                }
            }
            
            // Update UI components
            updateBoard();
            updateStatus();
            startTimers();
            startAutoSave();
            
            System.out.println("Game loaded. Current player: " + gameState.getCurrentPlayer() + 
                             ", Player color: " + gameState.getPlayerColor() +
                             ", Is engine's turn: " + (gameState.getCurrentPlayer() != gameState.getPlayerColor()));
            
            // If it's engine's turn, make engine move after UI is fully initialized
            if (gameState.isVsEngine() && 
                gameState.getStatus() == GameStatus.IN_PROGRESS &&
                gameState.getCurrentPlayer() != gameState.getPlayerColor()) {
                
                System.out.println("Scheduling engine move...");
                // Schedule engine move with proper delay
                new Thread(() -> {
                    try {
                        Thread.sleep(1000); // Give UI time to initialize
                        Platform.runLater(() -> {
                            System.out.println("Making engine move now...");
                            makeEngineMove();
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.err.println("Engine move scheduling interrupted: " + e.getMessage());
                    }
                }).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
            showError("Load Error", "Failed to load autosaved game: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Load Error", "Unexpected error loading game: " + e.getMessage());
        }
    }
    
    private void createChessBoard() {
        chessBoard.getChildren().clear();
        
        String lightColor = SettingsService.getBoardLightColor();
        String darkColor = SettingsService.getBoardDarkColor();
        
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane square = new StackPane();
                square.setPrefSize(80, 80);
                
                // Set square color
                String color = (row + col) % 2 == 0 ? lightColor : darkColor;
                square.setStyle("-fx-background-color: " + color + ";");
                
                // Add coordinate labels
                if (SettingsService.isShowCoordinates()) {
                    if (col == 0) {
                        Label rankLabel = new Label(String.valueOf(8 - row));
                        rankLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: " + 
                            ((row + col) % 2 == 0 ? darkColor : lightColor) + ";");
                        StackPane.setAlignment(rankLabel, Pos.TOP_LEFT);
                        square.getChildren().add(rankLabel);
                    }
                    if (row == 7) {
                        Label fileLabel = new Label(String.valueOf((char) ('a' + col)));
                        fileLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: " + 
                            ((row + col) % 2 == 0 ? darkColor : lightColor) + ";");
                        StackPane.setAlignment(fileLabel, Pos.BOTTOM_RIGHT);
                        square.getChildren().add(fileLabel);
                    }
                }
                
                final int r = row;
                final int c = col;
                square.setOnMouseClicked(event -> handleSquareClick(r, c));
                
                boardSquares[row][col] = square;
                chessBoard.add(square, col, row);
            }
        }
    }
    
    private void updateBoard() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane square = boardSquares[row][col];
                
                // Clear previous piece
                square.getChildren().removeIf(node -> node instanceof Label);
                
                // Add piece if present
                Position pos = new Position(row, col);
                ChessPiece piece = gameState.getBoard().getPiece(pos);
                if (piece != null) {
                    Label pieceLabel = new Label(piece.getUnicode());
                    pieceLabel.setFont(Font.font("Arial Unicode MS", FontWeight.NORMAL, 48));
                    // White pieces: Coral (#E07A5F), Black pieces: Dark Blue-Gray (#3D405B)
                    pieceLabel.setTextFill(piece.getColor() == PieceColor.WHITE ? 
                        Color.web("#E07A5F") : Color.web("#3D405B"));
                    pieceLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.75), 2, 0.5, 0, 1);");
                    square.getChildren().add(pieceLabel);
                }
            }
        }
        
        updateCapturedPieces();
    }
    
    private void updateCapturedPieces() {
        whiteCapturedBox.getChildren().clear();
        blackCapturedBox.getChildren().clear();
        
        List<ChessPiece> captured = gameState.getBoard().getCapturedPieces();
        for (ChessPiece piece : captured) {
            Label pieceLabel = new Label(piece.getUnicode());
            pieceLabel.setFont(Font.font("Arial Unicode MS", FontWeight.NORMAL, 24));
            // White pieces: Coral (#E07A5F), Black pieces: Dark Blue-Gray (#3D405B)
            pieceLabel.setTextFill(piece.getColor() == PieceColor.WHITE ? 
                Color.web("#E07A5F") : Color.web("#3D405B"));
            pieceLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.75), 1, 0.5, 0, 0.5);");
            
            if (piece.getColor() == PieceColor.WHITE) {
                blackCapturedBox.getChildren().add(pieceLabel);
            } else {
                whiteCapturedBox.getChildren().add(pieceLabel);
            }
        }
    }
    
    private void handleSquareClick(int row, int col) {
        if (isAnimating || gameState.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }
        
        Position clickedPos = new Position(row, col);
        
        // If playing vs engine and it's engine's turn, ignore clicks
        if (gameState.isVsEngine() && gameState.getCurrentPlayer() != gameState.getPlayerColor()) {
            return;
        }
        
        if (selectedPosition == null) {
            // Select piece
            ChessPiece piece = gameState.getBoard().getPiece(clickedPos);
            if (piece != null && piece.getColor() == gameState.getCurrentPlayer()) {
                selectedPosition = clickedPos;
                validMoves = MoveValidator.getValidMoves(piece, gameState.getBoard(), gameState);
                highlightSquares();
            }
        } else {
            // Try to move piece
            if (validMoves.contains(clickedPos)) {
                makeMove(selectedPosition, clickedPos);
            } else {
                // Deselect or select new piece
                ChessPiece piece = gameState.getBoard().getPiece(clickedPos);
                if (piece != null && piece.getColor() == gameState.getCurrentPlayer()) {
                    selectedPosition = clickedPos;
                    validMoves = MoveValidator.getValidMoves(piece, gameState.getBoard(), gameState);
                    highlightSquares();
                } else {
                    clearHighlights();
                    selectedPosition = null;
                    validMoves.clear();
                }
            }
        }
    }
    
    private void makeMove(Position from, Position to) {
        final ChessPiece piece = gameState.getBoard().getPiece(from);
        
        // Add null check to prevent NPE
        if (piece == null) {
            System.err.println("ERROR: No piece at position " + from);
            isAnimating = false;
            return;
        }
        
        final ChessPiece captured = gameState.getBoard().getPiece(to);
        
        // Handle pawn promotion
        PieceType promotionTypeTemp = null;
        if (piece.getType() == PieceType.PAWN) {
            int promotionRank = piece.getColor() == PieceColor.WHITE ? 0 : 7;
            if (to.getRow() == promotionRank) {
                promotionTypeTemp = showPromotionDialog();
            }
        }
        
        final PieceType promotionType = promotionTypeTemp;
        final Move move = new Move(from, to, piece, captured, false, false, promotionType);
        
        // Animate move
        animateMove(from, to, () -> {
            // Add captured piece to captured list BEFORE moving
            if (captured != null) {
                gameState.getBoard().addCapturedPiece(captured);
            }
            
            // Apply move
            gameState.getBoard().setPiece(to, piece);
            gameState.getBoard().setPiece(from, null);
            piece.setPosition(to);
            
            // Handle promotion
            if (promotionType != null) {
                ChessPiece promoted = new ChessPiece(promotionType, piece.getColor(), to);
                promoted.setHasMoved(true);
                gameState.getBoard().setPiece(to, promoted);
            }
            
            // Handle en passant target
            if (piece.getType() == PieceType.PAWN && Math.abs(from.getRow() - to.getRow()) == 2) {
                int epRow = (from.getRow() + to.getRow()) / 2;
                gameState.getBoard().setEnPassantTarget(new Position(epRow, to.getCol()));
            } else {
                gameState.getBoard().setEnPassantTarget(null);
            }
            
            gameState.addMove(move);
            gameState.switchPlayer();
            
            clearHighlights();
            selectedPosition = null;
            validMoves.clear();
            
            updateBoard();
            updateStatus();
            checkGameOver();
            
            // Engine move: only trigger if it's the engine's turn (current player is not the human player's color)
            if (gameState.isVsEngine() 
                    && gameState.getStatus() == GameStatus.IN_PROGRESS
                    && gameState.getCurrentPlayer() != gameState.getPlayerColor()) {
                makeEngineMove();
            }
        });
    }
    
    private void makeEngineMove() {
        if (engine == null || !engine.isRunning()) {
            return;
        }
        
        isAnimating = true;
        
        // Run engine calculation in background
        new Thread(() -> {
            List<String> moves = new ArrayList<>();
            for (Move m : gameState.getMoveHistory()) {
                moves.add(m.toUCI());
            }
            
            // Debug: print move history
            System.out.println("DEBUG: Sending move history to engine: " + moves);
            
            int thinkTime = 1000 + (gameState.getEngineLevel() * 100);
            String bestMove = engine.getBestMove("startpos", moves, thinkTime);
            
            System.out.println("DEBUG: Engine returned move: " + bestMove);
            
            if (bestMove != null) {
                Platform.runLater(() -> {
                    Position from = Position.fromAlgebraic(bestMove.substring(0, 2));
                    Position to = Position.fromAlgebraic(bestMove.substring(2, 4));
                    
                    System.out.println("DEBUG: Attempting to move from " + from + " to " + to);
                    System.out.println("DEBUG: Piece at from position: " + gameState.getBoard().getPiece(from));
                    
                    if (from != null && to != null) {
                        makeMove(from, to);
                    }
                });
            }
        }).start();
    }
    
    private void animateMove(Position from, Position to, Runnable onComplete) {
        final boolean[] animationComplete = {false};
        isAnimating = true;
        
        StackPane fromSquare = boardSquares[from.getRow()][from.getCol()];
        StackPane toSquare = boardSquares[to.getRow()][to.getCol()];
        
        // Get piece Label
        Label foundPieceLabel = null;
        for (javafx.scene.Node node : fromSquare.getChildren()) {
            if (node instanceof Label) {
                foundPieceLabel = (Label) node;
                break;
            }
        }
        
        if (foundPieceLabel == null) {
            isAnimating = false;
            onComplete.run();
            return;
        }
        
        // Create animation - make final for lambda
        final Label pieceLabel = foundPieceLabel;
        
        // Bring piece to front during animation (fix z-index issue)
        pieceLabel.toFront();
        fromSquare.toFront();
        
        TranslateTransition transition = new TranslateTransition(
            Duration.millis(SettingsService.getAnimationSpeed()), 
            pieceLabel
        );
        
        double deltaX = (to.getCol() - from.getCol()) * 80;
        double deltaY = (to.getRow() - from.getRow()) * 80;
        
        transition.setByX(deltaX);
        transition.setByY(deltaY);
        
        transition.setOnFinished(event -> {
            pieceLabel.setTranslateX(0);
            pieceLabel.setTranslateY(0);
            if (!animationComplete[0]) {
                animationComplete[0] = true;
                isAnimating = false;
                onComplete.run();
            }
        });
        
        transition.play();
    }
    
    private void highlightSquares() {
        clearHighlights();
        
        // Highlight selected square
        if (selectedPosition != null) {
            boardSquares[selectedPosition.getRow()][selectedPosition.getCol()]
                .setStyle(boardSquares[selectedPosition.getRow()][selectedPosition.getCol()]
                    .getStyle() + "-fx-border-color: yellow; -fx-border-width: 3;");
        }
        
        // Highlight valid moves
        if (SettingsService.isShowValidMoves()) {
            String highlightColor = SettingsService.getBoardHighlightColor();
            for (Position pos : validMoves) {
                StackPane square = boardSquares[pos.getRow()][pos.getCol()];
                
                // Add circle indicator
                Circle indicator = new Circle(10);
                indicator.setFill(Color.web(highlightColor));
                indicator.setOpacity(0.6);
                square.getChildren().add(indicator);
            }
        }
    }
    
    private void clearHighlights() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane square = boardSquares[row][col];
                
                // Remove highlight border
                String color = (row + col) % 2 == 0 ? 
                    SettingsService.getBoardLightColor() : SettingsService.getBoardDarkColor();
                square.setStyle("-fx-background-color: " + color + ";");
                
                // Remove circle indicators
                square.getChildren().removeIf(node -> node instanceof Circle);
            }
        }
    }
    
    private void updateStatus() {
        String status = gameState.getCurrentPlayer() == PieceColor.WHITE ? 
            "White to move" : "Black to move";
        
        if (MoveValidator.isKingInCheck(gameState.getBoard(), gameState.getCurrentPlayer())) {
            status += " - CHECK!";
        }
        
        statusLabel.setText(status);
    }
    
    private void checkGameOver() {
        PieceColor current = gameState.getCurrentPlayer();
        
        if (MoveValidator.isCheckmate(gameState.getBoard(), current, gameState)) {
            gameState.setStatus(current == PieceColor.WHITE ? 
                GameStatus.CHECKMATE_BLACK : GameStatus.CHECKMATE_WHITE);
            
            // Determine outcome for player
            boolean playerWon = (gameState.isVsEngine() && 
                ((current == PieceColor.WHITE && gameState.getPlayerColor() == PieceColor.BLACK) ||
                 (current == PieceColor.BLACK && gameState.getPlayerColor() == PieceColor.WHITE)));
            
            showGameEndScreen(playerWon ? GameResult.Outcome.WIN : GameResult.Outcome.LOSS);
        } else if (MoveValidator.isStalemate(gameState.getBoard(), current, gameState)) {
            gameState.setStatus(GameStatus.STALEMATE);
            showGameEndScreen(GameResult.Outcome.DRAW);
        }
    }
    
    private void showGameEndScreen(GameResult.Outcome outcome) {
        stopTimers();
        
        // Calculate game duration
        long gameDuration = Instant.now().getEpochSecond() - gameStartTime;
        
        // Create game result
        GameResult result = new GameResult(
            outcome,
            gameState.getPlayerColor(),
            gameState.isVsEngine() ? gameState.getEngineLevel() : 0,
            gameState.getMoveHistory().size(),
            gameState.getStatus(),
            gameDuration
        );
        
        // Save to user profile
        UserService.addGameResult(result);
        
        // Save game
        try {
            GameDataService.saveGame(gameState, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        cleanupTempFiles();
        
        // Show end screen
        try {
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/game-end.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            GameEndController controller = loader.getController();
            controller.initializeGameEnd(gameState, result);
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void cleanupTempFiles() {
        try {
            GameDataService.deleteAutoSave();
        } catch (Exception e) {
            System.err.println("Failed to cleanup temp files: " + e.getMessage());
        }
    }
    
    private PieceType showPromotionDialog() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Queen", "Queen", "Rook", "Bishop", "Knight");
        dialog.setTitle("Pawn Promotion");
        dialog.setHeaderText("Choose promotion piece");
        dialog.setContentText("Promote to:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            return switch (result.get()) {
                case "Rook" -> PieceType.ROOK;
                case "Bishop" -> PieceType.BISHOP;
                case "Knight" -> PieceType.KNIGHT;
                default -> PieceType.QUEEN;
            };
        }
        return PieceType.QUEEN;
    }
    
    private void startTimers() {
        if (gameState.getWhiteTimeRemaining() == Long.MAX_VALUE) {
            return; // No time limit
        }
        
        whiteTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (gameState.getCurrentPlayer() == PieceColor.WHITE) {
                long time = gameState.getWhiteTimeRemaining() - 1;
                gameState.setWhiteTimeRemaining(time);
                updateTimerDisplay(whiteTimerLabel, time);
                
                if (time <= 0) {
                    gameState.setStatus(GameStatus.TIME_OUT_WHITE);
                    // White timed out - if player is white, they lose
                    boolean playerLost = gameState.getPlayerColor() == PieceColor.WHITE;
                    showGameEndScreen(playerLost ? GameResult.Outcome.LOSS : GameResult.Outcome.WIN);
                }
            }
        }));
        whiteTimer.setCycleCount(Timeline.INDEFINITE);
        
        blackTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (gameState.getCurrentPlayer() == PieceColor.BLACK) {
                long time = gameState.getBlackTimeRemaining() - 1;
                gameState.setBlackTimeRemaining(time);
                updateTimerDisplay(blackTimerLabel, time);
                
                if (time <= 0) {
                    gameState.setStatus(GameStatus.TIME_OUT_BLACK);
                    // Black timed out - if player is black, they lose
                    boolean playerLost = gameState.getPlayerColor() == PieceColor.BLACK;
                    showGameEndScreen(playerLost ? GameResult.Outcome.LOSS : GameResult.Outcome.WIN);
                }
            }
        }));
        blackTimer.setCycleCount(Timeline.INDEFINITE);
        
        whiteTimer.play();
        blackTimer.play();
        
        updateTimerDisplay(whiteTimerLabel, gameState.getWhiteTimeRemaining());
        updateTimerDisplay(blackTimerLabel, gameState.getBlackTimeRemaining());
    }
    
    private void stopTimers() {
        if (whiteTimer != null) whiteTimer.stop();
        if (blackTimer != null) blackTimer.stop();
    }
    
    private void updateTimerDisplay(Label label, long seconds) {
        if (seconds == Long.MAX_VALUE) {
            label.setText("∞");
            return;
        }
        
        long minutes = seconds / 60;
        long secs = seconds % 60;
        label.setText(String.format("%02d:%02d", minutes, secs));
    }
    
    private void startAutoSave() {
        Timeline autoSave = new Timeline(new KeyFrame(Duration.seconds(10), event -> {
            try {
                GameDataService.autoSaveGame(gameState);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }));
        autoSave.setCycleCount(Timeline.INDEFINITE);
        autoSave.play();
    }
    
    @FXML
    private void onResign() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Resign");
        alert.setHeaderText("Are you sure you want to resign?");
        alert.setContentText("This will end the game.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            gameState.setStatus(gameState.getCurrentPlayer() == PieceColor.WHITE ? 
                GameStatus.RESIGNED_WHITE : GameStatus.RESIGNED_BLACK);
            
            // Player resigned = Loss
            showGameEndScreen(GameResult.Outcome.LOSS);
        }
    }
    
    @FXML
    private void onDraw() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Offer Draw");
        alert.setHeaderText("Offer a draw?");
        alert.setContentText("The opponent will be asked to accept or decline.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // In multiplayer, would ask opponent
            // For now, accept automatically
            gameState.setStatus(GameStatus.DRAW_BY_AGREEMENT);
            showGameEndScreen(GameResult.Outcome.DRAW);
        }
    }
    
    @FXML
    private void onSaveGame() {
        TextInputDialog dialog = new TextInputDialog("game_" + 
            java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
        dialog.setTitle("Save Game");
        dialog.setHeaderText("Save current game");
        dialog.setContentText("Filename:");
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(fileName -> {
            try {
                if (!fileName.endsWith(".txt")) {
                    fileName += ".txt";
                }
                GameDataService.saveGame(gameState, fileName);
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Game Saved");
                alert.setContentText("Game saved successfully!");
                alert.showAndWait();
            } catch (IOException e) {
                e.printStackTrace();
                showError("Save Error", "Failed to save game: " + e.getMessage());
            }
        });
    }
    
    @FXML
    private void onMenu() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Return to Menu");
        alert.setHeaderText("Return to main menu?");
        alert.setContentText("The game will be auto-saved.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            stopTimers();
            if (engine != null) {
                engine.stop();
            }
            
            try {
                GameDataService.autoSaveGame(gameState);
                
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
    
    public void cleanup() {
        stopTimers();
        if (engine != null) {
            engine.stop();
        }
        cleanupTempFiles();
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
