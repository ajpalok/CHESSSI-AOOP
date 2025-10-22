package com.chesssi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;
import java.io.InputStream;

public class ChessApplication extends Application {
    
    private static Stage primaryStage;
    
    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        
        FXMLLoader fxmlLoader = new FXMLLoader(ChessApplication.class.getResource("views/main-menu.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 800);
        
        // Add Bootstrap CSS styling
        scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
        scene.getStylesheets().add(ChessApplication.class.getResource("styles/chess-style.css").toExternalForm());
        
        // Set application icon
        try {
            InputStream iconStream = ChessApplication.class.getResourceAsStream("imgs/logo/CHESSSI.png");
            if (iconStream != null) {
                Image icon = new Image(iconStream);
                stage.getIcons().add(icon);
            }
        } catch (Exception e) {
            System.err.println("Failed to load application icon: " + e.getMessage());
        }
        
        stage.setTitle("CHESSSI - Chess Game");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        stage.show();
    }
    
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
    
    public static void main(String[] args) {
        launch();
    }
}
