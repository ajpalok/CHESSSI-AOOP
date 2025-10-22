# CHESSSI - Advanced Chess Game with AI

A beautiful, feature-rich 2D chess game built with JavaFX, featuring single-player mode against the Stockfish engine, with a **warm, modern UI** and comprehensive game management.

## ✨ Latest Updates (v1.2.1)

### 🖼️ Logo Integration
- **CHESSSI.png Logo**: Professional branding in main menu and application icon
- **Application Icon**: Shows in taskbar and window title bar
- **150x150px Display**: High-quality logo presentation

### 🎨 UI Improvements
- **Chess Piece Icon Selection**: Beautiful icon-based color selection with visual feedback
- **Scrollable Game Setup**: Fixed overflow issue with ScrollPane integration
- **Optimized Layout**: Reduced spacing and sizing for better fit
- **Warm Color Scheme**: Professional warm color palette throughout
  - Background: #F4F1DE (Warm Cream)
  - Primary: #E07A5F (Coral)
  - Accents: #81B29A (Sage Green) & #F2CC8F (Golden)

## 🎮 Features

### Game Modes
- **Single Player**: Play against Stockfish AI with 21 difficulty levels (0-20)
- **Visual Color Selection**: Click chess piece icons to choose White, Black, or Random
- **Time Controls**: Multiple time control options (5, 10, 15, 30 minutes, or no limit)

### Visual Features
- **Beautiful Modern UI**: Bootstrap-inspired design with gradient backgrounds
- **Smooth Animations**: Customizable piece movement animations
- **Valid Move Indicators**: Visual highlighting of legal moves
- **Captured Pieces Display**: Real-time display of captured pieces
- **Board Coordinates**: Optional rank and file labels
- **Customizable Colors**: Change board colors and highlights

### Game Features
- **Full Chess Rules**: Complete implementation including:
  - Castling (kingside and queenside)
  - En passant captures
  - Pawn promotion
  - Check and checkmate detection
  - Stalemate detection
- **Move Validation**: Real-time validation preventing illegal moves
- **Game Timer**: Countdown timers for each player

### Data Management
- **Auto-Save**: Games are automatically saved every 10 seconds
- **Save/Load Games**: Save games at any time and load them later
- **Game History**: All games saved in UCI format
- **Statistics Tracking**: Track wins, losses, draws, and total games played
- **Crash Recovery**: Automatically recover from unexpected closures

### Settings
- **Animation Speed**: Adjust piece movement animation speed (100-1000ms)
- **Board Appearance**: Customize light/dark square colors
- **Highlight Colors**: Change valid move highlight colors
- **Display Options**: Toggle valid move indicators and coordinates
- **Default Time Control**: Set your preferred time control

## 📁 Project Structure

