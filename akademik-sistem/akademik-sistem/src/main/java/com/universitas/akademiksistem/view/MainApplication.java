package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.database.DatabaseHelper;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main Application class
 */
public class MainApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize database
        DatabaseHelper dbHelper = DatabaseHelper.getInstance();

        // Register shutdown hook for cleanup
        DatabaseHelper.registerShutdownHook();

        if (dbHelper.testConnection()) {
            System.out.println("Database connection successful!");

            // Show login window
            LoginView loginView = new LoginView();
            loginView.show();

        } else {
            System.out.println("Database connection failed!");
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}