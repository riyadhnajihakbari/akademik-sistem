package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.controller.NilaiController;
import com.universitas.akademiksistem.controller.MahasiswaController;
import com.universitas.akademiksistem.controller.MatakuliahController;
import com.universitas.akademiksistem.model.Nilai;
import com.universitas.akademiksistem.model.Mahasiswa;
import com.universitas.akademiksistem.model.MataKuliah;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Optional;

/**
 * Content View untuk Nilai - FIXED VERSION WITH SCROLLPANE
 * Admin dan Dosen dapat mengelola nilai mahasiswa
 */
public class NilaiContentView {
    private NilaiController nilaiController;
    private MahasiswaController mahasiswaController;
    private MatakuliahController matakuliahController;
    private TableView<Nilai> table;
    private ObservableList<Nilai> nilaiList;
    private ScrollPane mainScrollPane; // ✅ Main ScrollPane

    // Form components
    private ComboBox<String> mahasiswaCombo;
    private ComboBox<String> matakuliahCombo;
    private TextField nilaiField;
    private ComboBox<String> gradeCombo;
    private TextField searchField;
    private ComboBox<String> filterCombo;

    // Data lists
    private ObservableList<Mahasiswa> mahasiswaList;
    private ObservableList<MataKuliah> matakuliahList;

    public NilaiContentView() {
        nilaiController = new NilaiController();
        mahasiswaController = new MahasiswaController();
        matakuliahController = new MatakuliahController();
        nilaiList = FXCollections.observableArrayList();
        mahasiswaList = FXCollections.observableArrayList();
        matakuliahList = FXCollections.observableArrayList();
        initializeContent();
    }

    /**
     * Initialize the content
     */
    private void initializeContent() {
        // ✅ CREATE MAIN SCROLLPANE
        mainScrollPane = new ScrollPane();
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setFitToHeight(true);
        mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Create main layout
        BorderPane content = new BorderPane();
        content.setPadding(new Insets(20));
        content.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Create header
        VBox header = createHeader();
        content.setTop(header);

        // ✅ WRAP MAIN CONTENT IN SCROLLABLE CONTAINER
        VBox mainContentContainer = new VBox(20);
        HBox mainContent = createMainContent();
        mainContentContainer.getChildren().add(mainContent);

        content.setCenter(mainContentContainer);

        // ✅ SET CONTENT TO SCROLLPANE
        mainScrollPane.setContent(content);

        // Load data
        loadData();
        loadMahasiswaData();
        loadMatakuliahData();
    }

