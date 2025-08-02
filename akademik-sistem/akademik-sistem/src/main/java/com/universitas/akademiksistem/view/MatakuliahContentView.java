package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.controller.MatakuliahController;
import com.universitas.akademiksistem.controller.DosenController;
import com.universitas.akademiksistem.model.MataKuliah;
import com.universitas.akademiksistem.model.Dosen;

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
 * Content View untuk Mata Kuliah - FIXED VERSION WITH SCROLLPANE
 * (tanpa Stage baru)
 */
public class MatakuliahContentView {
    private MatakuliahController matakuliahController;
    private DosenController dosenController;
    private TableView<MataKuliah> table;
    private ObservableList<MataKuliah> matakuliahList;
    private ScrollPane mainScrollPane; // ✅ Main ScrollPane

    // Form components
    private TextField kodeMKField;
    private TextField namaMKField;
    private TextField sksField;
    private ComboBox<Integer> semesterCombo;
    private ComboBox<String> dosenCombo;
    private TextField searchField;

    // Dosen data
    private ObservableList<Dosen> dosenList;

    public MatakuliahContentView() {
        matakuliahController = new MatakuliahController();
        dosenController = new DosenController();
        matakuliahList = FXCollections.observableArrayList();
        dosenList = FXCollections.observableArrayList();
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
        loadDosenData();
    }

