package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.database.DatabaseHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Main Dashboard View dengan Single Tab Navigation
 */
public class DashboardView {
    private Stage stage;
    private DatabaseHelper dbHelper;
    private BorderPane mainLayout;
    private VBox defaultContent;

    // Current active content
    private MatakuliahContentView matakuliahContentView;
    private MahasiswaContentView mahasiswaContentView;
    private DosenContentView dosenContentView;
    private NilaiContentView nilaiContentView;

    public DashboardView() {
        this.dbHelper = DatabaseHelper.getInstance();
        initializeView();
    }

    /**
     * Initialize the dashboard view
     */
    private void initializeView() {
        stage = new Stage();
        stage.setTitle("Dashboard - Sistem Akademik");

        // Create main layout
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f8f9fa; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Create header
        VBox header = createHeader();
        mainLayout.setTop(header);

        // Create default content (dashboard home)
        defaultContent = createDefaultContent();
        mainLayout.setCenter(defaultContent);

        // Create scene
        Scene scene = new Scene(mainLayout, 1200, 800);
        stage.setScene(scene);
        stage.setMaximized(true);
    }

    /**
     * Create header section
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #2E86AB; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label titleLabel = new Label("Sistem Akademik Universitas");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label subtitleLabel = new Label("Dashboard Administrator");
        subtitleLabel.setFont(Font.font("Segoe UI", 16));
        subtitleLabel.setStyle("-fx-text-fill: #E8F4FD; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Navigation buttons
        HBox navButtons = createNavigationButtons();

        header.getChildren().addAll(titleLabel, subtitleLabel, navButtons);

        return header;
    }

    /**
     * Create navigation buttons
     */
    private HBox createNavigationButtons() {
        HBox navBox = new HBox(15);
        navBox.setPadding(new Insets(15, 0, 0, 0));

        Button homeBtn = createNavButton("Dashboard", "#2E86AB");
        homeBtn.setOnAction(e -> showDefaultContent());

        Button mahasiswaBtn = createNavButton("Kelola Mahasiswa", "#A23B72");
        mahasiswaBtn.setOnAction(e -> showMahasiswaContent());

        Button dosenBtn = createNavButton("Kelola Dosen", "#1B4332");
        dosenBtn.setOnAction(e -> showDosenContent());

        Button matakuliahBtn = createNavButton("Kelola Mata Kuliah", "#2E86AB");
        matakuliahBtn.setOnAction(e -> showMatakuliahContent());

        Button nilaiBtn = createNavButton("Kelola Nilai", "#C73E1D");
        nilaiBtn.setOnAction(e -> showNilaiContent());

        navBox.getChildren().addAll(homeBtn, mahasiswaBtn, dosenBtn, matakuliahBtn, nilaiBtn);

        return navBox;
    }

    /**
     * Create navigation button
     */
    private Button createNavButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: " + color + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 20;" +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);"
        );

        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 20;" +
                            "-fx-padding: 8 20;" +
                            "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
            );
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-text-fill: " + color + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 20;" +
                            "-fx-padding: 8 20;" +
                            "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);"
            );
        });

        return button;
    }

    /**
     * Create default dashboard content
     */
    private VBox createDefaultContent() {
        VBox content = new VBox(30);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Welcome message
        Label welcomeLabel = new Label("Selamat Datang di Dashboard Admin");
        welcomeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        welcomeLabel.setStyle("-fx-text-fill: #2E86AB; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Create menu grid
        GridPane menuGrid = createMenuGrid();

        // Create stats section
        HBox statsBox = createStatsBox();

        content.getChildren().addAll(welcomeLabel, menuGrid, statsBox);

        return content;
    }

    /**
     * Create menu grid with buttons
     */
    private GridPane createMenuGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(30);
        grid.setAlignment(Pos.CENTER);

        // Mahasiswa Management
        Button mahasiswaBtn = createMenuButton("Kelola Mahasiswa", "#A23B72");
        mahasiswaBtn.setOnAction(e -> showMahasiswaContent());
        grid.add(mahasiswaBtn, 0, 0);

        // Dosen Management
        Button dosenBtn = createMenuButton("Kelola Dosen", "#1B4332");
        dosenBtn.setOnAction(e -> showDosenContent());
        grid.add(dosenBtn, 1, 0);

        // Mata Kuliah Management
        Button matakuliahBtn = createMenuButton("Kelola Mata Kuliah", "#2E86AB");
        matakuliahBtn.setOnAction(e -> showMatakuliahContent());
        grid.add(matakuliahBtn, 0, 1);

        // Nilai Management
        Button nilaiBtn = createMenuButton("Kelola Nilai", "#C73E1D");
        nilaiBtn.setOnAction(e -> showNilaiContent());
        grid.add(nilaiBtn, 1, 1);

        return grid;
    }

    /**
     * Create menu button with styling
     */
    private Button createMenuButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefSize(200, 100);
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );

        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: derive(" + color + ", 10%);" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 16px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 10;" +
                            "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);"
            );
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 16px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 10;" +
                            "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
            );
        });

        return button;
    }

    /**
     * Create statistics box
     */
    private HBox createStatsBox() {
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);

        // Total Mahasiswa
        VBox mahasiswaStats = createStatBox("Total Mahasiswa",
                String.valueOf(dbHelper.getRecordCount("mahasiswa")), "#A23B72");

        // Total Dosen
        VBox dosenStats = createStatBox("Total Dosen",
                String.valueOf(dbHelper.getRecordCount("dosen")), "#1B4332");

        // Total Mata Kuliah
        VBox matakuliahStats = createStatBox("Total Mata Kuliah",
                String.valueOf(dbHelper.getRecordCount("matakuliah")), "#2E86AB");

        // Total Nilai
        VBox nilaiStats = createStatBox("Total Nilai",
                String.valueOf(dbHelper.getRecordCount("nilai")), "#C73E1D");

        statsBox.getChildren().addAll(mahasiswaStats, dosenStats, matakuliahStats, nilaiStats);

        return statsBox;
    }

    /**
     * Create individual stat box
     */
    private VBox createStatBox(String title, String value, String color) {
        VBox statBox = new VBox(10);
        statBox.setAlignment(Pos.CENTER);
        statBox.setPadding(new Insets(20));
        statBox.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);"
        );
        statBox.setPrefWidth(180);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        statBox.getChildren().addAll(valueLabel, titleLabel);

        return statBox;
    }

    /**
     * Navigation methods - Show content in center pane
     */

    private void showDefaultContent() {
        mainLayout.setCenter(defaultContent);
    }

    private void showMahasiswaContent() {
        if (mahasiswaContentView == null) {
            mahasiswaContentView = new MahasiswaContentView();
        }
        mainLayout.setCenter(mahasiswaContentView.getContent());
    }

    private void showDosenContent() {
        if (dosenContentView == null) {
            dosenContentView = new DosenContentView();
        }
        mainLayout.setCenter(dosenContentView.getContent());
    }

    private void showMatakuliahContent() {
        if (matakuliahContentView == null) {
            matakuliahContentView = new MatakuliahContentView();
        }
        mainLayout.setCenter(matakuliahContentView.getContent());
    }

    private void showNilaiContent() {
        if (nilaiContentView == null) {
            nilaiContentView = new NilaiContentView();
        }
        mainLayout.setCenter(nilaiContentView.getContent());
    }

    /**
     * Show alert dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        alert.showAndWait();
    }

    /**
     * Show the dashboard
     */
    public void show() {
        stage.show();
    }

    /**
     * Get the stage
     */
    public Stage getStage() {
        return stage;
    }
}