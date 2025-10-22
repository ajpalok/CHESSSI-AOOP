package com.chesssi.model;

import java.util.ArrayList;
import java.util.List;

public class ChessBoard {
    private final ChessPiece[][] board;
    private final List<ChessPiece> capturedPieces;
    private Position enPassantTarget;
    
    public ChessBoard() {
        this.board = new ChessPiece[8][8];
        this.capturedPieces = new ArrayList<>();
        initializeBoard();
    }
    
    private void initializeBoard() {
        // Initialize pawns
        for (int col = 0; col < 8; col++) {
            board[1][col] = new ChessPiece(PieceType.PAWN, PieceColor.BLACK, new Position(1, col));
            board[6][col] = new ChessPiece(PieceType.PAWN, PieceColor.WHITE, new Position(6, col));
        }
        
        // Initialize rooks
        board[0][0] = new ChessPiece(PieceType.ROOK, PieceColor.BLACK, new Position(0, 0));
        board[0][7] = new ChessPiece(PieceType.ROOK, PieceColor.BLACK, new Position(0, 7));
        board[7][0] = new ChessPiece(PieceType.ROOK, PieceColor.WHITE, new Position(7, 0));
        board[7][7] = new ChessPiece(PieceType.ROOK, PieceColor.WHITE, new Position(7, 7));
        
        // Initialize knights
        board[0][1] = new ChessPiece(PieceType.KNIGHT, PieceColor.BLACK, new Position(0, 1));
        board[0][6] = new ChessPiece(PieceType.KNIGHT, PieceColor.BLACK, new Position(0, 6));
        board[7][1] = new ChessPiece(PieceType.KNIGHT, PieceColor.WHITE, new Position(7, 1));
        board[7][6] = new ChessPiece(PieceType.KNIGHT, PieceColor.WHITE, new Position(7, 6));
        
        // Initialize bishops
        board[0][2] = new ChessPiece(PieceType.BISHOP, PieceColor.BLACK, new Position(0, 2));
        board[0][5] = new ChessPiece(PieceType.BISHOP, PieceColor.BLACK, new Position(0, 5));
        board[7][2] = new ChessPiece(PieceType.BISHOP, PieceColor.WHITE, new Position(7, 2));
        board[7][5] = new ChessPiece(PieceType.BISHOP, PieceColor.WHITE, new Position(7, 5));
        
        // Initialize queens
        board[0][3] = new ChessPiece(PieceType.QUEEN, PieceColor.BLACK, new Position(0, 3));
        board[7][3] = new ChessPiece(PieceType.QUEEN, PieceColor.WHITE, new Position(7, 3));
        
        // Initialize kings
        board[0][4] = new ChessPiece(PieceType.KING, PieceColor.BLACK, new Position(0, 4));
        board[7][4] = new ChessPiece(PieceType.KING, PieceColor.WHITE, new Position(7, 4));
    }
    
    public ChessPiece getPiece(Position position) {
        if (!position.isValid()) return null;
        return board[position.getRow()][position.getCol()];
    }
    
    public void setPiece(Position position, ChessPiece piece) {
        if (position.isValid()) {
            board[position.getRow()][position.getCol()] = piece;
        }
    }
    
    public void removePiece(Position position) {
        if (position.isValid()) {
            ChessPiece piece = board[position.getRow()][position.getCol()];
            if (piece != null) {
                capturedPieces.add(piece);
            }
            board[position.getRow()][position.getCol()] = null;
        }
    }
    
    public void addCapturedPiece(ChessPiece piece) {
        if (piece != null) {
            capturedPieces.add(piece);
        }
    }
    
    public List<ChessPiece> getCapturedPieces() {
        return new ArrayList<>(capturedPieces);
    }
    
    public Position getEnPassantTarget() {
        return enPassantTarget;
    }
    
    public void setEnPassantTarget(Position enPassantTarget) {
        this.enPassantTarget = enPassantTarget;
    }
    
    public List<ChessPiece> getAllPieces(PieceColor color) {
        List<ChessPiece> pieces = new ArrayList<>();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                ChessPiece piece = board[row][col];
                if (piece != null && piece.getColor() == color) {
                    pieces.add(piece);
                }
            }
        }
        return pieces;
    }
    
    public Position getKingPosition(PieceColor color) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                ChessPiece piece = board[row][col];
                if (piece != null && piece.getType() == PieceType.KING && piece.getColor() == color) {
                    return new Position(row, col);
                }
            }
        }
        return null;
    }
    
    public ChessBoard copy() {
        ChessBoard copy = new ChessBoard();
        
        // Clear the copy board (it was initialized with pieces)
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                copy.board[row][col] = null;
            }
        }
        
        // Clear captured pieces from initialization
        copy.capturedPieces.clear();
        
        // Copy all pieces
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                ChessPiece piece = board[row][col];
                if (piece != null) {
                    ChessPiece newPiece = new ChessPiece(piece.getType(), piece.getColor(), piece.getPosition());
                    newPiece.setHasMoved(piece.hasMoved());
                    copy.board[row][col] = newPiece;
                }
            }
        }
        
        // Copy captured pieces
        copy.capturedPieces.addAll(capturedPieces);
        copy.enPassantTarget = enPassantTarget;
        return copy;
    }
}
