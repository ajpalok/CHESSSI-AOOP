package com.chesssi.network;

/**
 * Enum representing different types of network messages for chess multiplayer.
 */
public enum MessageType {
    // Discovery messages
    PLAYER_ANNOUNCE,      // Announce presence on network
    PLAYER_QUERY,         // Query for available players
    
    // Game setup messages
    GAME_INVITE,          // Invite another player to a game
    GAME_ACCEPT,          // Accept a game invitation
    GAME_DECLINE,         // Decline a game invitation
    JOIN_BY_CODE,         // Join a game using a code
    GAME_START,           // Signal that game is starting
    
    // Gameplay messages
    MOVE,                 // Send a chess move
    DRAW_OFFER,           // Offer a draw
    DRAW_ACCEPT,          // Accept draw offer
    DRAW_DECLINE,         // Decline draw offer
    RESIGN,               // Player resigns
    
    // Synchronization messages
    GAME_STATE_SYNC,      // Synchronize game state
    PING,                 // Keep-alive ping
    PONG,                 // Keep-alive pong response
    
    // Connection messages
    DISCONNECT,           // Player disconnecting
    RECONNECT,            // Player reconnecting
    ERROR                 // Error message
}
