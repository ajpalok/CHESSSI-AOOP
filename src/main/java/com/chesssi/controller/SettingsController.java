package com.chesssi.controller;

import com.chesssi.ChessApplication;
import com.chesssi.service.SettingsService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;

public class SettingsController {
    
    @FXML
    private Slider animationSpeedSlider;
    
    @FXML
    private Label animationSpeedLabel;
    
    @FXML
    private ColorPicker lightSquareColorPicker;
    
    @FXML
    private ColorPicker darkSquareColorPicker;
    
    @FXML
    private ColorPicker highlightColorPicker;
    
    @FXML
    private CheckBox showValidMovesCheck;
    
    @FXML
    private CheckBox showCoordinatesCheck;
    
    @FXML
    private CheckBox soundEnabledCheck;
    
    @FXML
    private ComboBox<String> defaultTimeControl;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Button resetButton;
    
    @FXML
    public void initialize() {
        loadCurrentSettings();
        
        animationSpeedSlider.valueProperty().addListener((obs, oldVal, newVal) -> 
            animationSpeedLabel.setText(newVal.intValue() + " ms")
        );
        
        defaultTimeControl.getItems().addAll(
            "5 minutes",
            "10 minutes",
            "15 minutes",
            "30 minutes",
            "No limit"
        );
    }
    
    private void loadCurrentSettings() {
        animationSpeedSlider.setValue(SettingsService.getAnimationSpeed());
        animationSpeedLabel.setText(SettingsService.getAnimationSpeed() + " ms");
        
        lightSquareColorPicker.setValue(Color.web(SettingsService.getBoardLightColor()));
        darkSquareColorPicker.setValue(Color.web(SettingsService.getBoardDarkColor()));
        highlightColorPicker.setValue(Color.web(SettingsService.getBoardHighlightColor()));
        
        showValidMovesCheck.setSelected(SettingsService.isShowValidMoves());
        showCoordinatesCheck.setSelected(SettingsService.isShowCoordinates());
        soundEnabledCheck.setSelected(SettingsService.isSoundEnabled());
        
        int timeControl = SettingsService.getDefaultTimeControl();
        String timeString = switch (timeControl) {
            case 300 -> "5 minutes";
            case 600 -> "10 minutes";
            case 900 -> "15 minutes";
            case 1800 -> "30 minutes";
            default -> "No limit";
        };
        defaultTimeControl.setValue(timeString);
    }
    
    @FXML
    private void onSave() {
        SettingsService.setAnimationSpeed((int) animationSpeedSlider.getValue());
        SettingsService.setBoardLightColor(toHexString(lightSquareColorPicker.getValue()));
        SettingsService.setBoardDarkColor(toHexString(darkSquareColorPicker.getValue()));
        SettingsService.setBoardHighlightColor(toHexString(highlightColorPicker.getValue()));
        SettingsService.setShowValidMoves(showValidMovesCheck.isSelected());
        SettingsService.setShowCoordinates(showCoordinatesCheck.isSelected());
        SettingsService.setSoundEnabled(soundEnabledCheck.isSelected());
        
        String timeControl = defaultTimeControl.getValue();
        int seconds = switch (timeControl) {
            case "5 minutes" -> 300;
            case "10 minutes" -> 600;
            case "15 minutes" -> 900;
            case "30 minutes" -> 1800;
            default -> Integer.MAX_VALUE;
        };
        SettingsService.setDefaultTimeControl(seconds);
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings Saved");
        alert.setContentText("Settings have been saved successfully!");
        alert.showAndWait();
        
        goBack();
    }
    
    @FXML
    private void onCancel() {
        goBack();
    }
    
    @FXML
    private void onReset() {
        animationSpeedSlider.setValue(500);
        lightSquareColorPicker.setValue(Color.web("#F0D9B5"));
        darkSquareColorPicker.setValue(Color.web("#B58863"));
        highlightColorPicker.setValue(Color.web("#7FC97F"));
        showValidMovesCheck.setSelected(true);
        showCoordinatesCheck.setSelected(true);
        soundEnabledCheck.setSelected(true);
        defaultTimeControl.setValue("10 minutes");
    }
    
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(ChessApplication.class.getResource("views/main-menu.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
            scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
            
            ChessApplication.getPrimaryStage().setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
    }
}
