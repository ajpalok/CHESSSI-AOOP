package com.chesssi.network;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.net.*;
import java.util.Enumeration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Discovers other chess players on the local network using UDP multicast
 */
public class PlayerDiscovery {
    private static final String MULTICAST_ADDRESS = "224.0.0.1";
    private static final int MULTICAST_PORT = 4446;
    private static final int MAX_PLAYER_AGE_SECONDS = 15; // Remove players not seen in 15 seconds
    
    private final String localPlayerId;
    private final String localPlayerName;
    private final ObservableList<NetworkPlayer> discoveredPlayers;
    private final AtomicBoolean running;
    
    private MulticastSocket socket;
    private InetAddress group;
    private ScheduledExecutorService executor;
    private String localIP;
    
    public PlayerDiscovery(String playerId, String playerName) {
        this.localPlayerId = playerId;
        this.localPlayerName = playerName;
        this.discoveredPlayers = FXCollections.observableArrayList();
        this.running = new AtomicBoolean(false);
    }
    
    /**
     * Start discovering players on the network
     */
    public void start() {
        if (running.get()) {
            return;
        }
        
        try {
            // Get local IP address
            localIP = getLocalIPAddress();
            
            // Join multicast group
            socket = new MulticastSocket(MULTICAST_PORT);
            group = InetAddress.getByName(MULTICAST_ADDRESS);
            
            // Join the multicast group
            NetworkInterface networkInterface = getActiveNetworkInterface();
            if (networkInterface != null) {
                socket.joinGroup(new InetSocketAddress(group, MULTICAST_PORT), networkInterface);
            } else {
                socket.joinGroup(group);
            }
            
            running.set(true);
            executor = Executors.newScheduledThreadPool(3);
            
            // Announce presence every 5 seconds
            executor.scheduleAtFixedRate(this::announcePresence, 0, 5, TimeUnit.SECONDS);
            
            // Listen for announcements from other players
            executor.submit(this::listenForPlayers);
            
            // Clean up stale players every 10 seconds
            executor.scheduleAtFixedRate(this::removeStalePlayers, 10, 10, TimeUnit.SECONDS);
            
            System.out.println("Player discovery started on " + localIP);
            
        } catch (IOException e) {
            System.err.println("Failed to start player discovery: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Stop discovering players
     */
    public void stop() {
        if (!running.get()) {
            return;
        }
        
        running.set(false);
        
        try {
            if (executor != null) {
                executor.shutdownNow();
            }
            
            if (socket != null && group != null) {
                NetworkInterface networkInterface = getActiveNetworkInterface();
                if (networkInterface != null) {
                    socket.leaveGroup(new InetSocketAddress(group, MULTICAST_PORT), networkInterface);
                } else {
                    socket.leaveGroup(group);
                }
                socket.close();
            }
            
            Platform.runLater(() -> discoveredPlayers.clear());
            
            System.out.println("Player discovery stopped");
            
        } catch (IOException e) {
            System.err.println("Error stopping player discovery: " + e.getMessage());
        }
    }
    
    /**
     * Announce this player's presence on the network
     */
    private void announcePresence() {
        if (!running.get()) return;
        
        try {
            NetworkMessage message = new NetworkMessage(
                MessageType.PLAYER_ANNOUNCE,
                localPlayerId,
                localPlayerName
            );
            message.addData("ip", localIP);
            message.addData("port", 4447);
            
            String json = message.toJson();
            byte[] data = json.getBytes();
            
            DatagramPacket packet = new DatagramPacket(
                data,
                data.length,
                group,
                MULTICAST_PORT
            );
            
            socket.send(packet);
            
        } catch (IOException e) {
            if (running.get()) {
                System.err.println("Error announcing presence: " + e.getMessage());
            }
        }
    }
    
    /**
     * Listen for player announcements
     */
    private void listenForPlayers() {
        byte[] buffer = new byte[1024];
        
        while (running.get()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                String json = new String(packet.getData(), 0, packet.getLength());
                NetworkMessage message = NetworkMessage.fromJson(json);
                
                // Ignore our own announcements
                if (message.getSenderId().equals(localPlayerId)) {
                    continue;
                }
                
                if (message.getType() == MessageType.PLAYER_ANNOUNCE) {
                    String playerId = message.getSenderId();
                    String playerName = message.getSenderName();
                    String ip = message.getString("ip");
                    Integer port = message.getInt("port");
                    
                    if (ip != null && port != null) {
                        updatePlayerList(playerId, playerName, ip, port);
                    }
                }
                
            } catch (SocketException e) {
                if (running.get()) {
                    System.err.println("Socket closed while listening");
                }
                break;
            } catch (IOException e) {
                if (running.get()) {
                    System.err.println("Error receiving packet: " + e.getMessage());
                }
            } catch (Exception e) {
                System.err.println("Error processing packet: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Update the list of discovered players
     */
    private void updatePlayerList(String playerId, String playerName, String ip, int port) {
        Platform.runLater(() -> {
            // Find existing player
            NetworkPlayer existingPlayer = discoveredPlayers.stream()
                .filter(p -> p.getPlayerId().equals(playerId))
                .findFirst()
                .orElse(null);
            
            if (existingPlayer != null) {
                // Update last seen time
                existingPlayer.updateLastSeen();
                existingPlayer.setPlayerName(playerName);
                existingPlayer.setIpAddress(ip);
                existingPlayer.setPort(port);
            } else {
                // Add new player
                NetworkPlayer newPlayer = new NetworkPlayer(playerId, playerName, ip);
                newPlayer.setPort(port);
                discoveredPlayers.add(newPlayer);
                System.out.println("Discovered player: " + playerName + " at " + ip);
            }
        });
    }
    
    /**
     * Remove players that haven't been seen recently
     */
    private void removeStalePlayers() {
        Platform.runLater(() -> {
            discoveredPlayers.removeIf(player -> {
                boolean isStale = player.isStale(MAX_PLAYER_AGE_SECONDS);
                if (isStale) {
                    System.out.println("Removed stale player: " + player.getPlayerName());
                }
                return isStale;
            });
        });
    }
    
    /**
     * Get the local IP address
     */
    private String getLocalIPAddress() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        
        while (interfaces.hasMoreElements()) {
            NetworkInterface iface = interfaces.nextElement();
            
            // Skip loopback and inactive interfaces
            if (iface.isLoopback() || !iface.isUp()) {
                continue;
            }
            
            Enumeration<InetAddress> addresses = iface.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();
                
                // Prefer IPv4 addresses
                if (addr instanceof Inet4Address) {
                    return addr.getHostAddress();
                }
            }
        }
        
        // Fallback: try to get any non-loopback address
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "127.0.0.1";
        }
    }
    
    /**
     * Get the active network interface
     */
    private NetworkInterface getActiveNetworkInterface() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        
        while (interfaces.hasMoreElements()) {
            NetworkInterface iface = interfaces.nextElement();
            
            if (!iface.isLoopback() && iface.isUp() && iface.supportsMulticast()) {
                return iface;
            }
        }
        
        return null;
    }
    
    /**
     * Get the list of discovered players
     */
    public ObservableList<NetworkPlayer> getDiscoveredPlayers() {
        return discoveredPlayers;
    }
    
    /**
     * Check if discovery is running
     */
    public boolean isRunning() {
        return running.get();
    }
    
    /**
     * Get local player ID
     */
    public String getLocalPlayerId() {
        return localPlayerId;
    }
    
    /**
     * Get local player name
     */
    public String getLocalPlayerName() {
        return localPlayerName;
    }
    
    /**
     * Get local IP address
     */
    public String getLocalIP() {
        return localIP;
    }
}
