package com.universitas.akademiksistem.view;

import com.universitas.akademiksistem.controller.DosenController;
import com.universitas.akademiksistem.controller.MatakuliahController;
import com.universitas.akademiksistem.model.Dosen;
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
 * Admin Dashboard - Kelola Data Dosen - FIXED VERSION WITH SCROLLPANE
 * Admin menentukan: password, jabatan, mata kuliah yang diampu
 */
public class DosenContentView {
    private DosenController dosenController;
    private MatakuliahController matakuliahController;
    private TableView<Dosen> table;
    private ObservableList<Dosen> dosenList;
    private ScrollPane mainScrollPane; // ✅ Main ScrollPane

    // Form fields
    private TextField nipField, namaField, emailField, searchField, passwordField;
    private TextArea alamatField;
    private ComboBox<String> jabatanCombo, statusCombo;
    private ListView<MataKuliah> availableMKList, assignedMKList;
    private Button assignMKButton, unassignMKButton;

    // Data lists
    private ObservableList<MataKuliah> availableMataKuliah;
    private ObservableList<MataKuliah> assignedMataKuliah;

    public DosenContentView() {
        dosenController = new DosenController();
        matakuliahController = new MatakuliahController();
        dosenList = FXCollections.observableArrayList();
        availableMataKuliah = FXCollections.observableArrayList();
        assignedMataKuliah = FXCollections.observableArrayList();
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

        Label titleLabel = new Label("👨‍🏫 Admin Dashboard - Kelola Data Dosen");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #1B4332; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Label subtitleLabel = new Label("Admin mengelola: Data dosen, password login, jabatan, dan mata kuliah yang diampu");
        subtitleLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        subtitleLabel.setStyle("-fx-text-fill: #666666; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        HBox searchBox = new HBox(15);
        searchBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label searchLabel = new Label("Cari Dosen:");
        searchLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        searchField = new TextField();
        searchField.setPromptText("Masukkan NIP atau nama dosen...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        Button searchButton = new Button("🔍 Cari");
        searchButton.setStyle("-fx-background-color: #2D6A4F; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        searchButton.setOnAction(e -> handleSearch());

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setStyle("-fx-background-color: #40916C; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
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

        Label tableLabel = new Label("📋 Daftar Dosen");
        tableLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        tableLabel.setStyle("-fx-text-fill: #1B4332; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        // ✅ WRAP TABLE IN SCROLLPANE
        ScrollPane tableScrollPane = new ScrollPane();
        tableScrollPane.setFitToWidth(true);
        tableScrollPane.setFitToHeight(true);
        tableScrollPane.setPrefHeight(400);
        tableScrollPane.setMinHeight(300);

        table = new TableView<>();
        table.setItems(dosenList);
        table.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

        TableColumn<Dosen, String> nipColumn = new TableColumn<>("NIP");
        nipColumn.setCellValueFactory(new PropertyValueFactory<>("nip"));
        nipColumn.setPrefWidth(120);
        nipColumn.setMinWidth(100);

        TableColumn<Dosen, String> namaColumn = new TableColumn<>("Nama Lengkap");
        namaColumn.setCellValueFactory(new PropertyValueFactory<>("nama"));
        namaColumn.setPrefWidth(200);
        namaColumn.setMinWidth(150);

        TableColumn<Dosen, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailColumn.setPrefWidth(180);
        emailColumn.setMinWidth(120);

        TableColumn<Dosen, String> jabatanColumn = new TableColumn<>("Jabatan");
        jabatanColumn.setCellValueFactory(new PropertyValueFactory<>("jabatan"));
        jabatanColumn.setPrefWidth(150);
        jabatanColumn.setMinWidth(100);

        TableColumn<Dosen, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setPrefWidth(80);
        statusColumn.setMinWidth(70);

        TableColumn<Dosen, Integer> mkCountColumn = new TableColumn<>("Jumlah MK");
        mkCountColumn.setCellValueFactory(data -> {
            int count = assignedMataKuliah.size(); // This should come from data
            return new javafx.beans.property.SimpleObjectProperty<>(count);
        });
        mkCountColumn.setPrefWidth(80);
        mkCountColumn.setMinWidth(70);

        table.getColumns().addAll(nipColumn, namaColumn, emailColumn, jabatanColumn, statusColumn, mkCountColumn);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
                loadAssignedMataKuliah(newSelection.getNip());
            }
        });

        // ✅ Set table to scrollpane
        tableScrollPane.setContent(table);

        HBox actionButtons = new HBox(10);
        Button editButton = new Button("✏️ Edit");
        editButton.setStyle("-fx-background-color: #40916C; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        editButton.setOnAction(e -> handleEdit());

        Button deleteButton = new Button("🗑️ Hapus");
        deleteButton.setStyle("-fx-background-color: #D00000; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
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
                "-fx-border-color: #1B4332; " +
                        "-fx-border-radius: 10; " +
                        "-fx-padding: 25; " +
                        "-fx-background-color: #f8f9fa; " +
                        "-fx-background-radius: 10; " +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;"
        );

        Label formLabel = new Label("📝 Form Dosen (Admin)");
        formLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        formLabel.setStyle("-fx-text-fill: #1B4332; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");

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

        // Mata Kuliah Assignment Section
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
        sectionLabel.setStyle("-fx-text-fill: #2D6A4F;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);

        // NIP
        Label nipLabel = new Label("NIP:");
        nipLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        nipField = new TextField();
        nipField.setPromptText("Masukkan NIP");
        nipField.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(nipLabel, 0, 0);
        formGrid.add(nipField, 1, 0);

        // Password (Admin sets this)
        Label passwordLabel = new Label("Password Login:");
        passwordLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        passwordField = new TextField();
        passwordField.setPromptText("Password untuk login dosen");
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

        // Jabatan (Dropdown)
        Label jabatanLabel = new Label("Jabatan:");
        jabatanLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        jabatanCombo = new ComboBox<>();
        jabatanCombo.getItems().addAll(
                "Dosen Kontrak",
                "Dosen Tetap",
                "Asisten Ahli",
                "Lektor",
                "Lektor Kepala",
                "Magister",
                "Doktor",
                "Profesor"
        );
        jabatanCombo.setPromptText("Pilih jabatan");
        jabatanCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(jabatanLabel, 0, 5);
        formGrid.add(jabatanCombo, 1, 5);

        // Status
        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("aktif", "cuti", "pensiun", "non_aktif");
        statusCombo.setValue("aktif");
        statusCombo.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
        formGrid.add(statusLabel, 0, 6);
        formGrid.add(statusCombo, 1, 6);

        section.getChildren().addAll(sectionLabel, formGrid);
        return section;
    }

    private VBox createMataKuliahSection() {
        VBox section = new VBox(15);

        Label sectionLabel = new Label("🔸 Mata Kuliah yang Diampu (Admin menentukan)");
        sectionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        sectionLabel.setStyle("-fx-text-fill: #2D6A4F;");

        HBox matakuliahBox = new HBox(15);

        // Available Mata Kuliah (without dosen or can be reassigned) - ✅ WITH SCROLLPANE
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
        assignMKButton = new Button("➡️ Assign");
        assignMKButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        assignMKButton.setOnAction(e -> handleAssignMataKuliah());

        unassignMKButton = new Button("⬅️ Unassign");
        unassignMKButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
        unassignMKButton.setOnAction(e -> handleUnassignMataKuliah());

        buttonBox.getChildren().addAll(assignMKButton, unassignMKButton);

        // Assigned Mata Kuliah - ✅ WITH SCROLLPANE
        VBox assignedBox = new VBox(10);
        Label assignedLabel = new Label("Mata Kuliah Diampu:");
        assignedLabel.setStyle("-fx-font-weight: bold;");

        ScrollPane assignedScrollPane = new ScrollPane();
        assignedScrollPane.setFitToWidth(true);
        assignedScrollPane.setPrefHeight(200);
        assignedScrollPane.setMinHeight(150);

        assignedMKList = new ListView<>();
        assignedMKList.setItems(assignedMataKuliah);
        assignedMKList.setPrefWidth(200);
        assignedMKList.setCellFactory(listView -> new ListCell<MataKuliah>() {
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

        assignedScrollPane.setContent(assignedMKList);
        assignedBox.getChildren().addAll(assignedLabel, assignedScrollPane);

        matakuliahBox.getChildren().addAll(availableBox, buttonBox, assignedBox);
        section.getChildren().addAll(sectionLabel, matakuliahBox);
        return section;
    }

    private HBox createFormButtons() {
        HBox formButtons = new HBox(15);
        formButtons.setAlignment(javafx.geometry.Pos.CENTER);

        Button saveButton = new Button("💾 Simpan");
        saveButton.setStyle("-fx-background-color: #2D6A4F; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-family: 'Segoe UI', 'Arial', sans-serif;");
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
        dosenList.clear();
        dosenList.addAll(dosenController.getAllDosen());
    }

    private void loadMataKuliah() {
        availableMataKuliah.clear();
        // Load mata kuliah that are not assigned or can be reassigned
        availableMataKuliah.addAll(matakuliahController.getAllMataKuliah());
    }

    private void loadAssignedMataKuliah(String nip) {
        assignedMataKuliah.clear();
        // Load mata kuliah assigned to selected dosen
        assignedMataKuliah.addAll(matakuliahController.getMataKuliahByDosen(nip));

        // Update available list to exclude assigned ones
        updateAvailableMataKuliah();
    }

    private void updateAvailableMataKuliah() {
        // Remove assigned mata kuliah from available list
        availableMataKuliah.removeAll(assignedMataKuliah);
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
        } else {
            dosenList.clear();
            dosenList.addAll(dosenController.searchDosen(keyword));
        }
    }

    private void handleAssignMataKuliah() {
        MataKuliah selected = availableMKList.getSelectionModel().getSelectedItem();
        if (selected != null && !assignedMataKuliah.contains(selected)) {
            assignedMataKuliah.add(selected);
            availableMataKuliah.remove(selected);
        }
    }

    private void handleUnassignMataKuliah() {
        MataKuliah selected = assignedMKList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            assignedMataKuliah.remove(selected);
            if (!availableMataKuliah.contains(selected)) {
                availableMataKuliah.add(selected);
            }
        }
    }

    private void handleSave() {
        if (!validateForm()) return;

        Dosen dosen = new Dosen();
        dosen.setNip(nipField.getText().trim());
        dosen.setNama(namaField.getText().trim());
        dosen.setEmail(emailField.getText().trim());
        dosen.setAlamat(alamatField.getText().trim());
        dosen.setJabatan(jabatanCombo.getValue());
        dosen.setStatus(statusCombo.getValue());
        dosen.setPassword(passwordField.getText().trim());

        boolean success;
        String message;

        if (dosenController.getDosenByNip(dosen.getNip()) != null) {
            success = dosenController.updateDosen(dosen);
            message = success ? "Dosen berhasil diperbarui!" : "Gagal memperbarui dosen!";
        } else {
            success = dosenController.addDosen(dosen);
            message = success ? "Dosen berhasil ditambahkan!" : "Gagal menambahkan dosen!";
        }

        if (success) {
            // Save assigned mata kuliah
            saveMataKuliahAssignment(dosen.getNip());
            loadData();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Sukses", message);
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", message);
        }
    }

    private void saveMataKuliahAssignment(String nip) {
        // Update mata kuliah assignments
        for (MataKuliah mk : assignedMataKuliah) {
            mk.setDosenNip(nip);
            matakuliahController.updateMataKuliah(mk);
        }

        // Remove assignments for mata kuliah no longer assigned
        // This would require additional logic to track previous assignments
    }

    private void handleEdit() {
        Dosen selectedDosen = table.getSelectionModel().getSelectedItem();
        if (selectedDosen == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih dosen yang akan diedit!");
            return;
        }
        populateForm(selectedDosen);
    }

    private void handleDelete() {
        Dosen selectedDosen = table.getSelectionModel().getSelectedItem();
        if (selectedDosen == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih dosen yang akan dihapus!");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Hapus");
        confirmAlert.setHeaderText("Hapus Dosen");
        confirmAlert.setContentText("Apakah Anda yakin ingin menghapus dosen " + selectedDosen.getNama() + "?\n" +
                "Mata kuliah yang diampu akan dilepas dari dosen ini!");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = dosenController.deleteDosen(selectedDosen.getNip());
            if (success) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Dosen berhasil dihapus!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus dosen! Mungkin dosen masih mengajar mata kuliah.");
            }
        }
    }

    private void handleResetPassword() {
        Dosen selectedDosen = table.getSelectionModel().getSelectedItem();
        if (selectedDosen == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih dosen untuk reset password!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("password123");
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset Password untuk " + selectedDosen.getNama());
        dialog.setContentText("Password baru:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String newPassword = result.get();
            if (dosenController.resetPassword(selectedDosen.getNip(), newPassword)) {
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Password berhasil direset!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal reset password!");
            }
        }
    }

    private void populateForm(Dosen dosen) {
        nipField.setText(dosen.getNip());
        namaField.setText(dosen.getNama());
        emailField.setText(dosen.getEmail());
        alamatField.setText(dosen.getAlamat());
        jabatanCombo.setValue(dosen.getJabatan());
        statusCombo.setValue(dosen.getStatus());
        passwordField.setText(dosen.getPassword());
    }

    private void clearForm() {
        nipField.clear();
        namaField.clear();
        emailField.clear();
        alamatField.clear();
        jabatanCombo.setValue(null);
        statusCombo.setValue("aktif");
        passwordField.clear();
        assignedMataKuliah.clear();
        loadMataKuliah(); // Reload available mata kuliah
        table.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (nipField.getText().trim().isEmpty()) {
            errors.append("- NIP harus diisi\n");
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
        if (jabatanCombo.getValue() == null) {
            errors.append("- Jabatan harus dipilih\n");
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