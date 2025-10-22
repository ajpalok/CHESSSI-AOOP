package com.chesssi.network;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Generates and manages game codes for easy peer-to-peer connection
 */
public class GameCodeGenerator {
    // Alphanumeric characters excluding confusing ones (0, O, I, 1, etc.)
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;
    private static final Random random = new Random();
    
    // Map game codes to host information
    private static final Map<String, GameCodeInfo> codeRegistry = new ConcurrentHashMap<>();
    
    /**
     * Generate a unique 6-character game code
     */
    public static String generateCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return code.toString();
    }
    
    /**
     * Generate and register a unique code with host information
     */
    public static String generateAndRegister(String hostId, String hostName, String hostIP, int port) {
        String code = generateCode();
        
        // Ensure uniqueness
        while (codeRegistry.containsKey(code)) {
            code = generateCode();
        }
        
        GameCodeInfo info = new GameCodeInfo(hostId, hostName, hostIP, port);
        codeRegistry.put(code, info);
        
        return code;
    }
    
    /**
     * Lookup host information by game code
     */
    public static GameCodeInfo lookup(String code) {
        return codeRegistry.get(code.toUpperCase());
    }
    
    /**
     * Unregister a game code (when game ends or host cancels)
     */
    public static void unregister(String code) {
        codeRegistry.remove(code.toUpperCase());
    }
    
    /**
     * Validate code format
     */
    public static boolean isValidFormat(String code) {
        if (code == null || code.length() != CODE_LENGTH) {
            return false;
        }
        
        for (char c : code.toUpperCase().toCharArray()) {
            if (CHARS.indexOf(c) == -1) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Information about a game host
     */
    public static class GameCodeInfo {
        private final String hostId;
        private final String hostName;
        private final String hostIP;
        private final int port;
        private final long createdAt;
        
        public GameCodeInfo(String hostId, String hostName, String hostIP, int port) {
            this.hostId = hostId;
            this.hostName = hostName;
            this.hostIP = hostIP;
            this.port = port;
            this.createdAt = System.currentTimeMillis();
        }
        
        public String getHostId() {
            return hostId;
        }
        
        public String getHostName() {
            return hostName;
        }
        
        public String getHostIP() {
            return hostIP;
        }
        
        public int getPort() {
            return port;
        }
        
        public long getCreatedAt() {
            return createdAt;
        }
        
        public boolean isExpired(long maxAgeMs) {
            return System.currentTimeMillis() - createdAt > maxAgeMs;
        }
    }
}
