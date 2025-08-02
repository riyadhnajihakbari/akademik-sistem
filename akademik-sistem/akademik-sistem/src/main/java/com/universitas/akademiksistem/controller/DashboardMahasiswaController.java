package com.universitas.akademiksistem.controller;

import com.universitas.akademiksistem.model.Mahasiswa;
import com.universitas.akademiksistem.model.MataKuliah;
import com.universitas.akademiksistem.model.Nilai;
import com.universitas.akademiksistem.database.DatabaseHelper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Controller untuk Dashboard Mahasiswa
 */
public class DashboardMahasiswaController implements Initializable {

    // Header Components
    @FXML private Label welcomeLabel;
    @FXML private Label profileLabel;
    @FXML private Button logoutBtn;

    // Info Cards
    @FXML private Label ipkLabel;
    @FXML private Label sksLabel;
    @FXML private Label activeCourseLabel;
    @FXML private Label creditLabel;
    @FXML private Label semesterLabel;
    @FXML private Label yearLabel;

    // Mata Kuliah Tab
    @FXML private TextField searchMataKuliahField;
    @FXML private Button searchMataKuliahBtn;
    @FXML private TableView<MataKuliah> mataKuliahTable;
    @FXML private TableColumn<MataKuliah, String> kodeMKColumn;
    @FXML private TableColumn<MataKuliah, String> namaMKColumn;
    @FXML private TableColumn<MataKuliah, Integer> sksColumn;
    @FXML private TableColumn<MataKuliah, String> dosenColumn;
    @FXML private TableColumn<MataKuliah, Double> nilaiColumn;
    @FXML private TableColumn<MataKuliah, String> gradeColumn;

    // Transkrip Tab
    @FXML private ComboBox<String> semesterFilterCombo;
    @FXML private Button printTranscriptBtn;
    @FXML private VBox transcriptContainer;
    @FXML private Label totalSKSLabel;
    @FXML private Label ipkFinalLabel;

    // Profil Tab
    @FXML private Label nimLabel;
    @FXML private TextField namaField;
    @FXML private TextField emailField;
    @FXML private TextArea alamatField;
    @FXML private Label prodiLabel;
    @FXML private Label semesterProfilLabel;
    @FXML private Label tahunMasukLabel;
    @FXML private Button updateProfileBtn;
    @FXML private Button changePasswordBtn;

    // Main Components
    @FXML private TabPane mainTabPane;

    // Data
    private Mahasiswa currentMahasiswa;
    private DatabaseHelper dbHelper;
    private ObservableList<MataKuliah> mataKuliahList;
    private List<Nilai> nilaiList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dbHelper = DatabaseHelper.getInstance();
        mataKuliahList = FXCollections.observableArrayList();
        nilaiList = new ArrayList<>();

        // Initialize components
        initializeTableColumns();
        initializeSemesterFilter();

        // Load sample data (replace with actual login data)
        loadMahasiswaData("2023001001");

