package com.universitas.akademiksistem.controller;

import com.universitas.akademiksistem.database.DatabaseHelper;
import com.universitas.akademiksistem.model.MataKuliah;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk menangani CRUD operasi MataKuliah
 */
public class MatakuliahController {
    private DatabaseHelper dbHelper;

    public MatakuliahController() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    /**
     * Mendapatkan semua data mata kuliah
     * @return List mata kuliah
     */
    public List<MataKuliah> getAllMataKuliah() {
        List<MataKuliah> mataKuliahList = new ArrayList<>();

        String query = """
            SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester, mk.dosen_nip, mk.created_at,
                   p.nama as dosen_nama
            FROM matakuliah mk
            LEFT JOIN dosen d ON mk.dosen_nip = d.nip
            LEFT JOIN person p ON d.id_person = p.id
            ORDER BY mk.semester, mk.kode_mk
            """;

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                MataKuliah mataKuliah = new MataKuliah();
                mataKuliah.setKodeMk(rs.getString("kode_mk"));
                mataKuliah.setNamaMk(rs.getString("nama_mk"));
                mataKuliah.setSks(rs.getInt("sks"));
                mataKuliah.setSemester(rs.getInt("semester"));
                mataKuliah.setDosenNip(rs.getString("dosen_nip"));
                mataKuliah.setDosenNama(rs.getString("dosen_nama"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mataKuliah.setCreatedAtFromString(createdAtStr);
                }

                mataKuliahList.add(mataKuliah);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all mata kuliah: " + e.getMessage());
            e.printStackTrace();
        }

        return mataKuliahList;
    }