```
CHESSSI/
├── src/main/java/com/chesssi/
│   ├── ChessApplication.java          # Main application entry
│   ├── controller/                     # UI Controllers
│   │   ├── MainMenuController.java
│   │   ├── GameSetupController.java
│   │   ├── GameBoardController.java
│   │   ├── SettingsController.java
│   │   └── LoadGameController.java
│   ├── model/                          # Game models
│   │   ├── ChessBoard.java
│   │   ├── ChessPiece.java
│   │   ├── Position.java
│   │   ├── Move.java
│   │   ├── GameState.java
│   │   ├── PieceType.java
│   │   ├── PieceColor.java
│   │   └── GameStatus.java
│   ├── engine/                         # Game logic
│   │   ├── StockfishEngine.java
│   │   └── MoveValidator.java
│   └── service/                        # Business services
│       ├── GameDataService.java
│       └── SettingsService.java
├── src/main/resources/com/chesssi/
│   ├── views/                          # FXML views
│   │   ├── main-menu.fxml
│   │   ├── game-setup.fxml
│   │   ├── game-board.fxml
│   │   ├── settings.fxml
│   │   └── load-game.fxml
│   └── styles/
│       └── chess-style.css             # Modern CSS styling
├── lib/
│   └── stockfish.exe                   # Stockfish chess engine
├── data/                               # Game data (auto-created)
│   ├── games/                          # Saved games
│   ├── temp/                           # Auto-save files
│   ├── settings.properties             # User settings
│   └── stats.txt                       # Player statistics
└── pom.xml                             # Maven configuration
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Stockfish engine (included in `lib/stockfish.exe`)

### Running the Application

#### Option 1: Using Maven
```bash
mvn clean javafx:run
```

#### Option 2: Using Maven Wrapper (Windows)
```bash
mvnw.cmd clean javafx:run
```

#### Option 3: Using Maven Wrapper (Linux/Mac)
```bash
./mvnw clean javafx:run
```

### Building the Application
```bash
mvn clean package
```

## 🎯 How to Play

### Starting a New Game
1. Click **New Game** from the main menu
2. Choose **Single Player** mode
3. Select your color (White, Black, or Random)
4. Adjust the engine difficulty level (0-20)
5. Choose your time control
6. Click **Start Game**

### Playing the Game
- **Click** on a piece to select it
- **Valid moves** will be highlighted (if enabled in settings)
- **Click** on a highlighted square to move
- **Click** elsewhere to deselect

### Game Controls
- **Save Game**: Save your current game with a custom name
- **Offer Draw**: Offer a draw to end the game
- **Resign**: Resign from the current game
- **Menu**: Return to main menu (game is auto-saved)

### Special Moves
- **Castling**: Click your king and then the target square (2 squares away)
- **En Passant**: Click your pawn and then the target square
- **Promotion**: When a pawn reaches the end, choose promotion piece

## 🎨 Customization

### Changing Settings
1. Click **Settings** from the main menu
2. Adjust:
   - Animation speed
   - Board colors (light/dark squares)
   - Highlight colors
   - Display options
   - Default time control
3. Click **Save Settings**

### Keyboard Shortcuts
- Currently all interactions are mouse-based

## 💾 Save Files

### Game Files
- Location: `data/games/`
- Format: UCI notation with metadata
- Naming: `game_YYYYMMDD_HHMMSS.txt`

### Auto-Save
- Location: `data/temp/autosave.txt`
- Frequency: Every 10 seconds
- Recovery: Automatic on restart

### Statistics
- Location: `data/stats.txt`
- Tracks: Total games, wins, losses, draws

## 🔧 Technical Details

### Technologies Used
- **JavaFX 17**: UI framework
- **BootstrapFX**: CSS styling framework
- **Stockfish**: Chess engine for AI
- **Maven**: Build and dependency management

### Architecture
- **MVC Pattern**: Separation of concerns
- **Service Layer**: Business logic abstraction
- **UCI Protocol**: Communication with Stockfish
- **Reactive UI**: Event-driven design

### Performance
- **Smooth Animations**: 60 FPS rendering
- **Fast Move Validation**: Optimized algorithms
- **Engine Response**: Configurable think time
- **Memory Efficient**: Minimal object creation

## 🐛 Known Issues & Limitations

1. **Stockfish Path**: Hardcoded to `lib/stockfish.exe` (Windows)
2. **Multiplayer**: Local multiplayer not fully implemented yet
3. **Sound Effects**: Sound system defined but not implemented
4. **Network Play**: Peer-to-peer multiplayer planned for future
5. **Move History UI**: Move list display not yet implemented

## 🔮 Future Enhancements

- [ ] Network multiplayer support
- [ ] Move history panel with notation
- [ ] Game analysis with engine evaluation
- [ ] Opening book suggestions
- [ ] Puzzle mode
- [ ] Player profiles and ratings
- [ ] Game replay with step-through
- [ ] Export to PGN format
- [ ] Sound effects for moves
- [ ] 3D board option

## 📝 License

This project is for educational purposes. Stockfish is licensed under GPL v3.

## 👥 Credits

- **Chess Engine**: Stockfish
- **UI Framework**: JavaFX
- **Styling**: BootstrapFX
- **Chess Pieces**: Unicode symbols

## 🆘 Troubleshooting

### Issue: Game won't start
- Ensure Java 17+ is installed
- Check that `lib/stockfish.exe` exists
- Verify JavaFX is properly configured

### Issue: Engine not responding
- Check Stockfish executable path
- Verify Stockfish is compatible with your system
- Try different engine level

### Issue: Save files not found
- Check `data/` directory exists
- Verify file permissions
- Look for error messages in console

## 📧 Support

For issues and questions, please check the project documentation or create an issue in the repository.

---

**Enjoy your game! ♟️**
