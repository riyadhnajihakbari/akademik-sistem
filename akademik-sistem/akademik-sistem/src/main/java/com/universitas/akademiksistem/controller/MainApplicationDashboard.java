package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.database.DatabaseHelper;
import com.universitas.akademiksistem.controller.DashboardMahasiswaController;
import com.universitas.akademiksistem.controller.DashboardDosenController;
import com.universitas.akademiksistem.model.Mahasiswa;
import com.universitas.akademiksistem.model.Dosen;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Main Application dengan Dashboard Integration - FIXED VERSION
 */
public class MainApplicationDashboard extends Application {

    private DatabaseHelper dbHelper;

    @Override
    public void start(Stage primaryStage) {
        // Initialize database
        dbHelper = DatabaseHelper.getInstance();

        // Register shutdown hook for cleanup
        DatabaseHelper.registerShutdownHook();

        if (dbHelper.testConnection()) {
            System.out.println("Database connection successful!");

            // Show login window
            showLoginWindow(primaryStage);
        } else {
            System.out.println("Database connection failed!");
            showAlert("Database Error", "Tidak dapat terhubung ke database!");
        }
    }

    /**
     * Show login window - FIXED VERSION
     */
    private void showLoginWindow(Stage primaryStage) {
        primaryStage.setTitle("Login - Sistem Akademik");

        // Create login form with ScrollPane
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox loginBox = new VBox(20);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(40));
        loginBox.setStyle("-fx-background-color: #f0f0f0;");

        Label titleLabel = new Label("Sistem Akademik Universitas");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2E86AB;");

        Label subtitleLabel = new Label("Silakan login untuk melanjutkan");
        subtitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");

        // User type selection
        Label userTypeLabel = new Label("Pilih tipe user:");
        ComboBox<String> userTypeCombo = new ComboBox<>();
        userTypeCombo.getItems().addAll("Mahasiswa", "Dosen", "Admin");
        userTypeCombo.setValue("Mahasiswa");
        userTypeCombo.setPrefWidth(200);

        // Login fields
        Label usernameLabel = new Label("Username/NIM/NIP:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Masukkan username/NIM/NIP");
        usernameField.setPrefWidth(200);

        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Masukkan password");
        passwordField.setPrefWidth(200);

        // Login button
        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20;");
        loginButton.setPrefWidth(200);

        // Demo buttons
        Label demoLabel = new Label("Demo Login (tanpa password):");
        demoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

        Button demoMahasiswaBtn = new Button("Demo Mahasiswa");
        demoMahasiswaBtn.setStyle("-fx-background-color: #A23B72; -fx-text-fill: white; -fx-font-size: 12px;");
        demoMahasiswaBtn.setPrefWidth(150);

        Button demoDosenBtn = new Button("Demo Dosen");
        demoDosenBtn.setStyle("-fx-background-color: #1B4332; -fx-text-fill: white; -fx-font-size: 12px;");
        demoDosenBtn.setPrefWidth(150);

        // Add all components to login box
        loginBox.getChildren().addAll(
                titleLabel, subtitleLabel,
                userTypeLabel, userTypeCombo,
                usernameLabel, usernameField,
                passwordLabel, passwordField,
                loginButton,
                demoLabel, demoMahasiswaBtn, demoDosenBtn
        );

        // Add loginBox to ScrollPane
        scrollPane.setContent(loginBox);

