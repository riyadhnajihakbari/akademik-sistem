package com.universitas.akademiksistem.controller;

import com.universitas.akademiksistem.database.DatabaseHelper;
import com.universitas.akademiksistem.model.Dosen;
import com.universitas.akademiksistem.model.MataKuliah;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Controller untuk menangani CRUD operasi Dosen
 * UPDATED untuk Admin Dashboard Support
 */
public class DosenController {
    private DatabaseHelper dbHelper;

    public DosenController() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    /**
     * Mendapatkan semua data dosen untuk admin dashboard
     * @return List dosen dengan semua field
     */
    public List<Dosen> getAllDosen() {
        List<Dosen> dosenList = new ArrayList<>();

        String query = """
            SELECT d.nip, d.jabatan, d.password, d.role, d.status, d.id_person, d.created_at,
                   p.id, p.nama, p.email, p.alamat, p.created_at as person_created_at
            FROM dosen d
            JOIN person p ON d.id_person = p.id
            ORDER BY d.nip
            """;

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                Dosen dosen = new Dosen();
                dosen.setId(rs.getInt("id"));
                dosen.setNama(rs.getString("nama"));
                dosen.setEmail(rs.getString("email"));
                dosen.setAlamat(rs.getString("alamat"));
                dosen.setNip(rs.getString("nip"));
                dosen.setJabatan(rs.getString("jabatan"));

                // Handle password, role, status - might be null if columns don't exist yet
                try {
                    dosen.setPassword(rs.getString("password"));
                    dosen.setRole(rs.getString("role"));
                    dosen.setStatus(rs.getString("status"));
                } catch (SQLException e) {
                    // Set default values if columns don't exist
                    dosen.setPassword("password123");
                    dosen.setRole("dosen");
                    dosen.setStatus("aktif");
                }

                dosen.setIdPerson(rs.getInt("id_person"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    dosen.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                dosenList.add(dosen);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all dosen: " + e.getMessage());
            e.printStackTrace();
        }

        return dosenList;
    }

    /**
     * Mendapatkan dosen berdasarkan NIP
     * @param nip NIP dosen
     * @return Dosen object jika ditemukan, null jika tidak
     */
    public Dosen getDosenByNip(String nip) {
        if (nip == null || nip.trim().isEmpty()) {
            return null;
        }

        String query = """
            SELECT d.nip, d.jabatan, d.password, d.role, d.status, d.id_person, d.created_at,
                   p.id, p.nama, p.email, p.alamat, p.created_at as person_created_at
            FROM dosen d
            JOIN person p ON d.id_person = p.id
            WHERE d.nip = ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, nip)) {
            if (rs.next()) {
                Dosen dosen = new Dosen();
                dosen.setId(rs.getInt("id"));
                dosen.setNama(rs.getString("nama"));
                dosen.setEmail(rs.getString("email"));
                dosen.setAlamat(rs.getString("alamat"));
                dosen.setNip(rs.getString("nip"));
                dosen.setJabatan(rs.getString("jabatan"));

                // Handle password, role, status - might be null if columns don't exist yet
                try {
                    dosen.setPassword(rs.getString("password"));
                    dosen.setRole(rs.getString("role"));
                    dosen.setStatus(rs.getString("status"));
                } catch (SQLException e) {
                    // Set default values if columns don't exist
                    dosen.setPassword("password123");
                    dosen.setRole("dosen");
                    dosen.setStatus("aktif");
                }

                dosen.setIdPerson(rs.getInt("id_person"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    dosen.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                return dosen;
            }
        } catch (SQLException e) {
            System.err.println("Error getting dosen by NIP: " + e.getMessage());
        }

        return null;
    }

    /**
     * Menambahkan dosen baru dengan data lengkap (admin)
     * @param dosen Dosen object yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean addDosen(Dosen dosen) {
        if (dosen == null || !dosen.isValid()) {
            return false;
        }

        // Cek apakah NIP sudah ada
        if (isNipExists(dosen.getNip())) {
            return false;
        }

        // Cek apakah email sudah ada
        if (isEmailExists(dosen.getEmail())) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Insert ke tabel person
            String personQuery = "INSERT INTO person (nama, email, alamat) VALUES (?, ?, ?)";
            int personId = dbHelper.executeInsert(personQuery,
                    dosen.getNama(), dosen.getEmail(), dosen.getAlamat());

            if (personId > 0) {
                // Insert ke tabel dosen dengan data lengkap
                String dosenQuery = "INSERT INTO dosen (nip, jabatan, password, role, status, id_person) VALUES (?, ?, ?, ?, ?, ?)";

                // Set default values if not provided
                String password = (dosen.getPassword() != null && !dosen.getPassword().trim().isEmpty())
                        ? dosen.getPassword() : "dosen" + dosen.getNip();
                String role = (dosen.getRole() != null && !dosen.getRole().trim().isEmpty())
                        ? dosen.getRole() : "dosen";
                String status = (dosen.getStatus() != null && !dosen.getStatus().trim().isEmpty())
                        ? dosen.getStatus() : "aktif";

                int result = dbHelper.executeUpdate(dosenQuery,
                        dosen.getNip(), dosen.getJabatan(), password, role, status, personId);

                if (result > 0) {
                    dbHelper.commitTransaction();
                    return true;
                }
            }

            dbHelper.rollbackTransaction();
            return false;

        } catch (SQLException e) {
            try {
                dbHelper.rollbackTransaction();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error adding dosen: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengupdate data dosen dengan data lengkap (admin)
     * @param dosen Dosen object dengan data baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateDosen(Dosen dosen) {
        if (dosen == null || !dosen.isValid()) {
            return false;
        }

        // Cek apakah dosen ada
        Dosen existingDosen = getDosenByNip(dosen.getNip());
        if (existingDosen == null) {
            return false;
        }

        // Cek apakah email sudah digunakan dosen lain
        if (isEmailExistsForUpdate(dosen.getEmail(), dosen.getNip())) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Update tabel person
            String personQuery = "UPDATE person SET nama = ?, email = ?, alamat = ? WHERE id = ?";
            int personResult = dbHelper.executeUpdate(personQuery,
                    dosen.getNama(), dosen.getEmail(), dosen.getAlamat(), existingDosen.getIdPerson());

            if (personResult > 0) {
                // Update tabel dosen dengan data lengkap
                String dosenQuery = "UPDATE dosen SET jabatan = ?, password = ?, status = ? WHERE nip = ?";

                // Keep existing values if not provided
                String password = (dosen.getPassword() != null && !dosen.getPassword().trim().isEmpty())
                        ? dosen.getPassword() : existingDosen.getPassword();
                String status = (dosen.getStatus() != null && !dosen.getStatus().trim().isEmpty())
                        ? dosen.getStatus() : existingDosen.getStatus();

                int dosenResult = dbHelper.executeUpdate(dosenQuery,
                        dosen.getJabatan(), password, status, dosen.getNip());

                if (dosenResult > 0) {
                    dbHelper.commitTransaction();
                    return true;
                }
            }

            dbHelper.rollbackTransaction();
            return false;

        } catch (SQLException e) {
            try {
                dbHelper.rollbackTransaction();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error updating dosen: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus dosen berdasarkan NIP
     * @param nip NIP dosen yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    public boolean deleteDosen(String nip) {
        if (nip == null || nip.trim().isEmpty()) {
            return false;
        }

        // Cek apakah dosen ada
        Dosen dosen = getDosenByNip(nip);
        if (dosen == null) {
            return false;
        }

        // Cek apakah dosen masih mengajar mata kuliah
        if (isDosenTeachingCourse(nip)) {
            return false; // Tidak bisa dihapus karena masih mengajar
        }

        try {
            dbHelper.beginTransaction();

            // Hapus dari tabel dosen
            String dosenQuery = "DELETE FROM dosen WHERE nip = ?";
            int dosenResult = dbHelper.executeUpdate(dosenQuery, nip);

            if (dosenResult > 0) {
                // Hapus dari tabel person
                String personQuery = "DELETE FROM person WHERE id = ?";
                int personResult = dbHelper.executeUpdate(personQuery, dosen.getIdPerson());

                if (personResult > 0) {
                    dbHelper.commitTransaction();
                    return true;
                }
            }

            dbHelper.rollbackTransaction();
            return false;

        } catch (SQLException e) {
            try {
                dbHelper.rollbackTransaction();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error deleting dosen: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mencari dosen berdasarkan nama atau NIP
     * @param keyword Kata kunci pencarian
     * @return List dosen yang cocok
     */
    public List<Dosen> searchDosen(String keyword) {
        List<Dosen> dosenList = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllDosen();
        }

        String query = """
            SELECT d.nip, d.jabatan, d.password, d.role, d.status, d.id_person, d.created_at,
                   p.id, p.nama, p.email, p.alamat, p.created_at as person_created_at
            FROM dosen d
            JOIN person p ON d.id_person = p.id
            WHERE d.nip LIKE ? OR p.nama LIKE ? OR d.jabatan LIKE ?
            ORDER BY d.nip
            """;

        String searchPattern = "%" + keyword + "%";

        try (ResultSet rs = dbHelper.executeQuery(query, searchPattern, searchPattern, searchPattern)) {
            while (rs.next()) {
                Dosen dosen = new Dosen();
                dosen.setId(rs.getInt("id"));
                dosen.setNama(rs.getString("nama"));
                dosen.setEmail(rs.getString("email"));
                dosen.setAlamat(rs.getString("alamat"));
                dosen.setNip(rs.getString("nip"));
                dosen.setJabatan(rs.getString("jabatan"));

                // Handle password, role, status - might be null if columns don't exist yet
                try {
                    dosen.setPassword(rs.getString("password"));
                    dosen.setRole(rs.getString("role"));
                    dosen.setStatus(rs.getString("status"));
                } catch (SQLException e) {
                    // Set default values if columns don't exist
                    dosen.setPassword("password123");
                    dosen.setRole("dosen");
                    dosen.setStatus("aktif");
                }

                dosen.setIdPerson(rs.getInt("id_person"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    dosen.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                dosenList.add(dosen);
            }
        } catch (SQLException e) {
            System.err.println("Error searching dosen: " + e.getMessage());
        }

        return dosenList;
    }

    /**
     * Reset password dosen (admin)
     * @param nip NIP dosen
     * @param newPassword Password baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean resetPassword(String nip, String newPassword) {
        if (nip == null || nip.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            return false;
        }

        try {
            String query = "UPDATE dosen SET password = ? WHERE nip = ?";
            int result = dbHelper.executeUpdate(query, newPassword, nip);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error resetting dosen password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update status dosen (admin)
     * @param nip NIP dosen
     * @param newStatus Status baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateStatus(String nip, String newStatus) {
        if (nip == null || nip.trim().isEmpty() || newStatus == null || newStatus.trim().isEmpty()) {
            return false;
        }

        try {
            String query = "UPDATE dosen SET status = ? WHERE nip = ?";
            int result = dbHelper.executeUpdate(query, newStatus, nip);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating dosen status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Assign mata kuliah ke dosen (admin)
     * @param nip NIP dosen
     * @param mataKuliahList List mata kuliah yang akan diampu
     * @return true jika berhasil, false jika gagal
     */
    public boolean assignMataKuliah(String nip, List<MataKuliah> mataKuliahList) {
        if (nip == null || nip.trim().isEmpty()) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Update mata kuliah yang akan diampu dosen ini
            String updateQuery = "UPDATE matakuliah SET dosen_nip = ? WHERE kode_mk = ?";

            for (MataKuliah mk : mataKuliahList) {
                dbHelper.executeUpdate(updateQuery, nip, mk.getKodeMK());
            }

            dbHelper.commitTransaction();
            return true;

        } catch (SQLException e) {
            try {
                dbHelper.rollbackTransaction();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error assigning mata kuliah: " + e.getMessage());
            return false;
        }
    }

    /**
     * Unassign mata kuliah dari dosen (admin)
     * @param mataKuliahList List mata kuliah yang akan dilepas
     * @return true jika berhasil, false jika gagal
     */
    public boolean unassignMataKuliah(List<MataKuliah> mataKuliahList) {
        try {
            dbHelper.beginTransaction();

            // Remove dosen assignment dari mata kuliah
            String updateQuery = "UPDATE matakuliah SET dosen_nip = NULL WHERE kode_mk = ?";

            for (MataKuliah mk : mataKuliahList) {
                dbHelper.executeUpdate(updateQuery, mk.getKodeMK());
            }

            dbHelper.commitTransaction();
            return true;

        } catch (SQLException e) {
            try {
                dbHelper.rollbackTransaction();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error unassigning mata kuliah: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mendapatkan statistik dosen untuk admin dashboard
     * @return Map dengan statistik
     */
    public Map<String, Object> getDosenStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try {
            // Total dosen berdasarkan status
            String statusQuery = "SELECT status, COUNT(*) as jumlah FROM dosen GROUP BY status";
            ResultSet rs = dbHelper.executeQuery(statusQuery);
            Map<String, Integer> statusStats = new HashMap<>();
            while (rs.next()) {
                statusStats.put(rs.getString("status"), rs.getInt("jumlah"));
            }
            stats.put("status_distribution", statusStats);

            // Total dosen berdasarkan jabatan
            String jabatanQuery = "SELECT jabatan, COUNT(*) as jumlah FROM dosen GROUP BY jabatan ORDER BY jumlah DESC";
            rs = dbHelper.executeQuery(jabatanQuery);
            Map<String, Integer> jabatanStats = new HashMap<>();
            while (rs.next()) {
                jabatanStats.put(rs.getString("jabatan"), rs.getInt("jumlah"));
            }
            stats.put("jabatan_distribution", jabatanStats);

        } catch (SQLException e) {
            System.err.println("Error getting dosen statistics: " + e.getMessage());
        }

        return stats;
    }

    /**
     * Mengecek apakah NIP sudah ada
     * @param nip NIP yang akan dicek
     * @return true jika sudah ada, false jika belum
     */
    public boolean isNipExists(String nip) {
        if (nip == null || nip.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM dosen WHERE nip = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, nip)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking NIP existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mengecek apakah email sudah ada
     * @param email Email yang akan dicek
     * @return true jika sudah ada, false jika belum
     */
    public boolean isEmailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM person WHERE email = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, email)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mengecek apakah email sudah digunakan dosen lain (untuk update)
     * @param email Email yang akan dicek
     * @param currentNip NIP dosen saat ini
     * @return true jika sudah digunakan dosen lain, false jika belum
     */
    public boolean isEmailExistsForUpdate(String email, String currentNip) {
        if (email == null || email.trim().isEmpty() || currentNip == null) {
            return false;
        }

        String query = """
            SELECT COUNT(*) FROM person p 
            JOIN dosen d ON p.id = d.id_person 
            WHERE p.email = ? AND d.nip != ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, email, currentNip)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking email existence for update: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mengecek apakah dosen masih mengajar mata kuliah
     * @param nip NIP dosen
     * @return true jika masih mengajar, false jika tidak
     */
    public boolean isDosenTeachingCourse(String nip) {
        if (nip == null || nip.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM matakuliah WHERE dosen_nip = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, nip)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking if dosen is teaching: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mendapatkan jumlah total dosen
     * @return Jumlah dosen
     */
    public int getTotalDosen() {
        return dbHelper.getRecordCount("dosen");
    }

    /**
     * Mendapatkan daftar jabatan yang tersedia
     * @return List jabatan
     */
    public List<String> getAvailableJabatan() {
        List<String> jabatanList = new ArrayList<>();

        String query = "SELECT DISTINCT jabatan FROM dosen ORDER BY jabatan";

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                jabatanList.add(rs.getString("jabatan"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting available jabatan: " + e.getMessage());
        }

        return jabatanList;
    }

    /**
     * Mendapatkan mata kuliah yang diajar oleh dosen
     * @param nip NIP dosen
     * @return List mata kuliah
     */
    public List<String> getMatakuliahByDosen(String nip) {
        List<String> matakuliahList = new ArrayList<>();

        if (nip == null || nip.trim().isEmpty()) {
            return matakuliahList;
        }

        String query = "SELECT kode_mk, nama_mk FROM matakuliah WHERE dosen_nip = ? ORDER BY kode_mk";

        try (ResultSet rs = dbHelper.executeQuery(query, nip)) {
            while (rs.next()) {
                String courseInfo = rs.getString("kode_mk") + " - " + rs.getString("nama_mk");
                matakuliahList.add(courseInfo);
            }
        } catch (SQLException e) {
            System.err.println("Error getting mata kuliah by dosen: " + e.getMessage());
        }

        return matakuliahList;
    }
}