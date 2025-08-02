package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.database.DatabaseHelper;
import com.universitas.akademiksistem.model.Mahasiswa;
import com.universitas.akademiksistem.model.Dosen;
import com.universitas.akademiksistem.controller.MahasiswaController;
import com.universitas.akademiksistem.controller.DosenController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Login View untuk sistem akademik
 */
public class LoginView {
    private Stage stage;
    private DatabaseHelper dbHelper;
    private MahasiswaController mahasiswaController;
    private DosenController dosenController;

    public LoginView() {
        this.dbHelper = DatabaseHelper.getInstance();
        this.mahasiswaController = new MahasiswaController();
        this.dosenController = new DosenController();
        initializeView();
    }

    /**
     * Initialize the login view
     */
    private void initializeView() {
        stage = new Stage();
        stage.setTitle("Login - Sistem Akademik");

        // Create login form
        VBox loginBox = new VBox(20);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(40));
        loginBox.setStyle("-fx-background-color: #f0f0f0;");

        // Title
        Label titleLabel = new Label("Sistem Akademik Universitas");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #2E86AB;");

        Label subtitleLabel = new Label("Silakan login untuk melanjutkan");
        subtitleLabel.setFont(Font.font("System", 14));
        subtitleLabel.setStyle("-fx-text-fill: #666;");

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
        demoLabel.setFont(Font.font("System", 12));
        demoLabel.setStyle("-fx-text-fill: #666;");

        HBox demoButtonsBox = new HBox(10);
        demoButtonsBox.setAlignment(Pos.CENTER);

        Button demoMahasiswaBtn = new Button("Demo Mahasiswa");
        demoMahasiswaBtn.setStyle("-fx-background-color: #A23B72; -fx-text-fill: white; -fx-font-size: 12px;");
        demoMahasiswaBtn.setPrefWidth(150);

        Button demoDosenBtn = new Button("Demo Dosen");
        demoDosenBtn.setStyle("-fx-background-color: #1B4332; -fx-text-fill: white; -fx-font-size: 12px;");
        demoDosenBtn.setPrefWidth(150);

        Button demoAdminBtn = new Button("Demo Admin");
        demoAdminBtn.setStyle("-fx-background-color: #C73E1D; -fx-text-fill: white; -fx-font-size: 12px;");
        demoAdminBtn.setPrefWidth(150);

        demoButtonsBox.getChildren().addAll(demoMahasiswaBtn, demoDosenBtn, demoAdminBtn);

        // Add all components to login box
        loginBox.getChildren().addAll(
                titleLabel, subtitleLabel,
                userTypeLabel, userTypeCombo,
                usernameLabel, usernameField,
                passwordLabel, passwordField,
                loginButton,
                demoLabel, demoButtonsBox
        );

