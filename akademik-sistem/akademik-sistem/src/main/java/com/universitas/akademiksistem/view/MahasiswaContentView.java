package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.controller.MahasiswaController;
import com.universitas.akademiksistem.controller.MatakuliahController;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Admin Dashboard - Kelola Data Mahasiswa - FIXED VERSION WITH SCROLLPANE
 * Admin menentukan: password, program studi, mata kuliah yang diambil
 */
public class MahasiswaContentView {
    private MahasiswaController mahasiswaController;
    private MatakuliahController matakuliahController;
    private TableView<Mahasiswa> table;
    private ObservableList<Mahasiswa> mahasiswaList;
    private ScrollPane mainScrollPane; // ✅ Main ScrollPane

    // Form fields
    private TextField nimField, namaField, emailField, searchField, passwordField;
    private TextArea alamatField;
    private ComboBox<String> prodiCombo, statusCombo;
    private Spinner<Integer> semesterSpinner;
    private ListView<MataKuliah> availableMKList, selectedMKList;
    private Button addMKButton, removeMKButton;

    // Data lists
    private ObservableList<MataKuliah> availableMataKuliah;
    private ObservableList<MataKuliah> selectedMataKuliah;

    public MahasiswaContentView() {
        mahasiswaController = new MahasiswaController();
        matakuliahController = new MatakuliahController();
        mahasiswaList = FXCollections.observableArrayList();
        availableMataKuliah = FXCollections.observableArrayList();
        selectedMataKuliah = FXCollections.observableArrayList();
        initializeContent();
    }

    private void initializeContent() {
        // ✅ CREATE MAIN SCROLLPANE
        mainScrollPane = new ScrollPane();
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setFitToHeight(true);
        mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Create main content container
        BorderPane content = new BorderPane();
        content.setPadding(new Insets(20));
        content.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        VBox header = createHeader();
        content.setTop(header);

        // ✅ WRAP MAIN CONTENT IN SCROLLABLE CONTAINER
        VBox mainContentContainer = new VBox(20);
        HBox mainContent = createMainContent();
        mainContentContainer.getChildren().add(mainContent);

        content.setCenter(mainContentContainer);

        // ✅ SET CONTENT TO SCROLLPANE
        mainScrollPane.setContent(content);

        loadData();
        loadMataKuliah();
    }

