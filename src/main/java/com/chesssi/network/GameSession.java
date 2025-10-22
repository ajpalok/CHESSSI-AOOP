package com.chesssi.network;

import javafx.application.Platform;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Manages a peer-to-peer game session over TCP
 */
public class GameSession {
    private static final int DEFAULT_PORT = 4447;
    private static final int CONNECTION_TIMEOUT = 10000; // 10 seconds
    private static final int PING_INTERVAL_MS = 5000; // 5 seconds
    private static final int TIMEOUT_MS = 15000; // 15 seconds
    
    private final String localPlayerId;
    private final String localPlayerName;
    private final boolean isHost;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private ServerSocket serverSocket;
    
    private final AtomicBoolean running;
    private final ExecutorService executor;
    
    private Consumer<NetworkMessage> messageHandler;
    private Consumer<Exception> errorHandler;
    private Runnable disconnectHandler;
    
    private long lastPingReceived;
    
    /**
     * Create a game session
     */
    public GameSession(String playerId, String playerName, boolean isHost) {
        this.localPlayerId = playerId;
        this.localPlayerName = playerName;
        this.isHost = isHost;
        this.running = new AtomicBoolean(false);
        this.executor = Executors.newCachedThreadPool();
        this.lastPingReceived = System.currentTimeMillis();
    }
    
    /**
     * Host a game session (create server socket)
     */
    public void hostGame() throws IOException {
        if (running.get()) {
            throw new IllegalStateException("Session already running");
        }
        
        System.out.println("Hosting game on port " + DEFAULT_PORT);
        serverSocket = new ServerSocket(DEFAULT_PORT);
        serverSocket.setSoTimeout(0); // No timeout on accept
        
        executor.submit(() -> {
            try {
                System.out.println("Waiting for opponent to connect...");
                socket = serverSocket.accept();
                socket.setSoTimeout(CONNECTION_TIMEOUT);
                
                setupStreams();
                startSession();
                
                System.out.println("Opponent connected: " + socket.getInetAddress().getHostAddress());
                
            } catch (IOException e) {
                handleError(e);
            }
        });
    }
    
    /**
     * Join a game session (connect to host)
     */
    public void joinGame(String hostAddress) throws IOException {
        joinGame(hostAddress, DEFAULT_PORT);
    }
    
    /**
     * Join a game session with specific port
     */
    public void joinGame(String hostAddress, int port) throws IOException {
        if (running.get()) {
            throw new IllegalStateException("Session already running");
        }
        
        System.out.println("Connecting to host at " + hostAddress + ":" + port);
        socket = new Socket();
        socket.connect(new InetSocketAddress(hostAddress, port), CONNECTION_TIMEOUT);
        socket.setSoTimeout(CONNECTION_TIMEOUT);
        
        setupStreams();
        startSession();
        
        System.out.println("Connected to host");
    }
    