    /**
     * Create header section
     */
    private VBox createHeader() {
        VBox header = new VBox(15);
        header.setPadding(new Insets(0, 0, 30, 0));

        // Title
        Label titleLabel = new Label("Manajemen Data Mata Kuliah");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #2E86AB; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Search and filter section
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label searchLabel = new Label("Cari Mata Kuliah:");
        searchLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        searchField = new TextField();
        searchField.setPromptText("Masukkan kode atau nama mata kuliah...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Button searchButton = new Button("Cari");
        searchButton.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        searchButton.setOnAction(e -> handleSearch());

        Button refreshButton = new Button("Refresh");
        refreshButton.setStyle("-fx-background-color: #A23B72; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        refreshButton.setOnAction(e -> loadData());

        // Semester filter
        Label semesterFilterLabel = new Label("Filter Semester:");
        semesterFilterLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        ComboBox<String> semesterFilter = new ComboBox<>();
        semesterFilter.getItems().addAll("Semua", "1", "2", "3", "4", "5", "6", "7", "8");
        semesterFilter.setValue("Semua");
        semesterFilter.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        semesterFilter.setOnAction(e -> handleSemesterFilter(semesterFilter.getValue()));

        searchBox.getChildren().addAll(searchLabel, searchField, searchButton, refreshButton,
                new Separator(), semesterFilterLabel, semesterFilter);

        header.getChildren().addAll(titleLabel, searchBox);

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
        tableSection.setPrefWidth(700);
        tableSection.setMinWidth(600); // ✅ Minimum width for responsiveness

        Label tableLabel = new Label("Daftar Mata Kuliah");
        tableLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        tableLabel.setStyle("-fx-text-fill: #2E86AB; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // ✅ WRAP TABLE IN SCROLLPANE
        ScrollPane tableScrollPane = new ScrollPane();
        tableScrollPane.setFitToWidth(true);
        tableScrollPane.setFitToHeight(true);
        tableScrollPane.setPrefHeight(400);
        tableScrollPane.setMinHeight(300);

        // Create table
        table = new TableView<>();
        table.setItems(matakuliahList);
        table.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // Create columns
        TableColumn<MataKuliah, String> kodeColumn = new TableColumn<>("Kode MK");
        kodeColumn.setCellValueFactory(new PropertyValueFactory<>("kodeMk"));
        kodeColumn.setPrefWidth(100);
        kodeColumn.setMinWidth(80);

        TableColumn<MataKuliah, String> namaColumn = new TableColumn<>("Nama Mata Kuliah");
        namaColumn.setCellValueFactory(new PropertyValueFactory<>("namaMk"));
        namaColumn.setPrefWidth(250);
        namaColumn.setMinWidth(180);

        TableColumn<MataKuliah, Integer> sksColumn = new TableColumn<>("SKS");
        sksColumn.setCellValueFactory(new PropertyValueFactory<>("sks"));
        sksColumn.setPrefWidth(50);
        sksColumn.setMinWidth(40);

        TableColumn<MataKuliah, Integer> semesterColumn = new TableColumn<>("Semester");
        semesterColumn.setCellValueFactory(new PropertyValueFactory<>("semester"));
        semesterColumn.setPrefWidth(80);
        semesterColumn.setMinWidth(70);

        TableColumn<MataKuliah, String> dosenColumn = new TableColumn<>("Dosen");
        dosenColumn.setCellValueFactory(new PropertyValueFactory<>("dosenNama"));
        dosenColumn.setPrefWidth(200);
        dosenColumn.setMinWidth(150);

        table.getColumns().addAll(kodeColumn, namaColumn, sksColumn, semesterColumn, dosenColumn);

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

        Button editButton = new Button("Edit");
        editButton.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        editButton.setOnAction(e -> handleEdit());

        Button deleteButton = new Button("Hapus");
        deleteButton.setStyle("-fx-background-color: #F24236; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        deleteButton.setOnAction(e -> handleDelete());

        Button detailButton = new Button("Detail");
        detailButton.setStyle("-fx-background-color: #F18F01; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        detailButton.setOnAction(e -> handleDetail());

        actionButtons.getChildren().addAll(editButton, deleteButton, detailButton);

        // Status label
        Label statusLabel = new Label("Total: " + matakuliahList.size() + " mata kuliah");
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
                "-fx-border-color: #2E86AB; " +
                        "-fx-border-radius: 10; " +
                        "-fx-padding: 25; " +
                        "-fx-background-color: #f8f9fa; " +
                        "-fx-background-radius: 10; " +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;"
        );

        Label formLabel = new Label("Form Mata Kuliah");
        formLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        formLabel.setStyle("-fx-text-fill: #2E86AB; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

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

        // Kode MK field
        Label kodeLabel = new Label("Kode MK:");
        kodeLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        kodeMKField = new TextField();
        kodeMKField.setPromptText("Contoh: IF101");
        kodeMKField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(kodeLabel, 0, 0);
        formGrid.add(kodeMKField, 1, 0);

        // Nama MK field
        Label namaLabel = new Label("Nama MK:");
        namaLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        namaMKField = new TextField();
        namaMKField.setPromptText("Masukkan nama mata kuliah");
        namaMKField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(namaLabel, 0, 1);
        formGrid.add(namaMKField, 1, 1);

        // SKS field
        Label sksLabel = new Label("SKS:");
        sksLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        sksField = new TextField();
        sksField.setPromptText("1-6");
        sksField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(sksLabel, 0, 2);
        formGrid.add(sksField, 1, 2);

        // Semester field
        Label semesterLabel = new Label("Semester:");
        semesterLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        semesterCombo = new ComboBox<>();
        semesterCombo.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8);
        semesterCombo.setPromptText("Pilih semester");
        semesterCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(semesterLabel, 0, 3);
        formGrid.add(semesterCombo, 1, 3);

        // Dosen field
        Label dosenLabel = new Label("Dosen:");
        dosenLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        dosenCombo = new ComboBox<>();
        dosenCombo.setPromptText("Pilih dosen");
        dosenCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(dosenLabel, 0, 4);
        formGrid.add(dosenCombo, 1, 4);

        // ✅ INFO BOX WITH SCROLLPANE
        VBox infoBox = new VBox(8);
        infoBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 15; -fx-background-color: white; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label infoLabel = new Label("Informasi:");
        infoLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        infoLabel.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label jamLabel = new Label("Jam/Minggu: -");
        jamLabel.setId("jamLabel");
        jamLabel.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label kategoriLabel = new Label("Kategori: -");
        kategoriLabel.setId("kategoriLabel");
        kategoriLabel.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        infoBox.getChildren().addAll(infoLabel, jamLabel, kategoriLabel);

        // Add listeners for dynamic info
        sksField.textProperty().addListener((obs, oldVal, newVal) -> updateInfo());
        kodeMKField.textProperty().addListener((obs, oldVal, newVal) -> updateInfo());

        formGrid.add(infoBox, 0, 5, 2, 1);

        // Form buttons
        HBox formButtons = new HBox(15);
        formButtons.setAlignment(javafx.geometry.Pos.CENTER);

        Button saveButton = new Button("Simpan");
        saveButton.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        saveButton.setOnAction(e -> handleSave());

        Button clearButton = new Button("Bersihkan");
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
     * Update info labels
     */
    private void updateInfo() {
        // Update jam per minggu
        try {
            if (!sksField.getText().trim().isEmpty()) {
                int sks = Integer.parseInt(sksField.getText().trim());
                int jamPerMinggu = sks * 3; // 1 SKS = 3 jam per minggu
                Label jamLabel = (Label) mainScrollPane.lookup("#jamLabel");
                if (jamLabel != null) {
                    jamLabel.setText("Jam/Minggu: " + jamPerMinggu);
                }
            }
        } catch (NumberFormatException e) {
            Label jamLabel = (Label) mainScrollPane.lookup("#jamLabel");
            if (jamLabel != null) {
                jamLabel.setText("Jam/Minggu: -");
            }
        }

        // Update kategori berdasarkan kode MK
        String kode = kodeMKField.getText().trim();
        if (!kode.isEmpty()) {
            String kategori = getKategoriFromKode(kode);
            Label kategoriLabel = (Label) mainScrollPane.lookup("#kategoriLabel");
            if (kategoriLabel != null) {
                kategoriLabel.setText("Kategori: " + kategori);
            }
        } else {
            Label kategoriLabel = (Label) mainScrollPane.lookup("#kategoriLabel");
            if (kategoriLabel != null) {
                kategoriLabel.setText("Kategori: -");
            }
        }
    }

    /**
     * Get kategori from kode MK
     */
    private String getKategoriFromKode(String kode) {
        if (kode.length() >= 2) {
            String prefix = kode.substring(0, 2).toUpperCase();
            switch (prefix) {
                case "IF": return "Informatika";
                case "SI": return "Sistem Informasi";
                case "TI": return "Teknik Informatika";
                case "MT": return "Matematika";
                case "FI": return "Fisika";
                case "BI": return "Biologi";
                case "KI": return "Kimia";
                default: return "Umum";
            }
        }
        return "Umum";
    }

    /**
     * Load mata kuliah data
     */
    private void loadData() {
        try {
            matakuliahList.clear();
            matakuliahList.addAll(matakuliahController.getAllMataKuliah());
        } catch (Exception e) {
            System.err.println("Error loading data: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data mata kuliah: " + e.getMessage());
        }
    }

    /**
     * Load dosen data
     */
    private void loadDosenData() {
        try {
            dosenList.clear();
            dosenList.addAll(dosenController.getAllDosen());

            dosenCombo.getItems().clear();
            dosenCombo.getItems().add("Belum Ditentukan");
            for (Dosen dosen : dosenList) {
                dosenCombo.getItems().add(dosen.getNip() + " - " + dosen.getNama());
            }
        } catch (Exception e) {
            System.err.println("Error loading dosen data: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data dosen: " + e.getMessage());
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
                matakuliahList.clear();
                matakuliahList.addAll(matakuliahController.searchMataKuliah(keyword));
            }
        } catch (Exception e) {
            System.err.println("Error searching: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal mencari mata kuliah: " + e.getMessage());
        }
    }

    /**
     * Handle semester filter
     */
    private void handleSemesterFilter(String semester) {
        try {
            if ("Semua".equals(semester)) {
                loadData();
            } else {
                matakuliahList.clear();
                matakuliahList.addAll(matakuliahController.getMataKuliahBySemester(Integer.parseInt(semester)));
            }
        } catch (Exception e) {
            System.err.println("Error filtering by semester: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memfilter mata kuliah: " + e.getMessage());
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

            MataKuliah mataKuliah = new MataKuliah();
            mataKuliah.setKodeMk(kodeMKField.getText().trim().toUpperCase());
            mataKuliah.setNamaMk(namaMKField.getText().trim());
            mataKuliah.setSks(Integer.parseInt(sksField.getText().trim()));
            mataKuliah.setSemester(semesterCombo.getValue());

            // Set dosen NIP - handle null value properly
            String dosenSelection = dosenCombo.getValue();
            if (dosenSelection != null && !dosenSelection.equals("Belum Ditentukan")) {
                String[] parts = dosenSelection.split(" - ");
                if (parts.length > 0) {
                    mataKuliah.setDosenNip(parts[0].trim());
                }
            } else {
                mataKuliah.setDosenNip(null); // Set null instead of empty string
            }

            boolean success;
            String message;

            // Check if mata kuliah already exists
            MataKuliah existing = matakuliahController.getMataKuliahByKode(mataKuliah.getKodeMk());
            if (existing != null) {
                // Update existing mata kuliah
                success = matakuliahController.updateMataKuliah(mataKuliah);
                message = success ? "Mata kuliah berhasil diperbarui!" : "Gagal memperbarui mata kuliah!";
            } else {
                // Add new mata kuliah
                success = matakuliahController.addMataKuliah(mataKuliah);
                message = success ? "Mata kuliah berhasil ditambahkan!" : "Gagal menambahkan mata kuliah!";
            }

            if (success) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", message);
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", message);
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "SKS harus berupa angka yang valid!");
        } catch (Exception e) {
            System.err.println("Error saving mata kuliah: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Terjadi kesalahan saat menyimpan: " + e.getMessage());
        }
    }

    /**
     * Handle edit
     */
    private void handleEdit() {
        MataKuliah selectedMK = table.getSelectionModel().getSelectedItem();
        if (selectedMK == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih mata kuliah yang akan diedit!");
            return;
        }

        populateForm(selectedMK);
    }

    /**
     * Handle delete
     */
    private void handleDelete() {
        MataKuliah selectedMK = table.getSelectionModel().getSelectedItem();
        if (selectedMK == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih mata kuliah yang akan dihapus!");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Hapus");
        confirmAlert.setHeaderText("Hapus Mata Kuliah");
        confirmAlert.setContentText("Apakah Anda yakin ingin menghapus mata kuliah " + selectedMK.getNamaMk() + "?");
        confirmAlert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = matakuliahController.deleteMataKuliah(selectedMK.getKodeMk());

            if (success) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Mata kuliah berhasil dihapus!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus mata kuliah! Mungkin masih ada nilai yang terkait.");
            }
        }
    }

    /**
     * Handle detail
     */
    private void handleDetail() {
        MataKuliah selectedMK = table.getSelectionModel().getSelectedItem();
        if (selectedMK == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih mata kuliah untuk melihat detail!");
            return;
        }

        StringBuilder detail = new StringBuilder();
        detail.append("Detail Mata Kuliah:\n\n");
        detail.append("Kode MK: ").append(selectedMK.getKodeMk()).append("\n");
        detail.append("Nama MK: ").append(selectedMK.getNamaMk()).append("\n");
        detail.append("SKS: ").append(selectedMK.getSks()).append("\n");
        detail.append("Semester: ").append(selectedMK.getSemester()).append("\n");
        detail.append("Dosen: ").append(selectedMK.getDosenNama() != null ? selectedMK.getDosenNama() : "Belum Ditentukan").append("\n");
        detail.append("Kategori: ").append(getKategoriFromKode(selectedMK.getKodeMk())).append("\n");
        detail.append("Jam/Minggu: ").append(selectedMK.getSks() * 3).append("\n");

        showAlert(Alert.AlertType.INFORMATION, "Detail Mata Kuliah", detail.toString());
    }

    /**
     * Populate form with mata kuliah data
     */
    private void populateForm(MataKuliah mataKuliah) {
        kodeMKField.setText(mataKuliah.getKodeMk());
        namaMKField.setText(mataKuliah.getNamaMk());
        sksField.setText(String.valueOf(mataKuliah.getSks()));
        semesterCombo.setValue(mataKuliah.getSemester());

        // Set dosen combo
        if (mataKuliah.getDosenNip() != null && !mataKuliah.getDosenNip().trim().isEmpty()) {
            for (String item : dosenCombo.getItems()) {
                if (item.startsWith(mataKuliah.getDosenNip())) {
                    dosenCombo.setValue(item);
                    break;
                }
            }
        } else {
            dosenCombo.setValue("Belum Ditentukan");
        }

        updateInfo();
    }

    /**
     * Clear form
     */
    private void clearForm() {
        kodeMKField.clear();
        namaMKField.clear();
        sksField.clear();
        semesterCombo.setValue(null);
        dosenCombo.setValue("Belum Ditentukan");
        table.getSelectionModel().clearSelection();
        updateInfo();
    }

    /**
     * Validate form
     */
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        // Validasi Kode MK
        String kodeMK = kodeMKField.getText().trim();
        if (kodeMK.isEmpty()) {
            errors.append("- Kode MK harus diisi\n");
        } else if (kodeMK.length() < 3) {
            errors.append("- Kode MK minimal 3 karakter\n");
        }

        // Validasi Nama MK
        if (namaMKField.getText().trim().isEmpty()) {
            errors.append("- Nama MK harus diisi\n");
        }

        // Validasi SKS
        try {
            int sks = Integer.parseInt(sksField.getText().trim());
            if (sks < 1 || sks > 6) {
                errors.append("- SKS harus antara 1-6\n");
            }
        } catch (NumberFormatException e) {
            errors.append("- SKS harus berupa angka\n");
        }

        // Validasi Semester
        if (semesterCombo.getValue() == null) {
            errors.append("- Semester harus dipilih\n");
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