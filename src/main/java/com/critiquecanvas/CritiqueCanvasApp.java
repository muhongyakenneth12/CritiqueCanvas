package com.critiquecanvas;

import com.critiquecanvas.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CritiqueCanvasApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Critique Canvas - IB Visual Arts Reflection Management");

        LoginView loginView = new LoginView(primaryStage);
        Scene scene = new Scene(loginView.getView(), 900, 650);

        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    @Override
    public void stop() {
        System.out.println("Application closing...");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
