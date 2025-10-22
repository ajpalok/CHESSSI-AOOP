package com.chesssi.model;

public class Move {
    private final Position from;
    private final Position to;
    private final ChessPiece piece;
    private final ChessPiece capturedPiece;
    private final boolean isEnPassant;
    private final boolean isCastling;
    private final PieceType promotionType;
    
    public Move(Position from, Position to, ChessPiece piece, ChessPiece capturedPiece) {
        this(from, to, piece, capturedPiece, false, false, null);
    }
    
    public Move(Position from, Position to, ChessPiece piece, ChessPiece capturedPiece, 
                boolean isEnPassant, boolean isCastling, PieceType promotionType) {
        this.from = from;
        this.to = to;
        this.piece = piece;
        this.capturedPiece = capturedPiece;
        this.isEnPassant = isEnPassant;
        this.isCastling = isCastling;
        this.promotionType = promotionType;
    }
    
    public Position getFrom() {
        return from;
    }
    
    public Position getTo() {
        return to;
    }
    
    public ChessPiece getPiece() {
        return piece;
    }
    
    public ChessPiece getCapturedPiece() {
        return capturedPiece;
    }
    
    public boolean isEnPassant() {
        return isEnPassant;
    }
    
    public boolean isCastling() {
        return isCastling;
    }
    
    public PieceType getPromotionType() {
        return promotionType;
    }
    
    public String toUCI() {
        String uci = from.toAlgebraic() + to.toAlgebraic();
        if (promotionType != null) {
            uci += promotionType.getSymbol().toLowerCase();
        }
        return uci;
    }
    
    @Override
    public String toString() {
        return from.toAlgebraic() + " -> " + to.toAlgebraic();
    }
}