    /**
     * Mendapatkan mata kuliah berdasarkan kode
     * @param kodeMK Kode mata kuliah
     * @return MataKuliah object jika ditemukan, null jika tidak
     */
    public MataKuliah getMataKuliahByKode(String kodeMK) {
        if (kodeMK == null || kodeMK.trim().isEmpty()) {
            return null;
        }

        String query = """
            SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester, mk.dosen_nip, mk.created_at,
                   p.nama as dosen_nama
            FROM matakuliah mk
            LEFT JOIN dosen d ON mk.dosen_nip = d.nip
            LEFT JOIN person p ON d.id_person = p.id
            WHERE mk.kode_mk = ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, kodeMK)) {
            if (rs.next()) {
                MataKuliah mataKuliah = new MataKuliah();
                mataKuliah.setKodeMk(rs.getString("kode_mk"));
                mataKuliah.setNamaMk(rs.getString("nama_mk"));
                mataKuliah.setSks(rs.getInt("sks"));
                mataKuliah.setSemester(rs.getInt("semester"));
                mataKuliah.setDosenNip(rs.getString("dosen_nip"));
                mataKuliah.setDosenNama(rs.getString("dosen_nama"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mataKuliah.setCreatedAtFromString(createdAtStr);
                }

                return mataKuliah;
            }
        } catch (SQLException e) {
            System.err.println("Error getting mata kuliah by kode: " + e.getMessage());
        }

        return null;
    }

    /**
     * Menambahkan mata kuliah baru
     * @param mataKuliah MataKuliah object yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean addMataKuliah(MataKuliah mataKuliah) {
        if (mataKuliah == null || !mataKuliah.isValid()) {
            return false;
        }

        // Cek apakah kode mata kuliah sudah ada
        if (isKodeMKExists(mataKuliah.getKodeMk())) {
            return false;
        }

        try {
            String query = "INSERT INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip) VALUES (?, ?, ?, ?, ?)";
            int result = dbHelper.executeUpdate(query,
                    mataKuliah.getKodeMk(), mataKuliah.getNamaMk(), mataKuliah.getSks(),
                    mataKuliah.getSemester(), mataKuliah.getDosenNip());

            return result > 0;

        } catch (SQLException e) {
            System.err.println("Error adding mata kuliah: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengupdate data mata kuliah
     * @param mataKuliah MataKuliah object dengan data baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateMataKuliah(MataKuliah mataKuliah) {
        if (mataKuliah == null || !mataKuliah.isValid()) {
            return false;
        }

        // Cek apakah mata kuliah ada
        MataKuliah existingMK = getMataKuliahByKode(mataKuliah.getKodeMk());
        if (existingMK == null) {
            return false;
        }

        try {
            String query = "UPDATE matakuliah SET nama_mk = ?, sks = ?, semester = ?, dosen_nip = ? WHERE kode_mk = ?";
            int result = dbHelper.executeUpdate(query,
                    mataKuliah.getNamaMk(), mataKuliah.getSks(), mataKuliah.getSemester(),
                    mataKuliah.getDosenNip(), mataKuliah.getKodeMk());

            return result > 0;

        } catch (SQLException e) {
            System.err.println("Error updating mata kuliah: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus mata kuliah berdasarkan kode
     * @param kodeMK Kode mata kuliah yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    public boolean deleteMataKuliah(String kodeMK) {
        if (kodeMK == null || kodeMK.trim().isEmpty()) {
            return false;
        }

        // Cek apakah mata kuliah ada
        MataKuliah mataKuliah = getMataKuliahByKode(kodeMK);
        if (mataKuliah == null) {
            return false;
        }

        // Cek apakah mata kuliah masih memiliki nilai
        if (hasNilaiRecords(kodeMK)) {
            return false; // Tidak bisa dihapus karena masih ada nilai
        }

        try {
            String query = "DELETE FROM matakuliah WHERE kode_mk = ?";
            int result = dbHelper.executeUpdate(query, kodeMK);

            return result > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting mata kuliah: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mencari mata kuliah berdasarkan nama atau kode
     * @param keyword Kata kunci pencarian
     * @return List mata kuliah yang cocok
     */
    public List<MataKuliah> searchMataKuliah(String keyword) {
        List<MataKuliah> mataKuliahList = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllMataKuliah();
        }

        String query = """
            SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester, mk.dosen_nip, mk.created_at,
                   p.nama as dosen_nama
            FROM matakuliah mk
            LEFT JOIN dosen d ON mk.dosen_nip = d.nip
            LEFT JOIN person p ON d.id_person = p.id
            WHERE mk.kode_mk LIKE ? OR mk.nama_mk LIKE ? OR p.nama LIKE ?
            ORDER BY mk.semester, mk.kode_mk
            """;

        String searchPattern = "%" + keyword + "%";

        try (ResultSet rs = dbHelper.executeQuery(query, searchPattern, searchPattern, searchPattern)) {
            while (rs.next()) {
                MataKuliah mataKuliah = new MataKuliah();
                mataKuliah.setKodeMK(rs.getString("kode_mk"));
                mataKuliah.setNamaMK(rs.getString("nama_mk"));
                mataKuliah.setSks(rs.getInt("sks"));
                mataKuliah.setSemester(rs.getInt("semester"));
                mataKuliah.setDosenNip(rs.getString("dosen_nip"));
                mataKuliah.setDosenNama(rs.getString("dosen_nama"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mataKuliah.setCreatedAtFromString(createdAtStr);
                }

                mataKuliahList.add(mataKuliah);
            }
        } catch (SQLException e) {
            System.err.println("Error searching mata kuliah: " + e.getMessage());
        }

        return mataKuliahList;
    }

    /**
     * Mendapatkan mata kuliah berdasarkan semester
     * @param semester Semester
     * @return List mata kuliah
     */
    public List<MataKuliah> getMataKuliahBySemester(int semester) {
        List<MataKuliah> mataKuliahList = new ArrayList<>();

        if (semester < 1 || semester > 8) {
            return mataKuliahList;
        }

        String query = """
            SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester, mk.dosen_nip, mk.created_at,
                   p.nama as dosen_nama
            FROM matakuliah mk
            LEFT JOIN dosen d ON mk.dosen_nip = d.nip
            LEFT JOIN person p ON d.id_person = p.id
            WHERE mk.semester = ?
            ORDER BY mk.kode_mk
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, semester)) {
            while (rs.next()) {
                MataKuliah mataKuliah = new MataKuliah();
                mataKuliah.setKodeMK(rs.getString("kode_mk"));
                mataKuliah.setNamaMK(rs.getString("nama_mk"));
                mataKuliah.setSks(rs.getInt("sks"));
                mataKuliah.setSemester(rs.getInt("semester"));
                mataKuliah.setDosenNip(rs.getString("dosen_nip"));
                mataKuliah.setDosenNama(rs.getString("dosen_nama"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mataKuliah.setCreatedAtFromString(createdAtStr);
                }

                mataKuliahList.add(mataKuliah);
            }
        } catch (SQLException e) {
            System.err.println("Error getting mata kuliah by semester: " + e.getMessage());
        }

        return mataKuliahList;
    }

    /**
     * Mendapatkan mata kuliah berdasarkan dosen
     * @param dosenNip NIP dosen
     * @return List mata kuliah
     */
    public List<MataKuliah> getMataKuliahByDosen(String dosenNip) {
        List<MataKuliah> mataKuliahList = new ArrayList<>();

        if (dosenNip == null || dosenNip.trim().isEmpty()) {
            return mataKuliahList;
        }

        String query = """
            SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester, mk.dosen_nip, mk.created_at,
                   p.nama as dosen_nama
            FROM matakuliah mk
            LEFT JOIN dosen d ON mk.dosen_nip = d.nip
            LEFT JOIN person p ON d.id_person = p.id
            WHERE mk.dosen_nip = ?
            ORDER BY mk.semester, mk.kode_mk
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, dosenNip)) {
            while (rs.next()) {
                MataKuliah mataKuliah = new MataKuliah();
                mataKuliah.setKodeMK(rs.getString("kode_mk"));
                mataKuliah.setNamaMK(rs.getString("nama_mk"));
                mataKuliah.setSks(rs.getInt("sks"));
                mataKuliah.setSemester(rs.getInt("semester"));
                mataKuliah.setDosenNip(rs.getString("dosen_nip"));
                mataKuliah.setDosenNama(rs.getString("dosen_nama"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mataKuliah.setCreatedAtFromString(createdAtStr);
                }

                mataKuliahList.add(mataKuliah);
            }
        } catch (SQLException e) {
            System.err.println("Error getting mata kuliah by dosen: " + e.getMessage());
        }

        return mataKuliahList;
    }

    /**
     * Mengecek apakah kode mata kuliah sudah ada
     * @param kodeMK Kode mata kuliah yang akan dicek
     * @return true jika sudah ada, false jika belum
     */
    public boolean isKodeMKExists(String kodeMK) {
        if (kodeMK == null || kodeMK.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM matakuliah WHERE kode_mk = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, kodeMK)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking kode MK existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mengecek apakah mata kuliah memiliki record nilai
     * @param kodeMK Kode mata kuliah
     * @return true jika memiliki record nilai, false jika tidak
     */
    public boolean hasNilaiRecords(String kodeMK) {
        if (kodeMK == null || kodeMK.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM nilai WHERE kode_mk = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, kodeMK)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking nilai records: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mendapatkan jumlah total mata kuliah
     * @return Jumlah mata kuliah
     */
    public int getTotalMataKuliah() {
        return dbHelper.getRecordCount("matakuliah");
    }

    /**
     * Mendapatkan total SKS semua mata kuliah
     * @return Total SKS
     */
    public int getTotalSKS() {
        try {
            String query = "SELECT SUM(sks) FROM matakuliah";
            try (ResultSet rs = dbHelper.executeQuery(query)) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting total SKS: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Mendapatkan daftar semester yang tersedia
     * @return List semester
     */
    public List<Integer> getAvailableSemesters() {
        List<Integer> semesterList = new ArrayList<>();

        String query = "SELECT DISTINCT semester FROM matakuliah ORDER BY semester";

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                semesterList.add(rs.getInt("semester"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting available semesters: " + e.getMessage());
        }

        return semesterList;
    }

    /**
     * Mendapatkan statistik mata kuliah per semester
     * @return Map dengan semester sebagai key dan jumlah mata kuliah sebagai value
     */
    public java.util.Map<Integer, Integer> getStatistikPerSemester() {
        java.util.Map<Integer, Integer> statistik = new java.util.HashMap<>();

        String query = "SELECT semester, COUNT(*) as jumlah FROM matakuliah GROUP BY semester ORDER BY semester";

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                statistik.put(rs.getInt("semester"), rs.getInt("jumlah"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting statistik per semester: " + e.getMessage());
        }

        return statistik;
    }
}