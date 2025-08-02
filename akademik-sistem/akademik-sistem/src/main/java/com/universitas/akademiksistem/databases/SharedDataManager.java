package com.universitas.akademiksistem.databases;

import com.universitas.akademiksistem.controller.DosenController;
import com.universitas.akademiksistem.controller.MahasiswaController;
import com.universitas.akademiksistem.controller.MatakuliahController;
import com.universitas.akademiksistem.model.Dosen;
import com.universitas.akademiksistem.model.Mahasiswa;
import com.universitas.akademiksistem.model.MataKuliah;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.universitas.akademiksistem.database.DatabaseHelper;

/**
 * SharedDataManager adalah singleton class yang menyimpan dan memperbarui
 * data Mahasiswa, Dosen, dan MataKuliah secara terpusat dan real-time
 * menggunakan ObservableList untuk integrasi dengan JavaFX.
 */
public class SharedDataManager {

    private static SharedDataManager instance;

    private final ObservableList<Dosen> dosenList = FXCollections.observableArrayList();
    private final ObservableList<Mahasiswa> mahasiswaList = FXCollections.observableArrayList();
    private final ObservableList<MataKuliah> mataKuliahList = FXCollections.observableArrayList();

    private SharedDataManager() {
        refreshAll();
    }

    public static SharedDataManager getInstance() {
        if (instance == null) {
            instance = new SharedDataManager();
        }
        return instance;
    }

    // =======================
    // === Getter List Data ==
    // =======================

    public ObservableList<Dosen> getDosenList() {
        return dosenList;
    }

    public ObservableList<Mahasiswa> getMahasiswaList() {
        return mahasiswaList;
    }

    public ObservableList<MataKuliah> getMataKuliahList() {
        return mataKuliahList;
    }

    // ========================
    // === Refresh Functions ==
    // ========================

    public void refreshDosenData() {
        DosenController controller = new DosenController();
        dosenList.clear();
        dosenList.addAll(controller.getAllDosen());
    }

    public void refreshMahasiswaData() {
        MahasiswaController controller = new MahasiswaController();
        mahasiswaList.clear();
        mahasiswaList.addAll(controller.getAllMahasiswa());
    }

    public void refreshMataKuliahData() {
        MatakuliahController controller = new MatakuliahController();
        mataKuliahList.clear();
        mataKuliahList.addAll(controller.getAllMataKuliah());
    }

    /**
     * Refresh semua jenis data sekaligus (Mahasiswa, Dosen, MataKuliah)
     */
    public void refreshAll() {
        refreshMahasiswaData();
        refreshDosenData();
        refreshMataKuliahData();
    }
}