    /**
     * Set up input/output streams
     */
    private void setupStreams() throws IOException {
        out = new PrintWriter(
            new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream())
            ),
            true // Auto-flush
        );
        
        in = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );
    }
    
    /**
     * Start the session (begin listening for messages)
     */
    private void startSession() {
        running.set(true);
        lastPingReceived = System.currentTimeMillis();
        
        // Listen for incoming messages
        executor.submit(this::receiveMessages);
        
        // Send ping messages periodically
        executor.submit(this::sendPings);
        
        // Monitor connection timeout
        executor.submit(this::monitorConnection);
    }
    
    /**
     * Send a message to the opponent
     */
    public void sendMessage(NetworkMessage message) {
        if (!running.get() || out == null) {
            System.err.println("Cannot send message: session not active");
            return;
        }
        
        message.setSenderId(localPlayerId);
        message.setSenderName(localPlayerName);
        
        String json = message.toJson();
        out.println(json);
        
        if (out.checkError()) {
            System.err.println("Error sending message");
            handleDisconnect();
        }
    }
    
    /**
     * Send a chess move
     */
    public void sendMove(String fromSquare, String toSquare, String promotion) {
        NetworkMessage message = new NetworkMessage(
            MessageType.MOVE,
            localPlayerId,
            localPlayerName
        );
        message.addData("from", fromSquare);
        message.addData("to", toSquare);
        if (promotion != null) {
            message.addData("promotion", promotion);
        }
        
        sendMessage(message);
    }
    
    /**
     * Send draw offer
     */
    public void sendDrawOffer() {
        sendMessage(new NetworkMessage(MessageType.DRAW_OFFER, localPlayerId, localPlayerName));
    }
    
    /**
     * Accept draw
     */
    public void acceptDraw() {
        sendMessage(new NetworkMessage(MessageType.DRAW_ACCEPT, localPlayerId, localPlayerName));
    }
    
    /**
     * Decline draw
     */
    public void declineDraw() {
        sendMessage(new NetworkMessage(MessageType.DRAW_DECLINE, localPlayerId, localPlayerName));
    }
    
    /**
     * Send resignation
     */
    public void sendResignation() {
        sendMessage(new NetworkMessage(MessageType.RESIGN, localPlayerId, localPlayerName));
    }
    
    /**
     * Send game invitation
     */
    public void sendInvitation(String timeControl) {
        NetworkMessage message = new NetworkMessage(
            MessageType.GAME_INVITE,
            localPlayerId,
            localPlayerName
        );
        message.addData("timeControl", timeControl);
        sendMessage(message);
    }
    
    /**
     * Accept game invitation
     */
    public void acceptInvitation() {
        sendMessage(new NetworkMessage(MessageType.GAME_ACCEPT, localPlayerId, localPlayerName));
    }
    
    /**
     * Decline game invitation
     */
    public void declineInvitation() {
        sendMessage(new NetworkMessage(MessageType.GAME_DECLINE, localPlayerId, localPlayerName));
    }
    
    /**
     * Receive messages from opponent
     */
    private void receiveMessages() {
        try {
            String line;
            while (running.get() && (line = in.readLine()) != null) {
                try {
                    NetworkMessage message = NetworkMessage.fromJson(line);
                    
                    // Update ping time for PING and PONG messages
                    if (message.getType() == MessageType.PING || message.getType() == MessageType.PONG) {
                        lastPingReceived = System.currentTimeMillis();
                        
                        // Respond to ping
                        if (message.getType() == MessageType.PING) {
                            sendMessage(new NetworkMessage(MessageType.PONG, localPlayerId, localPlayerName));
                        }
                    }
                    
                    // Handle message on JavaFX thread
                    if (messageHandler != null) {
                        Platform.runLater(() -> messageHandler.accept(message));
                    }
                    
                } catch (Exception e) {
                    System.err.println("Error parsing message: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            if (running.get()) {
                System.err.println("Error receiving messages: " + e.getMessage());
                handleDisconnect();
            }
        }
        
        handleDisconnect();
    }
    
    /**
     * Send periodic ping messages
     */
    private void sendPings() {
        while (running.get()) {
            try {
                Thread.sleep(PING_INTERVAL_MS);
                sendMessage(new NetworkMessage(MessageType.PING, localPlayerId, localPlayerName));
            } catch (InterruptedException e) {
                break;
            }
        }
    }
    
    /**
     * Monitor connection timeout
     */
    private void monitorConnection() {
        while (running.get()) {
            try {
                Thread.sleep(1000);
                
                long timeSinceLastPing = System.currentTimeMillis() - lastPingReceived;
                if (timeSinceLastPing > TIMEOUT_MS) {
                    System.err.println("Connection timeout - no response from opponent");
                    handleDisconnect();
                    break;
                }
                
            } catch (InterruptedException e) {
                break;
            }
        }
    }
    
    /**
     * Handle disconnection
     */
    private void handleDisconnect() {
        if (!running.compareAndSet(true, false)) {
            return; // Already disconnected
        }
        
        System.out.println("Disconnected from opponent");
        
        cleanup();
        
        if (disconnectHandler != null) {
            Platform.runLater(disconnectHandler);
        }
    }
    
    /**
     * Handle error
     */
    private void handleError(Exception e) {
        System.err.println("Session error: " + e.getMessage());
        
        if (errorHandler != null) {
            Platform.runLater(() -> errorHandler.accept(e));
        }
    }
    
    /**
     * Close the session
     */
    public void close() {
        running.set(false);
        cleanup();
    }
    
    /**
     * Clean up resources
     */
    private void cleanup() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
            if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close();
        } catch (IOException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
        
        executor.shutdownNow();
    }
    
    // Setters for handlers
    
    public void setMessageHandler(Consumer<NetworkMessage> handler) {
        this.messageHandler = handler;
    }
    
    public void setErrorHandler(Consumer<Exception> handler) {
        this.errorHandler = handler;
    }
    
    public void setDisconnectHandler(Runnable handler) {
        this.disconnectHandler = handler;
    }
    
    // Getters
    
    public boolean isRunning() {
        return running.get();
    }
    
    public boolean isHost() {
        return isHost;
    }
    
    public String getLocalPlayerId() {
        return localPlayerId;
    }
    
    public String getLocalPlayerName() {
        return localPlayerName;
    }
    
    public String getOpponentAddress() {
        if (socket != null && socket.isConnected()) {
            return socket.getInetAddress().getHostAddress();
        }
        return null;
    }
}
