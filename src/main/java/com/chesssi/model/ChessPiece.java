package com.chesssi.model;

public class ChessPiece {
    private final PieceType type;
    private final PieceColor color;
    private Position position;
    private boolean hasMoved;
    
    public ChessPiece(PieceType type, PieceColor color, Position position) {
        this.type = type;
        this.color = color;
        this.position = position;
        this.hasMoved = false;
    }
    
    public PieceType getType() {
        return type;
    }
    
    public PieceColor getColor() {
        return color;
    }
    
    public Position getPosition() {
        return position;
    }
    
    public void setPosition(Position position) {
        this.position = position;
        this.hasMoved = true;
    }
    
    public boolean hasMoved() {
        return hasMoved;
    }
    
    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }
    
    public String getUnicode() {
        return switch (type) {
            case KING -> color == PieceColor.WHITE ? "♔" : "♚";
            case QUEEN -> color == PieceColor.WHITE ? "♕" : "♛";
            case ROOK -> color == PieceColor.WHITE ? "♖" : "♜";
            case BISHOP -> color == PieceColor.WHITE ? "♗" : "♝";
            case KNIGHT -> color == PieceColor.WHITE ? "♘" : "♞";
            case PAWN -> color == PieceColor.WHITE ? "♙" : "♟";
        };
    }
    
    /**
     * Get the image path for this piece
     * @return the resource path to the piece image
     */
    public String getImagePath() {
        String prefix = color == PieceColor.WHITE ? "w_" : "b_";
        String pieceName = switch (type) {
            case KING -> "King";
            case QUEEN -> "Queen";
            case ROOK -> "Rook";
            case BISHOP -> "Bishop";
            case KNIGHT -> "Knight";
            case PAWN -> "Pawn";
        };
        return "imgs/ChessAssets/" + prefix + pieceName + ".png";
    }
    
    @Override
    public String toString() {
        return color + " " + type + " at " + position;
    }
}