    private VBox createHeader() {
        VBox header = new VBox(15);
        header.setPadding(new Insets(0, 0, 30, 0));

        Label titleLabel = new Label("🎓 Admin Dashboard - Kelola Data Mahasiswa");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #A23B72; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label subtitleLabel = new Label("Admin mengelola: Data mahasiswa, password login, program studi, dan mata kuliah yang diambil");
        subtitleLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        subtitleLabel.setStyle("-fx-text-fill: #666666; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        HBox searchBox = new HBox(15);
        searchBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label searchLabel = new Label("Cari Mahasiswa:");
        searchLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        searchField = new TextField();
        searchField.setPromptText("Masukkan NIM atau nama mahasiswa...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Button searchButton = new Button("🔍 Cari");
        searchButton.setStyle("-fx-background-color: #A23B72; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        searchButton.setOnAction(e -> handleSearch());

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        refreshButton.setOnAction(e -> loadData());

        searchBox.getChildren().addAll(searchLabel, searchField, searchButton, refreshButton);
        header.getChildren().addAll(titleLabel, subtitleLabel, searchBox);

        return header;
    }

    private HBox createMainContent() {
        HBox mainContent = new HBox(30);

        VBox tableSection = createTableSection();
        VBox formSection = createFormSection();

        mainContent.getChildren().addAll(tableSection, formSection);
        return mainContent;
    }

    private VBox createTableSection() {
        VBox tableSection = new VBox(15);
        tableSection.setPrefWidth(800);
        tableSection.setMinWidth(600); // ✅ Minimum width for responsiveness

        Label tableLabel = new Label("📋 Daftar Mahasiswa");
        tableLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        tableLabel.setStyle("-fx-text-fill: #A23B72; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // ✅ WRAP TABLE IN SCROLLPANE
        ScrollPane tableScrollPane = new ScrollPane();
        tableScrollPane.setFitToWidth(true);
        tableScrollPane.setFitToHeight(true);
        tableScrollPane.setPrefHeight(400);
        tableScrollPane.setMinHeight(300);

        table = new TableView<>();
        table.setItems(mahasiswaList);
        table.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        TableColumn<Mahasiswa, String> nimColumn = new TableColumn<>("NIM");
        nimColumn.setCellValueFactory(new PropertyValueFactory<>("nim"));
        nimColumn.setPrefWidth(120);
        nimColumn.setMinWidth(100);

        TableColumn<Mahasiswa, String> namaColumn = new TableColumn<>("Nama Lengkap");
        namaColumn.setCellValueFactory(new PropertyValueFactory<>("nama"));
        namaColumn.setPrefWidth(200);
        namaColumn.setMinWidth(150);

        TableColumn<Mahasiswa, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailColumn.setPrefWidth(180);
        emailColumn.setMinWidth(120);

        TableColumn<Mahasiswa, String> prodiColumn = new TableColumn<>("Program Studi");
        prodiColumn.setCellValueFactory(new PropertyValueFactory<>("prodi"));
        prodiColumn.setPrefWidth(120);
        prodiColumn.setMinWidth(100);

        TableColumn<Mahasiswa, Integer> semesterColumn = new TableColumn<>("Semester");
        semesterColumn.setCellValueFactory(new PropertyValueFactory<>("semester"));
        semesterColumn.setPrefWidth(80);
        semesterColumn.setMinWidth(70);

        TableColumn<Mahasiswa, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setPrefWidth(80);
        statusColumn.setMinWidth(70);

        table.getColumns().addAll(nimColumn, namaColumn, emailColumn, prodiColumn, semesterColumn, statusColumn);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
                loadSelectedMataKuliah(newSelection.getNim());
            }
        });

        // ✅ Set table to scrollpane
        tableScrollPane.setContent(table);

        HBox actionButtons = new HBox(10);
        Button editButton = new Button("✏️ Edit");
        editButton.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        editButton.setOnAction(e -> handleEdit());

        Button deleteButton = new Button("🗑️ Hapus");
        deleteButton.setStyle("-fx-background-color: #F24236; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        deleteButton.setOnAction(e -> handleDelete());

        Button resetPasswordButton = new Button("🔑 Reset Password");
        resetPasswordButton.setStyle("-fx-background-color: #FF8C00; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        resetPasswordButton.setOnAction(e -> handleResetPassword());

        actionButtons.getChildren().addAll(editButton, deleteButton, resetPasswordButton);

        tableSection.getChildren().addAll(tableLabel, tableScrollPane, actionButtons);
        return tableSection;
    }

    private VBox createFormSection() {
        VBox formSection = new VBox(20);
        formSection.setPrefWidth(500);
        formSection.setMinWidth(400); // ✅ Minimum width for responsiveness
        formSection.setStyle(
                "-fx-border-color: #A23B72; " +
                        "-fx-border-radius: 10; " +
                        "-fx-padding: 25; " +
                        "-fx-background-color: #f8f9fa; " +
                        "-fx-background-radius: 10; " +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;"
        );

        Label formLabel = new Label("📝 Form Mahasiswa (Admin)");
        formLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        formLabel.setStyle("-fx-text-fill: #A23B72; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // ✅ WRAP FORM CONTENT IN SCROLLPANE
        ScrollPane formScrollPane = new ScrollPane();
        formScrollPane.setFitToWidth(true);
        formScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        formScrollPane.setPrefHeight(600);
        formScrollPane.setMinHeight(400);

        VBox formContent = new VBox(20);

        // Basic Info Section
        VBox basicInfoSection = createBasicInfoSection();

        // Mata Kuliah Selection Section
        VBox matakuliahSection = createMataKuliahSection();

        HBox formButtons = createFormButtons();

        formContent.getChildren().addAll(basicInfoSection, matakuliahSection, formButtons);
        formScrollPane.setContent(formContent);

        formSection.getChildren().addAll(formLabel, formScrollPane);
        return formSection;
    }

    private VBox createBasicInfoSection() {
        VBox section = new VBox(15);

        Label sectionLabel = new Label("🔸 Data Pribadi & Login");
        sectionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        sectionLabel.setStyle("-fx-text-fill: #2E86AB;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);

        // NIM
        Label nimLabel = new Label("NIM:");
        nimLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        nimField = new TextField();
        nimField.setPromptText("Masukkan NIM");
        nimField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(nimLabel, 0, 0);
        formGrid.add(nimField, 1, 0);

        // Password (Admin sets this)
        Label passwordLabel = new Label("Password Login:");
        passwordLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        passwordField = new TextField();
        passwordField.setPromptText("Password untuk login mahasiswa");
        passwordField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(passwordLabel, 0, 1);
        formGrid.add(passwordField, 1, 1);

        // Nama
        Label namaLabel = new Label("Nama Lengkap:");
        namaLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        namaField = new TextField();
        namaField.setPromptText("Masukkan nama lengkap");
        namaField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(namaLabel, 0, 2);
        formGrid.add(namaField, 1, 2);

        // Email
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        emailField = new TextField();
        emailField.setPromptText("Masukkan email");
        emailField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(emailLabel, 0, 3);
        formGrid.add(emailField, 1, 3);

        // Alamat
        Label alamatLabel = new Label("Alamat:");
        alamatLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        alamatField = new TextArea();
        alamatField.setPromptText("Masukkan alamat lengkap");
        alamatField.setPrefRowCount(2);
        alamatField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(alamatLabel, 0, 4);
        formGrid.add(alamatField, 1, 4);

        // Program Studi (Dropdown)
        Label prodiLabel = new Label("Program Studi:");
        prodiLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        prodiCombo = new ComboBox<>();
        prodiCombo.getItems().addAll(
                "IF - Teknik Informatika",
                "SI - Sistem Informasi",
                "TI - Teknologi Informasi",
                "MI - Manajemen Informatika",
                "RPL - Rekayasa Perangkat Lunak",
                "DKV - Desain Komunikasi Visual"
        );
        prodiCombo.setPromptText("Pilih program studi");
        prodiCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(prodiLabel, 0, 5);
        formGrid.add(prodiCombo, 1, 5);

        // Semester
        Label semesterLabel = new Label("Semester:");
        semesterLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        semesterSpinner = new Spinner<>(1, 14, 1);
        semesterSpinner.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(semesterLabel, 0, 6);
        formGrid.add(semesterSpinner, 1, 6);

        // Status
        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("aktif", "cuti", "lulus", "drop_out", "non_aktif");
        statusCombo.setValue("aktif");
        statusCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(statusLabel, 0, 7);
        formGrid.add(statusCombo, 1, 7);

        section.getChildren().addAll(sectionLabel, formGrid);
        return section;
    }

    private VBox createMataKuliahSection() {
        VBox section = new VBox(15);

        Label sectionLabel = new Label("🔸 Mata Kuliah yang Diambil (Admin menentukan)");
        sectionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        sectionLabel.setStyle("-fx-text-fill: #2E86AB;");

        HBox matakuliahBox = new HBox(15);

        // Available Mata Kuliah - ✅ WITH SCROLLPANE
        VBox availableBox = new VBox(10);
        Label availableLabel = new Label("Mata Kuliah Tersedia:");
        availableLabel.setStyle("-fx-font-weight: bold;");

        ScrollPane availableScrollPane = new ScrollPane();
        availableScrollPane.setFitToWidth(true);
        availableScrollPane.setPrefHeight(200);
        availableScrollPane.setMinHeight(150);

        availableMKList = new ListView<>();
        availableMKList.setItems(availableMataKuliah);
        availableMKList.setPrefWidth(200);
        availableMKList.setCellFactory(listView -> new ListCell<MataKuliah>() {
            @Override
            protected void updateItem(MataKuliah item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getKodeMK() + " - " + item.getNamaMK() + " (" + item.getSks() + " SKS)");
                }
            }
        });

        availableScrollPane.setContent(availableMKList);
        availableBox.getChildren().addAll(availableLabel, availableScrollPane);

        // Buttons
        VBox buttonBox = new VBox(20);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);
        addMKButton = new Button("➡️ Tambah");
        addMKButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        addMKButton.setOnAction(e -> handleAddMataKuliah());

        removeMKButton = new Button("⬅️ Hapus");
        removeMKButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
        removeMKButton.setOnAction(e -> handleRemoveMataKuliah());

        buttonBox.getChildren().addAll(addMKButton, removeMKButton);

        // Selected Mata Kuliah - ✅ WITH SCROLLPANE
        VBox selectedBox = new VBox(10);
        Label selectedLabel = new Label("Mata Kuliah Diambil:");
        selectedLabel.setStyle("-fx-font-weight: bold;");

        ScrollPane selectedScrollPane = new ScrollPane();
        selectedScrollPane.setFitToWidth(true);
        selectedScrollPane.setPrefHeight(200);
        selectedScrollPane.setMinHeight(150);

        selectedMKList = new ListView<>();
        selectedMKList.setItems(selectedMataKuliah);
        selectedMKList.setPrefWidth(200);
        selectedMKList.setCellFactory(listView -> new ListCell<MataKuliah>() {
            @Override
            protected void updateItem(MataKuliah item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getKodeMK() + " - " + item.getNamaMK() + " (" + item.getSks() + " SKS)");
                }
            }
        });

        selectedScrollPane.setContent(selectedMKList);
        selectedBox.getChildren().addAll(selectedLabel, selectedScrollPane);

        matakuliahBox.getChildren().addAll(availableBox, buttonBox, selectedBox);
        section.getChildren().addAll(sectionLabel, matakuliahBox);
        return section;
    }

