package com.chesssi.service;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class SettingsService {
    private static final String SETTINGS_FILE = "data/settings.properties";
    private static final Properties properties = new Properties();
    
    static {
        loadSettings();
    }
    
    private static void loadSettings() {
        try {
            Path settingsPath = Paths.get(SETTINGS_FILE);
            if (Files.exists(settingsPath)) {
                try (InputStream input = new FileInputStream(settingsPath.toFile())) {
                    properties.load(input);
                }
            } else {
                // Set default values
                setDefaults();
                saveSettings();
            }
        } catch (IOException e) {
            e.printStackTrace();
            setDefaults();
        }
    }
    
    private static void setDefaults() {
        properties.setProperty("animation.speed", "500"); // milliseconds
        properties.setProperty("board.lightColor", "#F0D9B5");
        properties.setProperty("board.darkColor", "#B58863");
        properties.setProperty("board.highlightColor", "#7FC97F");
        properties.setProperty("show.validMoves", "true");
        properties.setProperty("show.coordinates", "true");
        properties.setProperty("sound.enabled", "true");
        properties.setProperty("default.timeControl", "600"); // 10 minutes in seconds
    }
    
    public static void saveSettings() {
        try {
            Files.createDirectories(Paths.get("data"));
            try (OutputStream output = new FileOutputStream(SETTINGS_FILE)) {
                properties.store(output, "CHESSSI Settings");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static int getAnimationSpeed() {
        return Integer.parseInt(properties.getProperty("animation.speed", "500"));
    }
    
    public static void setAnimationSpeed(int speed) {
        properties.setProperty("animation.speed", String.valueOf(speed));
        saveSettings();
    }
    
    public static String getBoardLightColor() {
        return properties.getProperty("board.lightColor", "#F0D9B5");
    }
    
    public static void setBoardLightColor(String color) {
        properties.setProperty("board.lightColor", color);
        saveSettings();
    }
    
    public static String getBoardDarkColor() {
        return properties.getProperty("board.darkColor", "#B58863");
    }
    
    public static void setBoardDarkColor(String color) {
        properties.setProperty("board.darkColor", color);
        saveSettings();
    }
    
    public static String getBoardHighlightColor() {
        return properties.getProperty("board.highlightColor", "#7FC97F");
    }
    
    public static void setBoardHighlightColor(String color) {
        properties.setProperty("board.highlightColor", color);
        saveSettings();
    }
    
    public static boolean isShowValidMoves() {
        return Boolean.parseBoolean(properties.getProperty("show.validMoves", "true"));
    }
    
    public static void setShowValidMoves(boolean show) {
        properties.setProperty("show.validMoves", String.valueOf(show));
        saveSettings();
    }
    
    public static boolean isShowCoordinates() {
        return Boolean.parseBoolean(properties.getProperty("show.coordinates", "true"));
    }
    
    public static void setShowCoordinates(boolean show) {
        properties.setProperty("show.coordinates", String.valueOf(show));
        saveSettings();
    }
    
    public static boolean isSoundEnabled() {
        return Boolean.parseBoolean(properties.getProperty("sound.enabled", "true"));
    }
    
    public static void setSoundEnabled(boolean enabled) {
        properties.setProperty("sound.enabled", String.valueOf(enabled));
        saveSettings();
    }
    
    public static int getDefaultTimeControl() {
        return Integer.parseInt(properties.getProperty("default.timeControl", "600"));
    }
    
    public static void setDefaultTimeControl(int seconds) {
        properties.setProperty("default.timeControl", String.valueOf(seconds));
        saveSettings();
    }
}
