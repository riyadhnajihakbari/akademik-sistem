package com.universitas.akademiksistem.controller;

import com.universitas.akademiksistem.model.Dosen;
import com.universitas.akademiksistem.model.MataKuliah;
import com.universitas.akademiksistem.database.DatabaseHelper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller untuk Dashboard Dosen
 */
public class DashboardDosenController implements Initializable {

    @FXML private Label welcomeLabel;
    @FXML private Label dosenInfoLabel;
    @FXML private Label jabatanLabel;
    @FXML private Label matakuliahCountLabel;
    @FXML private Label mahasiswaCountLabel;
    @FXML private Label nilaiCountLabel;
    @FXML private Label lastLoginLabel;

    @FXML private ListView<String> matakuliahListView;
    @FXML private VBox aktivitasContainer;

    @FXML private Button profileButton;
    @FXML private Button logoutButton;
    @FXML private Button inputNilaiButton;
    @FXML private Button lihatNilaiButton;
    @FXML private Button refreshButton;
    @FXML private Button kelolaNilaiButton;
    @FXML private Button laporanButton;
    @FXML private Button jadwalButton;

    private Dosen currentDosen;
    private DatabaseHelper dbHelper;
    private ObservableList<String> matakuliahData;

    public DashboardDosenController() {
        dbHelper = DatabaseHelper.getInstance();
        matakuliahData = FXCollections.observableArrayList();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize ListView
        matakuliahListView.setItems(matakuliahData);

        // Set custom cell factory for better display
        matakuliahListView.setCellFactory(listView -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setStyle("-fx-padding: 8; -fx-font-size: 13px;");
                }
            }
        });

        // Set current time for last login
        updateLastLoginTime();

        // Load initial data (will be updated when setCurrentDosen is called)
        loadDashboardData();
    }

    /**
     * Set current dosen and update dashboard
     */
    public void setCurrentDosen(Dosen dosen) {
        this.currentDosen = dosen;
        if (dosen != null) {
            updateDosenInfo();
            loadDashboardData();
        }
    }

    /**
     * Update dosen information display
     */
    private void updateDosenInfo() {
        if (currentDosen != null) {
            dosenInfoLabel.setText("Selamat datang, " + currentDosen.getNama() + " (" + currentDosen.getNip() + ")");
            jabatanLabel.setText("Jabatan: " + (currentDosen.getJabatan() != null ? currentDosen.getJabatan() : "Dosen"));
        }
    }

    /**
     * Load dashboard data
     */
    private void loadDashboardData() {
        if (currentDosen == null) return;

        loadMataKuliahData();
        loadStatistics();
        loadRecentActivities();
    }

    /**
     * Load mata kuliah data
     */
    private void loadMataKuliahData() {
        try {
            String query = """
                SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester
                FROM matakuliah mk
                WHERE mk.dosen_nip = ?
                ORDER BY mk.semester, mk.kode_mk
                """;

            ResultSet rs = dbHelper.executeQuery(query, currentDosen.getNip());
            matakuliahData.clear();

            while (rs.next()) {
                String mkInfo = String.format("%s - %s (Sem %d, %d SKS)",
                        rs.getString("kode_mk"),
                        rs.getString("nama_mk"),
                        rs.getInt("semester"),
                        rs.getInt("sks")
                );
                matakuliahData.add(mkInfo);
            }

        } catch (SQLException e) {
            System.err.println("Error loading mata kuliah data: " + e.getMessage());
            showAlert("Error", "Gagal memuat data mata kuliah: " + e.getMessage());
        }
    }

    /**
     * Load statistics
     */
    private void loadStatistics() {
        try {
            // Count mata kuliah
            String mkQuery = "SELECT COUNT(*) FROM matakuliah WHERE dosen_nip = ?";
            ResultSet rs = dbHelper.executeQuery(mkQuery, currentDosen.getNip());
            int mkCount = 0;
            if (rs.next()) {
                mkCount = rs.getInt(1);
            }
            matakuliahCountLabel.setText(String.valueOf(mkCount));

            // Count mahasiswa (from enrolled courses)
            String mahasiswaQuery = """
                SELECT COUNT(DISTINCT n.nim) 
                FROM nilai n 
                JOIN matakuliah mk ON n.kode_mk = mk.kode_mk 
                WHERE mk.dosen_nip = ?
                """;
            rs = dbHelper.executeQuery(mahasiswaQuery, currentDosen.getNip());
            int mahasiswaCount = 0;
            if (rs.next()) {
                mahasiswaCount = rs.getInt(1);
            }
            mahasiswaCountLabel.setText(String.valueOf(mahasiswaCount));

            // Count nilai
            String nilaiQuery = """
                SELECT COUNT(*) 
                FROM nilai n 
                JOIN matakuliah mk ON n.kode_mk = mk.kode_mk 
                WHERE mk.dosen_nip = ?
                """;
            rs = dbHelper.executeQuery(nilaiQuery, currentDosen.getNip());
            int nilaiCount = 0;
            if (rs.next()) {
                nilaiCount = rs.getInt(1);
            }
            nilaiCountLabel.setText(String.valueOf(nilaiCount));

        } catch (SQLException e) {
            System.err.println("Error loading statistics: " + e.getMessage());
        }
    }

    /**
     * Load recent activities
     */
    private void loadRecentActivities() {
        try {
            aktivitasContainer.getChildren().clear();

            // Get recent nilai input
            String recentNilaiQuery = """
                SELECT n.nim, p.nama, n.kode_mk, mk.nama_mk, n.nilai, n.grade, n.created_at
                FROM nilai n
                JOIN mahasiswa m ON n.nim = m.nim
                JOIN person p ON m.id_person = p.id
                JOIN matakuliah mk ON n.kode_mk = mk.kode_mk
                WHERE mk.dosen_nip = ?
                ORDER BY n.created_at DESC
                LIMIT 10
                """;

            ResultSet rs = dbHelper.executeQuery(recentNilaiQuery, currentDosen.getNip());

            while (rs.next()) {
                String activity = String.format("Nilai %s - %s (%s): %s (%s)",
                        rs.getString("kode_mk"),
                        rs.getString("nama_mk"),
                        rs.getString("nama"),
                        rs.getDouble("nilai"),
                        rs.getString("grade")
                );

                VBox activityItem = createActivityItem("📊", activity, rs.getString("created_at"));
                aktivitasContainer.getChildren().add(activityItem);
            }

            // Add placeholder if no activities
            if (aktivitasContainer.getChildren().isEmpty()) {
                Label noActivity = new Label("Belum ada aktivitas terbaru");
                noActivity.setStyle("-fx-text-fill: #666; -fx-font-style: italic; -fx-padding: 20;");
                aktivitasContainer.getChildren().add(noActivity);
            }

        } catch (SQLException e) {
            System.err.println("Error loading activities: " + e.getMessage());
        }
    }

    /**
     * Create activity item
     */
    private VBox createActivityItem(String icon, String text, String timestamp) {
        VBox item = new VBox(5);
        item.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 5; -fx-padding: 10; -fx-border-color: #dee2e6; -fx-border-radius: 5;");

        HBox header = new HBox(10);
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 14px;");

        Label textLabel = new Label(text);
        textLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #333;");
        textLabel.setWrapText(true);

        header.getChildren().addAll(iconLabel, textLabel);

        Label timeLabel = new Label(formatTimestamp(timestamp));
        timeLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");

        item.getChildren().addAll(header, timeLabel);
        return item;
    }

    /**
     * Format timestamp for display
     */
    private String formatTimestamp(String timestamp) {
        try {
            if (timestamp != null) {
                LocalDateTime dateTime = LocalDateTime.parse(timestamp.replace(" ", "T"));
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                return dateTime.format(formatter);
            }
        } catch (Exception e) {
            // Return original if parsing fails
        }
        return timestamp != null ? timestamp : "";
    }

    /**
     * Update last login time
     */
    private void updateLastLoginTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        lastLoginLabel.setText("Last login: " + now.format(formatter));
    }

    // Event Handlers

    @FXML
    private void handleLogout() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Logout");
        confirmAlert.setHeaderText("Keluar dari Sistem");
        confirmAlert.setContentText("Apakah Anda yakin ingin keluar dari sistem?");

        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Close current window and show login
            Stage currentStage = (Stage) logoutButton.getScene().getWindow();
            currentStage.close();

            // You might want to show login window here
            // new LoginView().show();
        }
    }

    @FXML
    private void handleInputNilai() {
        String selectedMK = matakuliahListView.getSelectionModel().getSelectedItem();
        if (selectedMK == null) {
            showAlert("Peringatan", "Pilih mata kuliah terlebih dahulu!");
            return;
        }

        // Extract kode MK from selected item
        String kodeMK = selectedMK.split(" - ")[0];

        // Open nilai input dialog or window
        showNilaiInputDialog(kodeMK);
    }

    @FXML
    private void handleLihatNilai() {
        String selectedMK = matakuliahListView.getSelectionModel().getSelectedItem();
        if (selectedMK == null) {
            showAlert("Peringatan", "Pilih mata kuliah terlebih dahulu!");
            return;
        }

        String kodeMK = selectedMK.split(" - ")[0];
        showNilaiListDialog(kodeMK);
    }

    @FXML
    private void handleRefresh() {
        loadDashboardData();
        showAlert("Info", "Data berhasil direfresh!");
    }

    @FXML
    private void handleKelolaNilai() {
        // Open nilai management window
        showAlert("Info", "Fitur kelola nilai akan segera tersedia!");
    }

    @FXML
    private void handleLaporan() {
        // Generate report
        showAlert("Info", "Fitur laporan akan segera tersedia!");
    }

    @FXML
    private void handleJadwal() {
        // Show teaching schedule
        showAlert("Info", "Fitur jadwal mengajar akan segera tersedia!");
    }

    /**
     * Show nilai input dialog
     */
    private void showNilaiInputDialog(String kodeMK) {
        // Create simple nilai input dialog
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Input Nilai - " + kodeMK);
        dialog.setHeaderText("Input nilai untuk mata kuliah " + kodeMK);

        // Create dialog content
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        TextField nimField = new TextField();
        nimField.setPromptText("Masukkan NIM mahasiswa");

        TextField nilaiField = new TextField();
        nilaiField.setPromptText("Masukkan nilai (0-100)");

        ComboBox<String> gradeCombo = new ComboBox<>();
        gradeCombo.getItems().addAll("A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "E");
        gradeCombo.setPromptText("Pilih grade");

        content.getChildren().addAll(
                new Label("NIM Mahasiswa:"), nimField,
                new Label("Nilai:"), nilaiField,
                new Label("Grade:"), gradeCombo
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                String nim = nimField.getText().trim();
                double nilai = Double.parseDouble(nilaiField.getText().trim());
                String grade = gradeCombo.getValue();

                if (nim.isEmpty() || grade == null) {
                    showAlert("Error", "Semua field harus diisi!");
                    return;
                }

                // Insert or update nilai
                String insertQuery = """
                    INSERT INTO nilai (nim, kode_mk, nilai, grade) 
                    VALUES (?, ?, ?, ?)
                    ON DUPLICATE KEY UPDATE nilai = VALUES(nilai), grade = VALUES(grade)
                    """;

                int result = dbHelper.executeUpdate(insertQuery, nim, kodeMK, nilai, grade);

                if (result > 0) {
                    showAlert("Sukses", "Nilai berhasil disimpan!");
                    loadDashboardData(); // Refresh data
                } else {
                    showAlert("Error", "Gagal menyimpan nilai!");
                }

            } catch (NumberFormatException e) {
                showAlert("Error", "Nilai harus berupa angka yang valid!");
            } catch (SQLException e) {
                showAlert("Error", "Error database: " + e.getMessage());
            }
        }
    }

    /**
     * Show nilai list dialog
     */
    private void showNilaiListDialog(String kodeMK) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Daftar Nilai - " + kodeMK);
        dialog.setHeaderText("Daftar nilai mahasiswa untuk mata kuliah " + kodeMK);

        // Create table for nilai
        TableView<String[]> table = new TableView<>();
        table.setPrefHeight(400);

        TableColumn<String[], String> nimCol = new TableColumn<>("NIM");
        nimCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));

        TableColumn<String[], String> namaCol = new TableColumn<>("Nama");
        namaCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));

        TableColumn<String[], String> nilaiCol = new TableColumn<>("Nilai");
        nilaiCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[2]));

        TableColumn<String[], String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[3]));

        table.getColumns().addAll(nimCol, namaCol, nilaiCol, gradeCol);

        // Load data
        ObservableList<String[]> nilaiData = FXCollections.observableArrayList();
        try {
            String query = """
                SELECT n.nim, p.nama, n.nilai, n.grade
                FROM nilai n
                JOIN mahasiswa m ON n.nim = m.nim
                JOIN person p ON m.id_person = p.id
                WHERE n.kode_mk = ?
                ORDER BY p.nama
                """;

            ResultSet rs = dbHelper.executeQuery(query, kodeMK);
            while (rs.next()) {
                String[] row = {
                        rs.getString("nim"),
                        rs.getString("nama"),
                        String.valueOf(rs.getDouble("nilai")),
                        rs.getString("grade")
                };
                nilaiData.add(row);
            }
        } catch (SQLException e) {
            showAlert("Error", "Gagal memuat data nilai: " + e.getMessage());
        }

        table.setItems(nilaiData);
        dialog.getDialogPane().setContent(table);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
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
}