    private HBox createFormButtons() {
        HBox formButtons = new HBox(15);
        formButtons.setAlignment(javafx.geometry.Pos.CENTER);

        Button saveButton = new Button("💾 Simpan");
        saveButton.setStyle("-fx-background-color: #A23B72; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        saveButton.setOnAction(e -> handleSave());

        Button clearButton = new Button("🗑️ Bersihkan");
        clearButton.setStyle("-fx-background-color: #6C757D; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        clearButton.setOnAction(e -> clearForm());

        formButtons.getChildren().addAll(saveButton, clearButton);
        return formButtons;
    }

    // ✅ GETTER METHOD RETURNS SCROLLPANE INSTEAD OF BORDERPANE
    public ScrollPane getContent() {
        return mainScrollPane;
    }

    // Handler methods - keeping original implementation
    private void loadData() {
        mahasiswaList.clear();
        mahasiswaList.addAll(mahasiswaController.getAllMahasiswa());
    }

    private void loadMataKuliah() {
        availableMataKuliah.clear();
        availableMataKuliah.addAll(matakuliahController.getAllMataKuliah());
    }

    private void loadSelectedMataKuliah(String nim) {
        selectedMataKuliah.clear();
        // Load enrolled mata kuliah for selected mahasiswa
        // This would require a new method in controller to get enrollment
        // selectedMataKuliah.addAll(mahasiswaController.getEnrolledMataKuliah(nim));
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
        } else {
            mahasiswaList.clear();
            mahasiswaList.addAll(mahasiswaController.searchMahasiswa(keyword));
        }
    }

    private void handleAddMataKuliah() {
        MataKuliah selected = availableMKList.getSelectionModel().getSelectedItem();
        if (selected != null && !selectedMataKuliah.contains(selected)) {
            selectedMataKuliah.add(selected);
        }
    }

    private void handleRemoveMataKuliah() {
        MataKuliah selected = selectedMKList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selectedMataKuliah.remove(selected);
        }
    }

