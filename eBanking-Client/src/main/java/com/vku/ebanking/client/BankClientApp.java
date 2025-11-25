package com.vku.ebanking.client;

import com.vku.ebanking.client.controller.BankingController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * JavaFX Application for eBanking Client
 */
public class BankClientApp extends Application {
    
    private BankingController controller;
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login-view.fxml"));
        Parent root = loader.load();
        
        Scene scene = new Scene(root, 450, 600);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        
        primaryStage.setTitle("eBanking - Đăng nhập");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(450);
        primaryStage.setMinHeight(600);
        
        // Set icon (optional)
        try {
            primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/bank-icon.png")));
        } catch (Exception e) {
            // Icon not found, continue without it
        }
        
        primaryStage.setOnCloseRequest(event -> {
            if (controller != null) {
                controller.shutdown();
            }
        });
        
        primaryStage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
