package com.chesssi.engine;

import com.chesssi.model.*;

import java.util.ArrayList;
import java.util.List;

public class MoveValidator {
    
    public static List<Position> getValidMoves(ChessPiece piece, ChessBoard board, GameState gameState) {
        if (piece == null) return new ArrayList<>();
        
        List<Position> validMoves = new ArrayList<>();
        Position from = piece.getPosition();
        
        // Get all possible moves based on piece type
        List<Position> possibleMoves = getPossibleMoves(piece, board, gameState);
        
        // Filter out moves that would leave king in check
        for (Position to : possibleMoves) {
            if (isValidMove(from, to, board, piece.getColor())) {
                validMoves.add(to);
            }
        }
        
        return validMoves;
    }
    
    private static List<Position> getPossibleMoves(ChessPiece piece, ChessBoard board, GameState gameState) {
        return switch (piece.getType()) {
            case PAWN -> getPawnMoves(piece, board, gameState);
            case ROOK -> getRookMoves(piece, board);
            case KNIGHT -> getKnightMoves(piece, board);
            case BISHOP -> getBishopMoves(piece, board);
            case QUEEN -> getQueenMoves(piece, board);
            case KING -> getKingMoves(piece, board);
        };
    }
    
    private static List<Position> getPawnMoves(ChessPiece pawn, ChessBoard board, GameState gameState) {
        List<Position> moves = new ArrayList<>();
        Position pos = pawn.getPosition();
        int direction = pawn.getColor() == PieceColor.WHITE ? -1 : 1;
        int startRow = pawn.getColor() == PieceColor.WHITE ? 6 : 1;
        
        // Move forward one square
        Position forward = new Position(pos.getRow() + direction, pos.getCol());
        if (forward.isValid() && board.getPiece(forward) == null) {
            moves.add(forward);
            
            // Move forward two squares from starting position
            if (pos.getRow() == startRow) {
                Position doubleForward = new Position(pos.getRow() + 2 * direction, pos.getCol());
                if (board.getPiece(doubleForward) == null) {
                    moves.add(doubleForward);
                }
            }
        }
        
        // Capture diagonally
        int[] colOffsets = {-1, 1};
        for (int colOffset : colOffsets) {
            Position diagonal = new Position(pos.getRow() + direction, pos.getCol() + colOffset);
            if (diagonal.isValid()) {
                ChessPiece target = board.getPiece(diagonal);
                if (target != null && target.getColor() != pawn.getColor()) {
                    moves.add(diagonal);
                }
                
                // En passant
                Position enPassantTarget = board.getEnPassantTarget();
                if (enPassantTarget != null && diagonal.equals(enPassantTarget)) {
                    moves.add(diagonal);
                }
            }
        }
        
        return moves;
    }
    
    private static List<Position> getRookMoves(ChessPiece rook, ChessBoard board) {
        List<Position> moves = new ArrayList<>();
        Position pos = rook.getPosition();
        
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        addLinearMoves(moves, pos, board, rook.getColor(), directions);
        
        return moves;
    }
    
    private static List<Position> getBishopMoves(ChessPiece bishop, ChessBoard board) {
        List<Position> moves = new ArrayList<>();
        Position pos = bishop.getPosition();
        
        int[][] directions = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        addLinearMoves(moves, pos, board, bishop.getColor(), directions);
        
        return moves;
    }
    
    private static List<Position> getQueenMoves(ChessPiece queen, ChessBoard board) {
        List<Position> moves = new ArrayList<>();
        Position pos = queen.getPosition();
        
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        addLinearMoves(moves, pos, board, queen.getColor(), directions);
        
        return moves;
    }
    
    private static List<Position> getKnightMoves(ChessPiece knight, ChessBoard board) {
        List<Position> moves = new ArrayList<>();
        Position pos = knight.getPosition();
        
        int[][] offsets = {{-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}};
        
        for (int[] offset : offsets) {
            Position newPos = new Position(pos.getRow() + offset[0], pos.getCol() + offset[1]);
            if (newPos.isValid()) {
                ChessPiece target = board.getPiece(newPos);
                if (target == null || target.getColor() != knight.getColor()) {
                    moves.add(newPos);
                }
            }
        }
        
        return moves;
    }
    