        // Setup event handlers
        setupEventHandlers();
    }

    /**
     * Initialize table columns
     */
    private void initializeTableColumns() {
        kodeMKColumn.setCellValueFactory(new PropertyValueFactory<>("kodeMK"));
        namaMKColumn.setCellValueFactory(new PropertyValueFactory<>("namaMK"));
        sksColumn.setCellValueFactory(new PropertyValueFactory<>("sks"));
        dosenColumn.setCellValueFactory(new PropertyValueFactory<>("dosenNama"));
        nilaiColumn.setCellValueFactory(new PropertyValueFactory<>("nilai"));
        gradeColumn.setCellValueFactory(new PropertyValueFactory<>("grade"));

        mataKuliahTable.setItems(mataKuliahList);
    }

    /**
     * Initialize semester filter
     */
    private void initializeSemesterFilter() {
        semesterFilterCombo.getItems().addAll("Semua", "1", "2", "3", "4", "5", "6", "7", "8");
        semesterFilterCombo.setValue("Semua");
        semesterFilterCombo.setOnAction(e -> loadTranscriptData());
    }

    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        searchMataKuliahField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                loadMataKuliahData();
            }
        });

        searchMataKuliahField.setOnAction(e -> handleSearchMataKuliah());
    }

    /**
     * Load mahasiswa data
     */
    private void loadMahasiswaData(String nim) {
        try {
            String query = """
                SELECT m.nim, m.prodi, m.semester, m.id_person, m.created_at,
                       p.id, p.nama, p.email, p.alamat
                FROM mahasiswa m
                JOIN person p ON m.id_person = p.id
                WHERE m.nim = ?
                """;

            ResultSet rs = dbHelper.executeQuery(query, nim);
            if (rs.next()) {
                currentMahasiswa = new Mahasiswa();
                currentMahasiswa.setNim(rs.getString("nim"));
                currentMahasiswa.setNama(rs.getString("nama"));
                currentMahasiswa.setEmail(rs.getString("email"));
                currentMahasiswa.setAlamat(rs.getString("alamat"));
                currentMahasiswa.setProdi(rs.getString("prodi"));
                currentMahasiswa.setSemester(rs.getInt("semester"));
                currentMahasiswa.setIdPerson(rs.getInt("id_person"));

                updateUI();
                loadMataKuliahData();
                loadTranscriptData();
            }
        } catch (SQLException e) {
            showAlert("Error", "Gagal memuat data mahasiswa: " + e.getMessage());
        }
    }

    /**
     * Update UI components
     */
    private void updateUI() {
        if (currentMahasiswa == null) return;

        // Update header
        welcomeLabel.setText("Selamat Datang, " + currentMahasiswa.getNama() + "!");
        profileLabel.setText(String.format("NIM: %s | Semester: %d | Prodi: %s",
                currentMahasiswa.getNim(), currentMahasiswa.getSemester(), currentMahasiswa.getProdi()));

        // Update info cards
        semesterLabel.setText(String.valueOf(currentMahasiswa.getSemester()));
        yearLabel.setText("Tahun " + getCurrentAcademicYear());

        // Update profil tab
        nimLabel.setText(currentMahasiswa.getNim());
        namaField.setText(currentMahasiswa.getNama());
        emailField.setText(currentMahasiswa.getEmail());
        alamatField.setText(currentMahasiswa.getAlamat());
        prodiLabel.setText(currentMahasiswa.getProdi());
        semesterProfilLabel.setText(String.valueOf(currentMahasiswa.getSemester()));
        tahunMasukLabel.setText(currentMahasiswa.getTahunAngkatan());

        // Calculate and update academic progress
        calculateAcademicProgress();
    }

    /**
     * Load mata kuliah data
     */
    private void loadMataKuliahData() {
        if (currentMahasiswa == null) return;

        mataKuliahList.clear();

        try {
            String query = """
                SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester,
                       d.nip, p.nama as dosen_nama,
                       n.nilai, n.grade
                FROM matakuliah mk
                LEFT JOIN dosen d ON mk.dosen_nip = d.nip
                LEFT JOIN person p ON d.id_person = p.id
                LEFT JOIN nilai n ON mk.kode_mk = n.kode_mk AND n.nim_mahasiswa = ?
                WHERE mk.semester <= ?
                ORDER BY mk.semester, mk.kode_mk
                """;

            ResultSet rs = dbHelper.executeQuery(query, currentMahasiswa.getNim(), currentMahasiswa.getSemester());

            while (rs.next()) {
                MataKuliah mk = new MataKuliah();
                mk.setKodeMK(rs.getString("kode_mk"));
                mk.setNamaMK(rs.getString("nama_mk"));
                mk.setSks(rs.getInt("sks"));
                mk.setSemester(rs.getInt("semester"));
                mk.setDosenNip(rs.getString("nip"));
                mk.setDosenNama(rs.getString("dosen_nama"));
                mk.setNilai(rs.getDouble("nilai"));
                mk.setGrade(rs.getString("grade"));

                mataKuliahList.add(mk);
            }

            // Update active courses count
            long activeCourses = mataKuliahList.stream()
                    .filter(mk -> mk.getSemester() == currentMahasiswa.getSemester())
                    .count();

            int activeCredits = mataKuliahList.stream()
                    .filter(mk -> mk.getSemester() == currentMahasiswa.getSemester())
                    .mapToInt(MataKuliah::getSks)
                    .sum();

            activeCourseLabel.setText(activeCourses + " Mata Kuliah");
            creditLabel.setText(activeCredits + " SKS");

        } catch (SQLException e) {
            showAlert("Error", "Gagal memuat data mata kuliah: " + e.getMessage());
        }
    }

    /**
     * Load transcript data
     */
    private void loadTranscriptData() {
        if (currentMahasiswa == null) return;

        transcriptContainer.getChildren().clear();

        try {
            String semesterFilter = semesterFilterCombo.getValue();
            String query;

            if ("Semua".equals(semesterFilter)) {
                query = """
                    SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester,
                           n.nilai, n.grade
                    FROM matakuliah mk
                    JOIN nilai n ON mk.kode_mk = n.kode_mk
                    WHERE n.nim_mahasiswa = ?
                    ORDER BY mk.semester, mk.kode_mk
                    """;
            } else {
                query = """
                    SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester,
                           n.nilai, n.grade
                    FROM matakuliah mk
                    JOIN nilai n ON mk.kode_mk = n.kode_mk
                    WHERE n.nim_mahasiswa = ? AND mk.semester = ?
                    ORDER BY mk.kode_mk
                    """;
            }

            ResultSet rs;
            if ("Semua".equals(semesterFilter)) {
                rs = dbHelper.executeQuery(query, currentMahasiswa.getNim());
            } else {
                rs = dbHelper.executeQuery(query, currentMahasiswa.getNim(), Integer.parseInt(semesterFilter));
            }

            Map<Integer, List<Nilai>> nilaiPerSemester = new HashMap<>();

            while (rs.next()) {
                Nilai nilai = new Nilai();
                nilai.setKodeMK(rs.getString("kode_mk"));
                nilai.setNamaMK(rs.getString("nama_mk"));
                nilai.setSks(rs.getInt("sks"));
                nilai.setSemester(rs.getInt("semester"));
                nilai.setNilai(rs.getDouble("nilai"));
                nilai.setGrade(rs.getString("grade"));

                nilaiPerSemester.computeIfAbsent(nilai.getSemester(), k -> new ArrayList<>()).add(nilai);
            }

            // Display transcript by semester
            for (Map.Entry<Integer, List<Nilai>> entry : nilaiPerSemester.entrySet()) {
                VBox semesterBox = createSemesterTranscriptBox(entry.getKey(), entry.getValue());
                transcriptContainer.getChildren().add(semesterBox);
            }

        } catch (SQLException e) {
            showAlert("Error", "Gagal memuat data transkrip: " + e.getMessage());
        }
    }

    /**
     * Create semester transcript box
     */
    private VBox createSemesterTranscriptBox(int semester, List<Nilai> nilaiList) {
        VBox semesterBox = new VBox(10);
        semesterBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 15;");

        // Semester header
        Label semesterHeader = new Label("Semester " + semester);
        semesterHeader.setFont(Font.font("System", FontWeight.BOLD, 16));
        semesterBox.getChildren().add(semesterHeader);

        // Courses table
        for (Nilai nilai : nilaiList) {
            HBox courseBox = new HBox(10);
            courseBox.setStyle("-fx-padding: 5;");

            Label kodeLabel = new Label(nilai.getKodeMK());
            kodeLabel.setPrefWidth(80);

            Label namaLabel = new Label(nilai.getNamaMK());
            namaLabel.setPrefWidth(250);

            Label sksLabel = new Label(String.valueOf(nilai.getSks()));
            sksLabel.setPrefWidth(40);

            Label nilaiLabel = new Label(String.format("%.2f", nilai.getNilai()));
            nilaiLabel.setPrefWidth(60);

            Label gradeLabel = new Label(nilai.getGrade());
            gradeLabel.setPrefWidth(40);
            gradeLabel.setStyle("-fx-font-weight: bold;");

            courseBox.getChildren().addAll(kodeLabel, namaLabel, sksLabel, nilaiLabel, gradeLabel);
            semesterBox.getChildren().add(courseBox);
        }

        // Semester summary
        int totalSKS = nilaiList.stream().mapToInt(Nilai::getSks).sum();
        double totalNilai = nilaiList.stream().mapToDouble(n -> n.getNilai() * n.getSks()).sum();
        double ips = totalSKS > 0 ? totalNilai / totalSKS : 0;

        Label summaryLabel = new Label(String.format("Total SKS: %d | IPS: %.2f", totalSKS, ips));
        summaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2E86AB;");
        semesterBox.getChildren().add(summaryLabel);

        return semesterBox;
    }

    /**
     * Calculate academic progress
     */
    private void calculateAcademicProgress() {
        if (currentMahasiswa == null) return;

        try {
            String query = """
                SELECT SUM(mk.sks) as total_sks, 
                       SUM(mk.sks * n.nilai) as total_nilai_sks
                FROM matakuliah mk
                JOIN nilai n ON mk.kode_mk = n.kode_mk
                WHERE n.nim_mahasiswa = ?
                """;

            ResultSet rs = dbHelper.executeQuery(query, currentMahasiswa.getNim());

            if (rs.next()) {
                int totalSKS = rs.getInt("total_sks");
                double totalNilaiSKS = rs.getDouble("total_nilai_sks");
                double ipk = totalSKS > 0 ? totalNilaiSKS / totalSKS : 0;

                ipkLabel.setText(String.format("IPK: %.2f", ipk));
                sksLabel.setText(String.format("SKS: %d/144", totalSKS));
                totalSKSLabel.setText(String.format("Total SKS: %d", totalSKS));
                ipkFinalLabel.setText(String.format("IPK: %.2f", ipk));
            }

        } catch (SQLException e) {
            System.err.println("Error calculating academic progress: " + e.getMessage());
        }
    }

    /**
     * Event Handlers
     */

    @FXML
    private void handleSearchMataKuliah() {
        String keyword = searchMataKuliahField.getText().trim();

        if (keyword.isEmpty()) {
            loadMataKuliahData();
            return;
        }

        ObservableList<MataKuliah> filteredList = mataKuliahList.filtered(mk ->
                mk.getKodeMK().toLowerCase().contains(keyword.toLowerCase()) ||
                        mk.getNamaMK().toLowerCase().contains(keyword.toLowerCase())
        );

        mataKuliahTable.setItems(filteredList);
    }

    @FXML
    private void handlePrintTranscript() {
        showAlert("Info", "Fitur cetak transkrip akan segera tersedia!");
    }

    @FXML
    private void handleUpdateProfile() {
        if (currentMahasiswa == null) return;

        String nama = namaField.getText().trim();
        String email = emailField.getText().trim();
        String alamat = alamatField.getText().trim();

        if (nama.isEmpty() || email.isEmpty() || alamat.isEmpty()) {
            showAlert("Error", "Semua field harus diisi!");
            return;
        }

        try {
            dbHelper.beginTransaction();

            String query = "UPDATE person SET nama = ?, email = ?, alamat = ? WHERE id = ?";
            int result = dbHelper.executeUpdate(query, nama, email, alamat, currentMahasiswa.getIdPerson());

            if (result > 0) {
                dbHelper.commitTransaction();
                currentMahasiswa.setNama(nama);
                currentMahasiswa.setEmail(email);
                currentMahasiswa.setAlamat(alamat);
                updateUI();
                showAlert("Success", "Profil berhasil diperbarui!");
            } else {
                dbHelper.rollbackTransaction();
                showAlert("Error", "Gagal memperbarui profil!");
            }

        } catch (SQLException e) {
            try {
                dbHelper.rollbackTransaction();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            showAlert("Error", "Gagal memperbarui profil: " + e.getMessage());
        }
    }

    @FXML
    private void handleChangePassword() {
        showAlert("Info", "Fitur ubah password akan segera tersedia!");
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Konfirmasi Logout");
        alert.setContentText("Apakah Anda yakin ingin keluar?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Close current window
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            stage.close();

            // Here you would typically show login window again
            showAlert("Info", "Logout berhasil!");
        }
    }

    /**
     * Utility methods
     */

    private String getCurrentAcademicYear() {
        int currentYear = LocalDateTime.now().getYear();
        return currentYear + "/" + (currentYear + 1);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Set current mahasiswa (called from login)
     */
    public void setCurrentMahasiswa(Mahasiswa mahasiswa) {
        this.currentMahasiswa = mahasiswa;
        updateUI();
        loadMataKuliahData();
        loadTranscriptData();
    }
}