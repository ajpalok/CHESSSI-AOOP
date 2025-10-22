package com.chesssi.service;

import com.chesssi.model.GameResult;
import com.chesssi.model.UserProfile;

import java.io.*;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Enumeration;

public class UserService {
    private static final String USER_DIR = "data/user";
    private static UserProfile currentUser;
    
    static {
        try {
            Files.createDirectories(Paths.get(USER_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static UserProfile getCurrentUser() {
        if (currentUser == null) {
            currentUser = loadOrCreateUser();
        }
        return currentUser;
    }
    
    private static UserProfile loadOrCreateUser() {
        String userId = generateUserId();
        String pcName = getPCName();
        String macAddress = getMACAddress();
        
        Path userFile = Paths.get(USER_DIR, userId + ".dat");
        
        if (Files.exists(userFile)) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(userFile.toFile()))) {
                return (UserProfile) ois.readObject();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        return new UserProfile(userId, pcName, macAddress);
    }
    
    public static void saveCurrentUser() {
        if (currentUser == null) return;
        
        Path userFile = Paths.get(USER_DIR, currentUser.getUserId() + ".dat");
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(userFile.toFile()))) {
            oos.writeObject(currentUser);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void addGameResult(GameResult result) {
        UserProfile user = getCurrentUser();
        user.addGameResult(result);
        saveCurrentUser();
    }
    
    private static String generateUserId() {
        try {
            String uniqueId = getPCName() + "_" + getMACAddress();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(uniqueId.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.substring(0, 16); // Use first 16 chars
        } catch (Exception e) {
            return "default_user";
        }
    }
    
    private static String getPCName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    private static String getMACAddress() {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            NetworkInterface network = NetworkInterface.getByInetAddress(localHost);
            
            if (network == null) {
                // Try to find any network interface with a MAC address
                Enumeration<NetworkInterface> networks = NetworkInterface.getNetworkInterfaces();
                while (networks.hasMoreElements()) {
                    NetworkInterface ni = networks.nextElement();
                    byte[] mac = ni.getHardwareAddress();
                    if (mac != null && mac.length > 0) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < mac.length; i++) {
                            sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                        }
                        return sb.toString();
                    }
                }
            } else {
                byte[] mac = network.getHardwareAddress();
                if (mac != null) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                    }
                    return sb.toString();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "00-00-00-00-00-00";
    }
}