    private void handleSave() {
        if (!validateForm()) return;

        Mahasiswa mahasiswa = new Mahasiswa();
        mahasiswa.setNim(nimField.getText().trim());
        mahasiswa.setNama(namaField.getText().trim());
        mahasiswa.setEmail(emailField.getText().trim());
        mahasiswa.setAlamat(alamatField.getText().trim());

        // Extract prodi code from combo selection
        String prodiSelection = prodiCombo.getValue();
        if (prodiSelection != null) {
            mahasiswa.setProdi(prodiSelection.split(" - ")[0]); // Extract code before " - "
        }

        mahasiswa.setSemester(semesterSpinner.getValue());
        mahasiswa.setStatus(statusCombo.getValue());
        mahasiswa.setPassword(passwordField.getText().trim());

        boolean success;
        String message;

        if (mahasiswaController.getMahasiswaByNim(mahasiswa.getNim()) != null) {
            success = mahasiswaController.updateMahasiswa(mahasiswa);
            message = success ? "Mahasiswa berhasil diperbarui!" : "Gagal memperbarui mahasiswa!";
        } else {
            success = mahasiswaController.addMahasiswa(mahasiswa);
            message = success ? "Mahasiswa berhasil ditambahkan!" : "Gagal menambahkan mahasiswa!";
        }

        if (success) {
            // Save enrolled mata kuliah
            saveMataKuliahEnrollment(mahasiswa.getNim());
            loadData();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Sukses", message);
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", message);
        }
    }