    /**
     * Create header section
     */
    private VBox createHeader() {
        VBox header = new VBox(15);
        header.setPadding(new Insets(0, 0, 30, 0));

        // Title
        Label titleLabel = new Label("📊 Manajemen Data Nilai");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #8B2635; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label subtitleLabel = new Label("Kelola nilai mahasiswa untuk setiap mata kuliah");
        subtitleLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        subtitleLabel.setStyle("-fx-text-fill: #666666; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Search and filter section
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label searchLabel = new Label("Cari Nilai:");
        searchLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        searchField = new TextField();
        searchField.setPromptText("Masukkan NIM, nama, atau kode MK...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Button searchButton = new Button("🔍 Cari");
        searchButton.setStyle("-fx-background-color: #8B2635; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        searchButton.setOnAction(e -> handleSearch());

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setStyle("-fx-background-color: #A23B72; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        refreshButton.setOnAction(e -> loadData());

        // Filter by grade
        Label filterLabel = new Label("Filter Grade:");
        filterLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("Semua", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "E");
        filterCombo.setValue("Semua");
        filterCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        filterCombo.setOnAction(e -> handleFilter());

        searchBox.getChildren().addAll(searchLabel, searchField, searchButton, refreshButton,
                new Separator(), filterLabel, filterCombo);

        header.getChildren().addAll(titleLabel, subtitleLabel, searchBox);

        return header;
    }

    /**
     * Create main content section
     */
    private HBox createMainContent() {
        HBox mainContent = new HBox(30);

        // Create table section
        VBox tableSection = createTableSection();

        // Create form section
        VBox formSection = createFormSection();

        mainContent.getChildren().addAll(tableSection, formSection);

        return mainContent;
    }

    /**
     * Create table section
     */
    private VBox createTableSection() {
        VBox tableSection = new VBox(15);
        tableSection.setPrefWidth(800);
        tableSection.setMinWidth(600); // ✅ Minimum width for responsiveness

        Label tableLabel = new Label("📋 Daftar Nilai Mahasiswa");
        tableLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        tableLabel.setStyle("-fx-text-fill: #8B2635; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // ✅ WRAP TABLE IN SCROLLPANE
        ScrollPane tableScrollPane = new ScrollPane();
        tableScrollPane.setFitToWidth(true);
        tableScrollPane.setFitToHeight(true);
        tableScrollPane.setPrefHeight(400);
        tableScrollPane.setMinHeight(300);

        // Create table
        table = new TableView<>();
        table.setItems(nilaiList);
        table.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Create columns
        TableColumn<Nilai, String> nimColumn = new TableColumn<>("NIM");
        nimColumn.setCellValueFactory(new PropertyValueFactory<>("nimMahasiswa"));
        nimColumn.setPrefWidth(120);
        nimColumn.setMinWidth(100);

        TableColumn<Nilai, String> namaColumn = new TableColumn<>("Nama Mahasiswa");
        namaColumn.setCellValueFactory(new PropertyValueFactory<>("namaMahasiswa"));
        namaColumn.setPrefWidth(200);
        namaColumn.setMinWidth(150);

        TableColumn<Nilai, String> kodeMKColumn = new TableColumn<>("Kode MK");
        kodeMKColumn.setCellValueFactory(new PropertyValueFactory<>("kodeMk"));
        kodeMKColumn.setPrefWidth(100);
        kodeMKColumn.setMinWidth(80);

        TableColumn<Nilai, String> namaMKColumn = new TableColumn<>("Mata Kuliah");
        namaMKColumn.setCellValueFactory(new PropertyValueFactory<>("namaMatakuliah"));
        namaMKColumn.setPrefWidth(200);
        namaMKColumn.setMinWidth(150);

        TableColumn<Nilai, Integer> semesterColumn = new TableColumn<>("Semester");
        semesterColumn.setCellValueFactory(new PropertyValueFactory<>("semester"));
        semesterColumn.setPrefWidth(80);
        semesterColumn.setMinWidth(70);

        TableColumn<Nilai, Double> nilaiColumn = new TableColumn<>("Nilai");
        nilaiColumn.setCellValueFactory(new PropertyValueFactory<>("nilai"));
        nilaiColumn.setPrefWidth(70);
        nilaiColumn.setMinWidth(60);

        TableColumn<Nilai, String> gradeColumn = new TableColumn<>("Grade");
        gradeColumn.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeColumn.setPrefWidth(60);
        gradeColumn.setMinWidth(50);

        table.getColumns().addAll(nimColumn, namaColumn, kodeMKColumn, namaMKColumn, semesterColumn, nilaiColumn, gradeColumn);

        // Table selection listener
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });

        // ✅ Set table to scrollpane
        tableScrollPane.setContent(table);

        // Action buttons
        HBox actionButtons = new HBox(10);

        Button editButton = new Button("✏️ Edit Nilai");
        editButton.setStyle("-fx-background-color: #A23B72; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        editButton.setOnAction(e -> handleEdit());

        Button deleteButton = new Button("🗑️ Hapus Nilai");
        deleteButton.setStyle("-fx-background-color: #D00000; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        deleteButton.setOnAction(e -> handleDelete());

        Button statistikButton = new Button("📈 Statistik");
        statistikButton.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        statistikButton.setOnAction(e -> handleStatistik());

        actionButtons.getChildren().addAll(editButton, deleteButton, statistikButton);

        // Status label
        Label statusLabel = new Label("Total: " + nilaiList.size() + " nilai");
        statusLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #666; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        tableSection.getChildren().addAll(tableLabel, tableScrollPane, actionButtons, statusLabel);

        return tableSection;
    }

    /**
     * Create form section
     */
    private VBox createFormSection() {
        VBox formSection = new VBox(20);
        formSection.setPrefWidth(400);
        formSection.setMinWidth(350); // ✅ Minimum width for responsiveness
        formSection.setStyle(
                "-fx-border-color: #8B2635; " +
                        "-fx-border-radius: 10; " +
                        "-fx-padding: 25; " +
                        "-fx-background-color: #f8f9fa; " +
                        "-fx-background-radius: 10; " +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;"
        );

        Label formLabel = new Label("📝 Form Input Nilai");
        formLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        formLabel.setStyle("-fx-text-fill: #8B2635; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // ✅ WRAP FORM CONTENT IN SCROLLPANE
        ScrollPane formScrollPane = new ScrollPane();
        formScrollPane.setFitToWidth(true);
        formScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        formScrollPane.setPrefHeight(500);
        formScrollPane.setMinHeight(400);

        VBox formContent = new VBox(20);

        // Form fields
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(20);

        // Mahasiswa selection
        Label mahasiswaLabel = new Label("Mahasiswa:");
        mahasiswaLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        mahasiswaCombo = new ComboBox<>();
        mahasiswaCombo.setPromptText("Pilih mahasiswa");
        mahasiswaCombo.setPrefWidth(250);
        mahasiswaCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(mahasiswaLabel, 0, 0);
        formGrid.add(mahasiswaCombo, 1, 0);

        // Mata kuliah selection
        Label matakuliahLabel = new Label("Mata Kuliah:");
        matakuliahLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        matakuliahCombo = new ComboBox<>();
        matakuliahCombo.setPromptText("Pilih mata kuliah");
        matakuliahCombo.setPrefWidth(250);
        matakuliahCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(matakuliahLabel, 0, 1);
        formGrid.add(matakuliahCombo, 1, 1);

        // Nilai field
        Label nilaiLabel = new Label("Nilai (0-100):");
        nilaiLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        nilaiField = new TextField();
        nilaiField.setPromptText("Masukkan nilai");
        nilaiField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(nilaiLabel, 0, 2);
        formGrid.add(nilaiField, 1, 2);

        // Grade selection
        Label gradeLabel = new Label("Grade:");
        gradeLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        gradeCombo = new ComboBox<>();
        gradeCombo.getItems().addAll("A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "E");
        gradeCombo.setPromptText("Pilih grade");
        gradeCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(gradeLabel, 0, 3);
        formGrid.add(gradeCombo, 1, 3);

        // Auto calculate grade when nilai changes
        nilaiField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.trim().isEmpty()) {
                try {
                    double nilai = Double.parseDouble(newVal);
                    String grade = calculateGrade(nilai);
                    gradeCombo.setValue(grade);
                } catch (NumberFormatException e) {
                    gradeCombo.setValue(null);
                }
            }
        });

        // ✅ INFO BOX WITH SCROLLPANE
        VBox infoBox = new VBox(8);
        infoBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 15; -fx-background-color: white; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label infoLabel = new Label("📋 Panduan Penilaian:");
        infoLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        infoLabel.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        VBox gradeInfoBox = new VBox(3);
        String[] gradeInfo = {
                "A  : 85-100 (Sangat Baik)",
                "A- : 80-84  (Baik Sekali)",
                "B+ : 75-79  (Baik)",
                "B  : 70-74  (Cukup Baik)",
                "B- : 65-69  (Cukup)",
                "C+ : 60-64  (Kurang Baik)",
                "C  : 55-59  (Kurang)",
                "C- : 50-54  (Sangat Kurang)",
                "D+ : 45-49  (Buruk)",
                "D  : 40-44  (Sangat Buruk)",
                "E  : 0-39   (Gagal)"
        };

        for (String info : gradeInfo) {
            Label gradeLabel2 = new Label(info);
            gradeLabel2.setStyle("-fx-font-size: 11px; -fx-text-fill: #555; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
            gradeInfoBox.getChildren().add(gradeLabel2);
        }

        ScrollPane gradeScrollPane = new ScrollPane();
        gradeScrollPane.setContent(gradeInfoBox);
        gradeScrollPane.setFitToWidth(true);
        gradeScrollPane.setPrefHeight(120);
        gradeScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        gradeScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        infoBox.getChildren().addAll(infoLabel, gradeScrollPane);

        formGrid.add(infoBox, 0, 4, 2, 1);

        // Form buttons
        HBox formButtons = new HBox(15);
        formButtons.setAlignment(javafx.geometry.Pos.CENTER);

        Button saveButton = new Button("💾 Simpan Nilai");
        saveButton.setStyle("-fx-background-color: #8B2635; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        saveButton.setOnAction(e -> handleSave());

        Button clearButton = new Button("🗑️ Bersihkan");
        clearButton.setStyle("-fx-background-color: #6C757D; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        clearButton.setOnAction(e -> clearForm());

        formButtons.getChildren().addAll(saveButton, clearButton);

        formContent.getChildren().addAll(formGrid, formButtons);
        formScrollPane.setContent(formContent);

        formSection.getChildren().addAll(formLabel, formScrollPane);

        return formSection;
    }

    // ✅ GETTER METHOD RETURNS SCROLLPANE INSTEAD OF BORDERPANE
    public ScrollPane getContent() {
        return mainScrollPane;
    }

    /**
     * Calculate grade based on nilai
     */
    private String calculateGrade(double nilai) {
        if (nilai >= 85) return "A";
        else if (nilai >= 80) return "A-";
        else if (nilai >= 75) return "B+";
        else if (nilai >= 70) return "B";
        else if (nilai >= 65) return "B-";
        else if (nilai >= 60) return "C+";
        else if (nilai >= 55) return "C";
        else if (nilai >= 50) return "C-";
        else if (nilai >= 45) return "D+";
        else if (nilai >= 40) return "D";
        else return "E";
    }

    /**
     * Load nilai data
     */
    private void loadData() {
        try {
            nilaiList.clear();
            nilaiList.addAll(nilaiController.getAllNilai());
        } catch (Exception e) {
            System.err.println("Error loading nilai data: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data nilai: " + e.getMessage());
        }
    }

    /**
     * Load mahasiswa data
     */
    private void loadMahasiswaData() {
        try {
            mahasiswaList.clear();
            mahasiswaList.addAll(mahasiswaController.getAllMahasiswa());

            mahasiswaCombo.getItems().clear();
            for (Mahasiswa mahasiswa : mahasiswaList) {
                mahasiswaCombo.getItems().add(mahasiswa.getNim() + " - " + mahasiswa.getNama());
            }
        } catch (Exception e) {
            System.err.println("Error loading mahasiswa data: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data mahasiswa: " + e.getMessage());
        }
    }

    /**
     * Load mata kuliah data
     */
    private void loadMatakuliahData() {
        try {
            matakuliahList.clear();
            matakuliahList.addAll(matakuliahController.getAllMataKuliah());

            matakuliahCombo.getItems().clear();
            for (MataKuliah mk : matakuliahList) {
                matakuliahCombo.getItems().add(mk.getKodeMk() + " - " + mk.getNamaMk());
            }
        } catch (Exception e) {
            System.err.println("Error loading mata kuliah data: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data mata kuliah: " + e.getMessage());
        }
    }

    /**
     * Handle search
     */
    private void handleSearch() {
        try {
            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {
                loadData();
            } else {
                nilaiList.clear();
                nilaiList.addAll(nilaiController.searchNilai(keyword));
            }
        } catch (Exception e) {
            System.err.println("Error searching nilai: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal mencari nilai: " + e.getMessage());
        }
    }

    /**
     * Handle filter by grade
     */
    private void handleFilter() {
        String selectedGrade = filterCombo.getValue();
        if ("Semua".equals(selectedGrade)) {
            loadData();
        } else {
            nilaiList.clear();
            nilaiController.getAllNilai().stream()
                    .filter(nilai -> selectedGrade.equals(nilai.getGrade()))
                    .forEach(nilaiList::add);
        }
    }

    /**
     * Handle save (add/update)
     */
    private void handleSave() {
        try {
            if (!validateForm()) {
                return;
            }

            // Extract NIM and Kode MK
            String mahasiswaSelection = mahasiswaCombo.getValue();
            String matakuliahSelection = matakuliahCombo.getValue();

            String nim = mahasiswaSelection.split(" - ")[0];
            String kodeMK = matakuliahSelection.split(" - ")[0];

            Nilai nilai = new Nilai();
            nilai.setNimMahasiswa(nim);
            nilai.setKodeMK(kodeMK);
            nilai.setNilai(Double.parseDouble(nilaiField.getText().trim()));
            nilai.setGrade(gradeCombo.getValue());

            boolean success;
            String message;

            // Check if nilai already exists
            Nilai existing = nilaiController.getNilai(nim, kodeMK);
            if (existing != null) {
                // Update existing nilai
                success = nilaiController.updateNilai(nilai);
                message = success ? "Nilai berhasil diperbarui!" : "Gagal memperbarui nilai!";
            } else {
                // Add new nilai
                success = nilaiController.addNilai(nilai);
                message = success ? "Nilai berhasil ditambahkan!" : "Gagal menambahkan nilai!";
            }

            if (success) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", message);
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", message);
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Nilai harus berupa angka yang valid!");
        } catch (Exception e) {
            System.err.println("Error saving nilai: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Terjadi kesalahan saat menyimpan: " + e.getMessage());
        }
    }

    /**
     * Handle edit
     */
    private void handleEdit() {
        Nilai selectedNilai = table.getSelectionModel().getSelectedItem();
        if (selectedNilai == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih nilai yang akan diedit!");
            return;
        }

        populateForm(selectedNilai);
    }

    /**
     * Handle delete
     */
    private void handleDelete() {
        Nilai selectedNilai = table.getSelectionModel().getSelectedItem();
        if (selectedNilai == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih nilai yang akan dihapus!");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Hapus");
        confirmAlert.setHeaderText("Hapus Nilai");
        confirmAlert.setContentText("Apakah Anda yakin ingin menghapus nilai " + selectedNilai.getNamaMahasiswa() +
                " untuk mata kuliah " + selectedNilai.getNamaMatakuliah() + "?");
        confirmAlert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = nilaiController.deleteNilai(selectedNilai.getNimMahasiswa(), selectedNilai.getKodeMK());

            if (success) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Nilai berhasil dihapus!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus nilai!");
            }
        }
    }

    /**
     * Handle statistik
     */
    private void handleStatistik() {
        try {
            var stats = nilaiController.getStatistikNilai();

            StringBuilder statistik = new StringBuilder();
            statistik.append("📊 STATISTIK NILAI\n\n");
            statistik.append("Total Nilai: ").append(stats.get("total_nilai")).append("\n");
            statistik.append("Nilai Tertinggi: ").append(String.format("%.2f", (Double)stats.get("nilai_tertinggi"))).append("\n");
            statistik.append("Nilai Terendah: ").append(String.format("%.2f", (Double)stats.get("nilai_terendah"))).append("\n");
            statistik.append("Rata-rata: ").append(String.format("%.2f", (Double)stats.get("rata_rata"))).append("\n\n");

            statistik.append("📈 DISTRIBUSI GRADE:\n");
            @SuppressWarnings("unchecked")
            var gradeDistribution = (java.util.Map<String, Integer>) stats.get("grade_distribution");
            for (var entry : gradeDistribution.entrySet()) {
                statistik.append(entry.getKey()).append(": ").append(entry.getValue()).append(" mahasiswa\n");
            }

            showAlert(Alert.AlertType.INFORMATION, "Statistik Nilai", statistik.toString());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal mengambil statistik: " + e.getMessage());
        }
    }

    /**
     * Populate form with nilai data
     */
    private void populateForm(Nilai nilai) {
        // Set mahasiswa combo
        String mahasiswaText = nilai.getNimMahasiswa() + " - " + nilai.getNamaMahasiswa();
        mahasiswaCombo.setValue(mahasiswaText);

        // Set mata kuliah combo
        String mkText = nilai.getKodeMK() + " - " + nilai.getNamaMatakuliah();
        matakuliahCombo.setValue(mkText);

        nilaiField.setText(String.valueOf(nilai.getNilai()));
        gradeCombo.setValue(nilai.getGrade());
    }

    /**
     * Clear form
     */
    private void clearForm() {
        mahasiswaCombo.setValue(null);
        matakuliahCombo.setValue(null);
        nilaiField.clear();
        gradeCombo.setValue(null);
        table.getSelectionModel().clearSelection();
    }

    /**
     * Validate form
     */
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (mahasiswaCombo.getValue() == null) {
            errors.append("- Mahasiswa harus dipilih\n");
        }

        if (matakuliahCombo.getValue() == null) {
            errors.append("- Mata kuliah harus dipilih\n");
        }

        try {
            double nilai = Double.parseDouble(nilaiField.getText().trim());
            if (nilai < 0 || nilai > 100) {
                errors.append("- Nilai harus antara 0-100\n");
            }
        } catch (NumberFormatException e) {
            errors.append("- Nilai harus berupa angka yang valid\n");
        }

        if (gradeCombo.getValue() == null) {
            errors.append("- Grade harus dipilih\n");
        }

        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Validasi Error", "Perbaiki error berikut:\n" + errors.toString());
            return false;
        }

        return true;
    }

    /**
     * Show alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        alert.showAndWait();
    }
}