        // Event handlers
        loginButton.setOnAction(e -> {
            String userType = userTypeCombo.getValue();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty()) {
                showAlert("Error", "Username tidak boleh kosong!");
                return;
            }

            handleLogin(userType, username, password);
        });

        demoMahasiswaBtn.setOnAction(e -> {
            openMahasiswaDashboard("2023001001");
        });

        demoDosenBtn.setOnAction(e -> {
            openDosenDashboard("196801011993031001");
        });

        demoAdminBtn.setOnAction(e -> {
            openAdminDashboard();
        });

        // Enter key handler
        passwordField.setOnAction(e -> loginButton.fire());

        Scene loginScene = new Scene(loginBox, 400, 650);
        stage.setScene(loginScene);
        stage.setResizable(false);
    }

    /**
     * Handle login process
     */
    private void handleLogin(String userType, String username, String password) {
        try {
            switch (userType) {
                case "Mahasiswa":
                    if (authenticateMahasiswa(username, password)) {
                        openMahasiswaDashboard(username);
                    } else {
                        showAlert("Login Gagal", "NIM atau password salah!");
                    }
                    break;

                case "Dosen":
                    if (authenticateDosen(username, password)) {
                        openDosenDashboard(username);
                    } else {
                        showAlert("Login Gagal", "NIP atau password salah!");
                    }
                    break;

                case "Admin":
                    if (authenticateAdmin(username, password)) {
                        openAdminDashboard();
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
     * Open mahasiswa dashboard
     */
    private void openMahasiswaDashboard(String nim) {
        try {
            // Create mahasiswa dashboard programmatically
            VBox dashboardBox = new VBox(20);
            dashboardBox.setPadding(new Insets(20));
            dashboardBox.setStyle("-fx-background-color: #f8f9fa;");

            Label welcomeLabel = new Label("Dashboard Mahasiswa");
            welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
            welcomeLabel.setStyle("-fx-text-fill: #2E86AB;");

            Mahasiswa mahasiswa = getMahasiswaData(nim);
            if (mahasiswa != null) {
                Label profileLabel = new Label(String.format("Selamat datang, %s (%s)",
                        mahasiswa.getNama(), mahasiswa.getNim()));
                profileLabel.setFont(Font.font("System", 16));
                profileLabel.setStyle("-fx-text-fill: #666;");

                Label prodiLabel = new Label("Program Studi: " + mahasiswa.getProdi());
                Label semesterLabel = new Label("Semester: " + mahasiswa.getSemester());

                Button logoutBtn = new Button("Logout");
                logoutBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
                logoutBtn.setOnAction(e -> {
                    Stage currentStage = (Stage) logoutBtn.getScene().getWindow();
                    currentStage.close();
                    show();
                });

                dashboardBox.getChildren().addAll(
                        welcomeLabel, profileLabel, prodiLabel, semesterLabel, logoutBtn
                );
            }

            Scene scene = new Scene(dashboardBox, 800, 600);
            Stage dashboardStage = new Stage();
            dashboardStage.setTitle("Dashboard Mahasiswa - " + nim);
            dashboardStage.setScene(scene);
            dashboardStage.show();

            stage.close();

        } catch (Exception e) {
            showAlert("Error", "Gagal membuka dashboard mahasiswa: " + e.getMessage());
        }
    }

    /**
     * Open dosen dashboard
     */
    private void openDosenDashboard(String nip) {
        try {
            // Create dosen dashboard programmatically
            VBox dashboardBox = new VBox(20);
            dashboardBox.setPadding(new Insets(20));
            dashboardBox.setStyle("-fx-background-color: #f8f9fa;");

            Label welcomeLabel = new Label("Dashboard Dosen");
            welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
            welcomeLabel.setStyle("-fx-text-fill: #1B4332;");

            Dosen dosen = getDosenData(nip);
            if (dosen != null) {
                Label profileLabel = new Label(String.format("Selamat datang, %s (%s)",
                        dosen.getNama(), dosen.getNip()));
                profileLabel.setFont(Font.font("System", 16));
                profileLabel.setStyle("-fx-text-fill: #666;");

                Label jabatanLabel = new Label("Jabatan: " + dosen.getJabatan());

                Button logoutBtn = new Button("Logout");
                logoutBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
                logoutBtn.setOnAction(e -> {
                    Stage currentStage = (Stage) logoutBtn.getScene().getWindow();
                    currentStage.close();
                    show();
                });

                dashboardBox.getChildren().addAll(
                        welcomeLabel, profileLabel, jabatanLabel, logoutBtn
                );
            }

            Scene scene = new Scene(dashboardBox, 800, 600);
            Stage dashboardStage = new Stage();
            dashboardStage.setTitle("Dashboard Dosen - " + nip);
            dashboardStage.setScene(scene);
            dashboardStage.show();

            stage.close();

        } catch (Exception e) {
            showAlert("Error", "Gagal membuka dashboard dosen: " + e.getMessage());
        }
    }

    /**
     * Open admin dashboard
     */
    private void openAdminDashboard() {
        try {
            DashboardView dashboardView = new DashboardView();
            dashboardView.show();
            stage.close();
        } catch (Exception e) {
            showAlert("Error", "Gagal membuka dashboard admin: " + e.getMessage());
        }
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
     * Show alert dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show the login view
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

    /**
     * Get view method for compatibility
     */
    public VBox getView() {
        // Return a simple VBox for compatibility
        VBox view = new VBox();
        view.getChildren().add(new Label("Login View"));
        return view;
    }
}