    private static List<Position> getKingMoves(ChessPiece king, ChessBoard board) {
        List<Position> moves = new ArrayList<>();
        Position pos = king.getPosition();
        
        int[][] offsets = {{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}};
        
        for (int[] offset : offsets) {
            Position newPos = new Position(pos.getRow() + offset[0], pos.getCol() + offset[1]);
            if (newPos.isValid()) {
                ChessPiece target = board.getPiece(newPos);
                if (target == null || target.getColor() != king.getColor()) {
                    moves.add(newPos);
                }
            }
        }
        
        // Castling
        if (!king.hasMoved()) {
            // King side castling
            ChessPiece kingSideRook = board.getPiece(new Position(pos.getRow(), 7));
            if (kingSideRook != null && !kingSideRook.hasMoved()) {
                if (board.getPiece(new Position(pos.getRow(), 5)) == null &&
                    board.getPiece(new Position(pos.getRow(), 6)) == null) {
                    moves.add(new Position(pos.getRow(), 6));
                }
            }
            
            // Queen side castling
            ChessPiece queenSideRook = board.getPiece(new Position(pos.getRow(), 0));
            if (queenSideRook != null && !queenSideRook.hasMoved()) {
                if (board.getPiece(new Position(pos.getRow(), 1)) == null &&
                    board.getPiece(new Position(pos.getRow(), 2)) == null &&
                    board.getPiece(new Position(pos.getRow(), 3)) == null) {
                    moves.add(new Position(pos.getRow(), 2));
                }
            }
        }
        
        return moves;
    }
    
    private static void addLinearMoves(List<Position> moves, Position from, ChessBoard board, 
                                      PieceColor color, int[][] directions) {
        for (int[] direction : directions) {
            int row = from.getRow() + direction[0];
            int col = from.getCol() + direction[1];
            
            while (row >= 0 && row < 8 && col >= 0 && col < 8) {
                Position pos = new Position(row, col);
                ChessPiece target = board.getPiece(pos);
                
                if (target == null) {
                    moves.add(pos);
                } else {
                    if (target.getColor() != color) {
                        moves.add(pos);
                    }
                    break;
                }
                
                row += direction[0];
                col += direction[1];
            }
        }
    }
    
    public static boolean isValidMove(Position from, Position to, ChessBoard board, PieceColor playerColor) {
        ChessPiece piece = board.getPiece(from);
        if (piece == null || piece.getColor() != playerColor) {
            return false;
        }
        
        // Simulate the move
        ChessBoard testBoard = board.copy();
        ChessPiece testPiece = testBoard.getPiece(from);
        ChessPiece captured = testBoard.getPiece(to);
        
        testBoard.setPiece(to, testPiece);
        testBoard.setPiece(from, null);
        testPiece.setPosition(to);
        
        // Check if king is in check after the move
        return !isKingInCheck(testBoard, playerColor);
    }
    
    public static boolean isKingInCheck(ChessBoard board, PieceColor kingColor) {
        Position kingPos = board.getKingPosition(kingColor);
        if (kingPos == null) return false;
        
        // Check if any opponent piece can attack the king
        PieceColor opponentColor = kingColor.opposite();
        List<ChessPiece> opponentPieces = board.getAllPieces(opponentColor);
        
        for (ChessPiece piece : opponentPieces) {
            List<Position> attacks = getPossibleMoves(piece, board, null);
            if (attacks.contains(kingPos)) {
                return true;
            }
        }
        
        return false;
    }
    
    public static boolean isCheckmate(ChessBoard board, PieceColor color, GameState gameState) {
        if (!isKingInCheck(board, color)) {
            return false;
        }
        
        // Check if there are any valid moves
        List<ChessPiece> pieces = board.getAllPieces(color);
        for (ChessPiece piece : pieces) {
            List<Position> validMoves = getValidMoves(piece, board, gameState);
            if (!validMoves.isEmpty()) {
                return false;
            }
        }
        
        return true;
    }
    
    public static boolean isStalemate(ChessBoard board, PieceColor color, GameState gameState) {
        if (isKingInCheck(board, color)) {
            return false;
        }
        
        // Check if there are any valid moves
        List<ChessPiece> pieces = board.getAllPieces(color);
        for (ChessPiece piece : pieces) {
            List<Position> validMoves = getValidMoves(piece, board, gameState);
            if (!validMoves.isEmpty()) {
                return false;
            }
        }
        
        return true;
    }
}