    private void saveMataKuliahEnrollment(String nim) {
        // This would require implementation in controller
        // mahasiswaController.updateEnrollment(nim, selectedMataKuliah);
    }

    private void handleEdit() {
        Mahasiswa selectedMahasiswa = table.getSelectionModel().getSelectedItem();
        if (selectedMahasiswa == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih mahasiswa yang akan diedit!");
            return;
        }
        populateForm(selectedMahasiswa);
    }

    private void handleDelete() {
        Mahasiswa selectedMahasiswa = table.getSelectionModel().getSelectedItem();
        if (selectedMahasiswa == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih mahasiswa yang akan dihapus!");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Hapus");
        confirmAlert.setHeaderText("Hapus Mahasiswa");
        confirmAlert.setContentText("Apakah Anda yakin ingin menghapus mahasiswa " + selectedMahasiswa.getNama() + "?\n" +
                "Data nilai dan enrollment juga akan terhapus!");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = mahasiswaController.deleteMahasiswa(selectedMahasiswa.getNim());
            if (success) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Mahasiswa berhasil dihapus!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus mahasiswa!");
            }
        }
    }

    private void handleResetPassword() {
        Mahasiswa selectedMahasiswa = table.getSelectionModel().getSelectedItem();
        if (selectedMahasiswa == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih mahasiswa untuk reset password!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("password123");
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset Password untuk " + selectedMahasiswa.getNama());
        dialog.setContentText("Password baru:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String newPassword = result.get();
            if (mahasiswaController.resetPassword(selectedMahasiswa.getNim(), newPassword)) {
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Password berhasil direset!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal reset password!");
            }
        }
    }

    private void populateForm(Mahasiswa mahasiswa) {
        nimField.setText(mahasiswa.getNim());
        namaField.setText(mahasiswa.getNama());
        emailField.setText(mahasiswa.getEmail());
        alamatField.setText(mahasiswa.getAlamat());

        // Set program studi in combo
        String prodiCode = mahasiswa.getProdi();
        for (String item : prodiCombo.getItems()) {
            if (item.startsWith(prodiCode + " - ")) {
                prodiCombo.setValue(item);
                break;
            }
        }

        semesterSpinner.getValueFactory().setValue(mahasiswa.getSemester());
        statusCombo.setValue(mahasiswa.getStatus());
        passwordField.setText(mahasiswa.getPassword());
    }

    private void clearForm() {
        nimField.clear();
        namaField.clear();
        emailField.clear();
        alamatField.clear();
        prodiCombo.setValue(null);
        semesterSpinner.getValueFactory().setValue(1);
        statusCombo.setValue("aktif");
        passwordField.clear();
        selectedMataKuliah.clear();
        table.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (nimField.getText().trim().isEmpty()) {
            errors.append("- NIM harus diisi\n");
        }
        if (namaField.getText().trim().isEmpty()) {
            errors.append("- Nama harus diisi\n");
        }
        if (emailField.getText().trim().isEmpty()) {
            errors.append("- Email harus diisi\n");
        } else if (!emailField.getText().contains("@")) {
            errors.append("- Format email tidak valid\n");
        }
        if (alamatField.getText().trim().isEmpty()) {
            errors.append("- Alamat harus diisi\n");
        }
        if (prodiCombo.getValue() == null) {
            errors.append("- Program studi harus dipilih\n");
        }
        if (passwordField.getText().trim().isEmpty()) {
            errors.append("- Password harus diisi\n");
        }

        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Validasi Error", "Perbaiki error berikut:\n" + errors.toString());
            return false;
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        alert.showAndWait();
    }
}