        // Event handlers
        loginButton.setOnAction(e -> {
            String userType = userTypeCombo.getValue();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty()) {
                showAlert("Error", "Username tidak boleh kosong!");
                return;
            }

            handleLogin(primaryStage, userType, username, password);
        });

        demoMahasiswaBtn.setOnAction(e -> {
            openMahasiswaDashboard(primaryStage, "2023001001");
        });

        demoDosenBtn.setOnAction(e -> {
            openDosenDashboard(primaryStage, "196801011993031001");
        });

        // Enter key handler
        passwordField.setOnAction(e -> loginButton.fire());

        // FIXED: Make window resizable with minimum size
        Scene loginScene = new Scene(scrollPane, 450, 650);
        primaryStage.setScene(loginScene);
        primaryStage.setResizable(true); // ✅ Now resizable
        primaryStage.setMinWidth(350);   // ✅ Minimum width
        primaryStage.setMinHeight(400);  // ✅ Minimum height
        primaryStage.show();
    }

    /**
     * Handle login process
     */
    private void handleLogin(Stage primaryStage, String userType, String username, String password) {
        try {
            switch (userType) {
                case "Mahasiswa":
                    if (authenticateMahasiswa(username, password)) {
                        openMahasiswaDashboard(primaryStage, username);
                    } else {
                        showAlert("Login Gagal", "NIM atau password salah!");
                    }
                    break;

                case "Dosen":
                    if (authenticateDosen(username, password)) {
                        openDosenDashboard(primaryStage, username);
                    } else {
                        showAlert("Login Gagal", "NIP atau password salah!");
                    }
                    break;

                case "Admin":
                    if (authenticateAdmin(username, password)) {
                        openAdminDashboard(primaryStage);
                    } else {
                        showAlert("Login Gagal", "Username atau password salah!");
                    }
                    break;
            }
        } catch (Exception e) {
            showAlert("Error", "Terjadi kesalahan saat login: " + e.getMessage());
        }
    }

    /**
     * Authenticate mahasiswa
     */
    private boolean authenticateMahasiswa(String nim, String password) {
        try {
            String query = "SELECT COUNT(*) FROM mahasiswa WHERE nim = ?";
            ResultSet rs = dbHelper.executeQuery(query, nim);

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating mahasiswa: " + e.getMessage());
        }
        return false;
    }

    /**
     * Authenticate dosen
     */
    private boolean authenticateDosen(String nip, String password) {
        try {
            String query = "SELECT COUNT(*) FROM dosen WHERE nip = ?";
            ResultSet rs = dbHelper.executeQuery(query, nip);

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating dosen: " + e.getMessage());
        }
        return false;
    }

    /**
     * Authenticate admin
     */
    private boolean authenticateAdmin(String username, String password) {
        try {
            String query = "SELECT COUNT(*) FROM admin WHERE username = ? AND password = ?";
            ResultSet rs = dbHelper.executeQuery(query, username, password);

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating admin: " + e.getMessage());
        }
        return false;
    }

    /**
     * Open mahasiswa dashboard - FIXED VERSION
     */
    private void openMahasiswaDashboard(Stage primaryStage, String nim) {
        try {
            // Load FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DashboardMahasiswa.fxml"));

            // If FXML not found, create programmatically
            if (loader.getLocation() == null) {
                createMahasiswaDashboardProgrammatically(primaryStage, nim);
                return;
            }

            Scene scene = new Scene(loader.load());

            // Get controller and set data
            DashboardMahasiswaController controller = loader.getController();
            Mahasiswa mahasiswa = getMahasiswaData(nim);
            if (mahasiswa != null) {
                controller.setCurrentMahasiswa(mahasiswa);
            }

            primaryStage.setTitle("Dashboard Mahasiswa - " + nim);
            primaryStage.setScene(scene);

            // FIXED: Better window sizing
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.setMaximized(false); // Don't force maximized
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading mahasiswa dashboard: " + e.getMessage());
            createMahasiswaDashboardProgrammatically(primaryStage, nim);
        }
    }

    /**
     * Open dosen dashboard - FIXED VERSION
     */
    private void openDosenDashboard(Stage primaryStage, String nip) {
        try {
            // Load FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DashboardDosen.fxml"));

            // If FXML not found, create programmatically
            if (loader.getLocation() == null) {
                createDosenDashboardProgrammatically(primaryStage, nip);
                return;
            }

            Scene scene = new Scene(loader.load());

            // Get controller and set data
            DashboardDosenController controller = loader.getController();
            Dosen dosen = getDosenData(nip);
            if (dosen != null) {
                controller.setCurrentDosen(dosen);
            }

            primaryStage.setTitle("Dashboard Dosen - " + nip);
            primaryStage.setScene(scene);

            // FIXED: Better window sizing
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.setMaximized(false); // Don't force maximized
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading dosen dashboard: " + e.getMessage());
            createDosenDashboardProgrammatically(primaryStage, nip);
        }
    }

    /**
     * Create mahasiswa dashboard programmatically - FIXED VERSION
     */
    private void createMahasiswaDashboardProgrammatically(Stage primaryStage, String nim) {
        // Create ScrollPane for dashboard
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox dashboardBox = new VBox(20);
        dashboardBox.setPadding(new Insets(20));
        dashboardBox.setStyle("-fx-background-color: #f8f9fa;");

        Label welcomeLabel = new Label("Dashboard Mahasiswa");
        welcomeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2E86AB;");

        Mahasiswa mahasiswa = getMahasiswaData(nim);
        if (mahasiswa != null) {
            Label profileLabel = new Label(String.format("Selamat datang, %s (%s)",
                    mahasiswa.getNama(), mahasiswa.getNim()));
            profileLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");

            Label prodiLabel = new Label("Program Studi: " + mahasiswa.getProdi());
            Label semesterLabel = new Label("Semester: " + mahasiswa.getSemester());

            Button logoutBtn = new Button("Logout");
            logoutBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
            logoutBtn.setOnAction(e -> {
                primaryStage.close();
                start(new Stage());
            });

            dashboardBox.getChildren().addAll(
                    welcomeLabel, profileLabel, prodiLabel, semesterLabel, logoutBtn
            );
        }

        // Add dashboardBox to ScrollPane
        scrollPane.setContent(dashboardBox);

        // FIXED: Use ScrollPane and better sizing
        Scene scene = new Scene(scrollPane);
        primaryStage.setTitle("Dashboard Mahasiswa - " + nim);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(400);
        primaryStage.show();
    }

    /**
     * Create dosen dashboard programmatically - FIXED VERSION
     */
    private void createDosenDashboardProgrammatically(Stage primaryStage, String nip) {
        // Create ScrollPane for dashboard
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox dashboardBox = new VBox(20);
        dashboardBox.setPadding(new Insets(20));
        dashboardBox.setStyle("-fx-background-color: #f8f9fa;");

        Label welcomeLabel = new Label("Dashboard Dosen");
        welcomeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1B4332;");

        Dosen dosen = getDosenData(nip);
        if (dosen != null) {
            Label profileLabel = new Label(String.format("Selamat datang, %s (%s)",
                    dosen.getNama(), dosen.getNip()));
            profileLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");

            Label jabatanLabel = new Label("Jabatan: " + dosen.getJabatan());

            Button logoutBtn = new Button("Logout");
            logoutBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
            logoutBtn.setOnAction(e -> {
                primaryStage.close();
                start(new Stage());
            });

            dashboardBox.getChildren().addAll(
                    welcomeLabel, profileLabel, jabatanLabel, logoutBtn
            );
        }

        // Add dashboardBox to ScrollPane
        scrollPane.setContent(dashboardBox);

        // FIXED: Use ScrollPane and better sizing
        Scene scene = new Scene(scrollPane);
        primaryStage.setTitle("Dashboard Dosen - " + nip);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(400);
        primaryStage.show();
    }

    /**
     * Get mahasiswa data
     */
    private Mahasiswa getMahasiswaData(String nim) {
        try {
            String query = """
                SELECT m.nim, m.prodi, m.semester, m.id_person,
                       p.nama, p.email, p.alamat
                FROM mahasiswa m
                JOIN person p ON m.id_person = p.id
                WHERE m.nim = ?
                """;

            ResultSet rs = dbHelper.executeQuery(query, nim);
            if (rs.next()) {
                Mahasiswa mahasiswa = new Mahasiswa();
                mahasiswa.setNim(rs.getString("nim"));
                mahasiswa.setNama(rs.getString("nama"));
                mahasiswa.setEmail(rs.getString("email"));
                mahasiswa.setAlamat(rs.getString("alamat"));
                mahasiswa.setProdi(rs.getString("prodi"));
                mahasiswa.setSemester(rs.getInt("semester"));
                mahasiswa.setIdPerson(rs.getInt("id_person"));
                return mahasiswa;
            }
        } catch (SQLException e) {
            System.err.println("Error getting mahasiswa data: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get dosen data
     */
    private Dosen getDosenData(String nip) {
        try {
            String query = """
                SELECT d.nip, d.jabatan, d.id_person,
                       p.nama, p.email, p.alamat
                FROM dosen d
                JOIN person p ON d.id_person = p.id
                WHERE d.nip = ?
                """;

            ResultSet rs = dbHelper.executeQuery(query, nip);
            if (rs.next()) {
                Dosen dosen = new Dosen();
                dosen.setNip(rs.getString("nip"));
                dosen.setNama(rs.getString("nama"));
                dosen.setEmail(rs.getString("email"));
                dosen.setAlamat(rs.getString("alamat"));
                dosen.setJabatan(rs.getString("jabatan"));
                dosen.setIdPerson(rs.getInt("id_person"));
                return dosen;
            }
        } catch (SQLException e) {
            System.err.println("Error getting dosen data: " + e.getMessage());
        }
        return null;
    }

    /**
     * Open admin dashboard
     */
    private void openAdminDashboard(Stage primaryStage) {
        try {
            DashboardView dashboardView = new DashboardView();
            dashboardView.show();
            primaryStage.close();
        } catch (Exception e) {
            showAlert("Error", "Gagal membuka dashboard admin: " + e.getMessage());
        }
    }

    /**
     * Show alert dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}