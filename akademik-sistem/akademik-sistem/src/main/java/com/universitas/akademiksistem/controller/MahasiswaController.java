package com.universitas.akademiksistem.controller;

import com.universitas.akademiksistem.database.DatabaseHelper;
import com.universitas.akademiksistem.model.Mahasiswa;
import com.universitas.akademiksistem.model.MataKuliah;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Controller untuk menangani CRUD operasi Mahasiswa
 * UPDATED untuk Admin Dashboard Support
 */
public class MahasiswaController {
    private DatabaseHelper dbHelper;

    public MahasiswaController() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    /**
     * Mendapatkan semua data mahasiswa untuk admin dashboard
     * @return List mahasiswa dengan semua field
     */
    public List<Mahasiswa> getAllMahasiswa() {
        List<Mahasiswa> mahasiswaList = new ArrayList<>();

        String query = """
            SELECT m.nim, m.prodi, m.semester, m.password, m.role, m.status, m.id_person, m.created_at,
                   p.id, p.nama, p.email, p.alamat, p.created_at as person_created_at
            FROM mahasiswa m
            JOIN person p ON m.id_person = p.id
            ORDER BY m.nim
            """;

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                Mahasiswa mahasiswa = new Mahasiswa();
                mahasiswa.setId(rs.getInt("id"));
                mahasiswa.setNama(rs.getString("nama"));
                mahasiswa.setEmail(rs.getString("email"));
                mahasiswa.setAlamat(rs.getString("alamat"));
                mahasiswa.setNim(rs.getString("nim"));
                mahasiswa.setProdi(rs.getString("prodi"));
                mahasiswa.setSemester(rs.getInt("semester"));

                // Handle password, role, status - might be null if columns don't exist yet
                try {
                    mahasiswa.setPassword(rs.getString("password"));
                    mahasiswa.setRole(rs.getString("role"));
                    mahasiswa.setStatus(rs.getString("status"));
                } catch (SQLException e) {
                    // Set default values if columns don't exist
                    mahasiswa.setPassword("password123");
                    mahasiswa.setRole("mahasiswa");
                    mahasiswa.setStatus("aktif");
                }

                mahasiswa.setIdPerson(rs.getInt("id_person"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mahasiswa.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                mahasiswaList.add(mahasiswa);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all mahasiswa: " + e.getMessage());
            e.printStackTrace();
        }

        return mahasiswaList;
    }

    /**
     * Mendapatkan mahasiswa berdasarkan NIM
     * @param nim NIM mahasiswa
     * @return Mahasiswa object jika ditemukan, null jika tidak
     */
    public Mahasiswa getMahasiswaByNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            return null;
        }

        String query = """
            SELECT m.nim, m.prodi, m.semester, m.password, m.role, m.status, m.id_person, m.created_at,
                   p.id, p.nama, p.email, p.alamat, p.created_at as person_created_at
            FROM mahasiswa m
            JOIN person p ON m.id_person = p.id
            WHERE m.nim = ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, nim)) {
            if (rs.next()) {
                Mahasiswa mahasiswa = new Mahasiswa();
                mahasiswa.setId(rs.getInt("id"));
                mahasiswa.setNama(rs.getString("nama"));
                mahasiswa.setEmail(rs.getString("email"));
                mahasiswa.setAlamat(rs.getString("alamat"));
                mahasiswa.setNim(rs.getString("nim"));
                mahasiswa.setProdi(rs.getString("prodi"));
                mahasiswa.setSemester(rs.getInt("semester"));

                // Handle password, role, status - might be null if columns don't exist yet
                try {
                    mahasiswa.setPassword(rs.getString("password"));
                    mahasiswa.setRole(rs.getString("role"));
                    mahasiswa.setStatus(rs.getString("status"));
                } catch (SQLException e) {
                    // Set default values if columns don't exist
                    mahasiswa.setPassword("password123");
                    mahasiswa.setRole("mahasiswa");
                    mahasiswa.setStatus("aktif");
                }

                mahasiswa.setIdPerson(rs.getInt("id_person"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mahasiswa.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                return mahasiswa;
            }
        } catch (SQLException e) {
            System.err.println("Error getting mahasiswa by NIM: " + e.getMessage());
        }

        return null;
    }

    /**
     * Menambahkan mahasiswa baru dengan data lengkap (admin)
     * @param mahasiswa Mahasiswa object yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean addMahasiswa(Mahasiswa mahasiswa) {
        if (mahasiswa == null || !mahasiswa.isValid()) {
            return false;
        }

        // Cek apakah NIM sudah ada
        if (isNimExists(mahasiswa.getNim())) {
            return false;
        }

        // Cek apakah email sudah ada
        if (isEmailExists(mahasiswa.getEmail())) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Insert ke tabel person
            String personQuery = "INSERT INTO person (nama, email, alamat) VALUES (?, ?, ?)";
            int personId = dbHelper.executeInsert(personQuery,
                    mahasiswa.getNama(), mahasiswa.getEmail(), mahasiswa.getAlamat());

            if (personId > 0) {
                // Insert ke tabel mahasiswa dengan data lengkap
                String mahasiswaQuery = "INSERT INTO mahasiswa (nim, prodi, semester, password, role, status, id_person) VALUES (?, ?, ?, ?, ?, ?, ?)";

                // Set default values if not provided
                String password = (mahasiswa.getPassword() != null && !mahasiswa.getPassword().trim().isEmpty())
                        ? mahasiswa.getPassword() : "mhs" + mahasiswa.getNim();
                String role = (mahasiswa.getRole() != null && !mahasiswa.getRole().trim().isEmpty())
                        ? mahasiswa.getRole() : "mahasiswa";
                String status = (mahasiswa.getStatus() != null && !mahasiswa.getStatus().trim().isEmpty())
                        ? mahasiswa.getStatus() : "aktif";

                int result = dbHelper.executeUpdate(mahasiswaQuery,
                        mahasiswa.getNim(), mahasiswa.getProdi(), mahasiswa.getSemester(),
                        password, role, status, personId);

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
            System.err.println("Error adding mahasiswa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengupdate data mahasiswa dengan data lengkap (admin)
     * @param mahasiswa Mahasiswa object dengan data baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateMahasiswa(Mahasiswa mahasiswa) {
        if (mahasiswa == null || !mahasiswa.isValid()) {
            return false;
        }

        // Cek apakah mahasiswa ada
        Mahasiswa existingMahasiswa = getMahasiswaByNim(mahasiswa.getNim());
        if (existingMahasiswa == null) {
            return false;
        }

        // Cek apakah email sudah digunakan mahasiswa lain
        if (isEmailExistsForUpdate(mahasiswa.getEmail(), mahasiswa.getNim())) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Update tabel person
            String personQuery = "UPDATE person SET nama = ?, email = ?, alamat = ? WHERE id = ?";
            int personResult = dbHelper.executeUpdate(personQuery,
                    mahasiswa.getNama(), mahasiswa.getEmail(), mahasiswa.getAlamat(), existingMahasiswa.getIdPerson());

            if (personResult > 0) {
                // Update tabel mahasiswa dengan data lengkap
                String mahasiswaQuery = "UPDATE mahasiswa SET prodi = ?, semester = ?, password = ?, status = ? WHERE nim = ?";

                // Keep existing values if not provided
                String password = (mahasiswa.getPassword() != null && !mahasiswa.getPassword().trim().isEmpty())
                        ? mahasiswa.getPassword() : existingMahasiswa.getPassword();
                String status = (mahasiswa.getStatus() != null && !mahasiswa.getStatus().trim().isEmpty())
                        ? mahasiswa.getStatus() : existingMahasiswa.getStatus();

                int mahasiswaResult = dbHelper.executeUpdate(mahasiswaQuery,
                        mahasiswa.getProdi(), mahasiswa.getSemester(), password, status, mahasiswa.getNim());

                if (mahasiswaResult > 0) {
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
            System.err.println("Error updating mahasiswa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus mahasiswa berdasarkan NIM
     * @param nim NIM mahasiswa yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    public boolean deleteMahasiswa(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            return false;
        }

        // Cek apakah mahasiswa ada
        Mahasiswa mahasiswa = getMahasiswaByNim(nim);
        if (mahasiswa == null) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Hapus dari tabel mahasiswa (akan otomatis hapus dari person karena CASCADE)
            String mahasiswaQuery = "DELETE FROM mahasiswa WHERE nim = ?";
            int mahasiswaResult = dbHelper.executeUpdate(mahasiswaQuery, nim);

            if (mahasiswaResult > 0) {
                // Hapus dari tabel person
                String personQuery = "DELETE FROM person WHERE id = ?";
                int personResult = dbHelper.executeUpdate(personQuery, mahasiswa.getIdPerson());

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
            System.err.println("Error deleting mahasiswa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mencari mahasiswa berdasarkan nama atau NIM
     * @param keyword Kata kunci pencarian
     * @return List mahasiswa yang cocok
     */
    public List<Mahasiswa> searchMahasiswa(String keyword) {
        List<Mahasiswa> mahasiswaList = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllMahasiswa();
        }

        String query = """
            SELECT m.nim, m.prodi, m.semester, m.password, m.role, m.status, m.id_person, m.created_at,
                   p.id, p.nama, p.email, p.alamat, p.created_at as person_created_at
            FROM mahasiswa m
            JOIN person p ON m.id_person = p.id
            WHERE m.nim LIKE ? OR p.nama LIKE ? OR m.prodi LIKE ?
            ORDER BY m.nim
            """;

        String searchPattern = "%" + keyword + "%";

        try (ResultSet rs = dbHelper.executeQuery(query, searchPattern, searchPattern, searchPattern)) {
            while (rs.next()) {
                Mahasiswa mahasiswa = new Mahasiswa();
                mahasiswa.setId(rs.getInt("id"));
                mahasiswa.setNama(rs.getString("nama"));
                mahasiswa.setEmail(rs.getString("email"));
                mahasiswa.setAlamat(rs.getString("alamat"));
                mahasiswa.setNim(rs.getString("nim"));
                mahasiswa.setProdi(rs.getString("prodi"));
                mahasiswa.setSemester(rs.getInt("semester"));

                // Handle password, role, status - might be null if columns don't exist yet
                try {
                    mahasiswa.setPassword(rs.getString("password"));
                    mahasiswa.setRole(rs.getString("role"));
                    mahasiswa.setStatus(rs.getString("status"));
                } catch (SQLException e) {
                    // Set default values if columns don't exist
                    mahasiswa.setPassword("password123");
                    mahasiswa.setRole("mahasiswa");
                    mahasiswa.setStatus("aktif");
                }

                mahasiswa.setIdPerson(rs.getInt("id_person"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mahasiswa.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                mahasiswaList.add(mahasiswa);
            }
        } catch (SQLException e) {
            System.err.println("Error searching mahasiswa: " + e.getMessage());
        }

        return mahasiswaList;
    }

    /**
     * Mendapatkan mahasiswa berdasarkan program studi
     * @param prodi Program studi
     * @return List mahasiswa
     */
    public List<Mahasiswa> getMahasiswaByProdi(String prodi) {
        List<Mahasiswa> mahasiswaList = new ArrayList<>();

        if (prodi == null || prodi.trim().isEmpty()) {
            return mahasiswaList;
        }

        String query = """
            SELECT m.nim, m.prodi, m.semester, m.password, m.role, m.status, m.id_person, m.created_at,
                   p.id, p.nama, p.email, p.alamat, p.created_at as person_created_at
            FROM mahasiswa m
            JOIN person p ON m.id_person = p.id
            WHERE m.prodi = ?
            ORDER BY m.nim
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, prodi)) {
            while (rs.next()) {
                Mahasiswa mahasiswa = new Mahasiswa();
                mahasiswa.setId(rs.getInt("id"));
                mahasiswa.setNama(rs.getString("nama"));
                mahasiswa.setEmail(rs.getString("email"));
                mahasiswa.setAlamat(rs.getString("alamat"));
                mahasiswa.setNim(rs.getString("nim"));
                mahasiswa.setProdi(rs.getString("prodi"));
                mahasiswa.setSemester(rs.getInt("semester"));

                // Handle password, role, status - might be null if columns don't exist yet
                try {
                    mahasiswa.setPassword(rs.getString("password"));
                    mahasiswa.setRole(rs.getString("role"));
                    mahasiswa.setStatus(rs.getString("status"));
                } catch (SQLException e) {
                    // Set default values if columns don't exist
                    mahasiswa.setPassword("password123");
                    mahasiswa.setRole("mahasiswa");
                    mahasiswa.setStatus("aktif");
                }

                mahasiswa.setIdPerson(rs.getInt("id_person"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    mahasiswa.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                mahasiswaList.add(mahasiswa);
            }
        } catch (SQLException e) {
            System.err.println("Error getting mahasiswa by prodi: " + e.getMessage());
        }

        return mahasiswaList;
    }

    /**
     * Reset password mahasiswa (admin)
     * @param nim NIM mahasiswa
     * @param newPassword Password baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean resetPassword(String nim, String newPassword) {
        if (nim == null || nim.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            return false;
        }

        try {
            String query = "UPDATE mahasiswa SET password = ? WHERE nim = ?";
            int result = dbHelper.executeUpdate(query, newPassword, nim);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error resetting password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update status mahasiswa (admin)
     * @param nim NIM mahasiswa
     * @param newStatus Status baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateStatus(String nim, String newStatus) {
        if (nim == null || nim.trim().isEmpty() || newStatus == null || newStatus.trim().isEmpty()) {
            return false;
        }

        try {
            String query = "UPDATE mahasiswa SET status = ? WHERE nim = ?";
            int result = dbHelper.executeUpdate(query, newStatus, nim);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mendapatkan enrollment mahasiswa
     * @param nim NIM mahasiswa
     * @return List mata kuliah yang diambil
     */
    public List<MataKuliah> getEnrolledMataKuliah(String nim) {
        List<MataKuliah> mataKuliahList = new ArrayList<>();

        if (nim == null || nim.trim().isEmpty()) {
            return mataKuliahList;
        }

        String query = """
            SELECT mk.kode_mk, mk.nama_mk, mk.sks, mk.semester, e.status, e.tahun_akademik, e.semester_akademik
            FROM enrollment e
            JOIN matakuliah mk ON e.kode_mk = mk.kode_mk
            WHERE e.nim = ?
            ORDER BY mk.semester, mk.kode_mk
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, nim)) {
            while (rs.next()) {
                MataKuliah mk = new MataKuliah();
                mk.setKodeMK(rs.getString("kode_mk"));
                mk.setNamaMK(rs.getString("nama_mk"));
                mk.setSks(rs.getInt("sks"));
                mk.setSemester(rs.getInt("semester"));

                mataKuliahList.add(mk);
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrolled mata kuliah: " + e.getMessage());
        }

        return mataKuliahList;
    }

    /**
     * Update enrollment mahasiswa (admin menentukan mata kuliah yang diambil)
     * @param nim NIM mahasiswa
     * @param mataKuliahList List mata kuliah yang akan diambil
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateEnrollment(String nim, List<MataKuliah> mataKuliahList) {
        if (nim == null || nim.trim().isEmpty()) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Hapus enrollment yang lama
            String deleteQuery = "DELETE FROM enrollment WHERE nim = ?";
            dbHelper.executeUpdate(deleteQuery, nim);

            // Tambah enrollment yang baru
            String insertQuery = "INSERT INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, created_by) VALUES (?, ?, ?, ?, ?)";

            String currentYear = String.valueOf(java.time.LocalDate.now().getYear());
            String tahunAkademik = currentYear + "/" + (Integer.parseInt(currentYear) + 1);
            String semesterAkademik = "ganjil"; // Default, bisa disesuaikan

            for (MataKuliah mk : mataKuliahList) {
                dbHelper.executeUpdate(insertQuery, nim, mk.getKodeMK(), tahunAkademik, semesterAkademik, "admin");
            }

            dbHelper.commitTransaction();
            return true;

        } catch (SQLException e) {
            try {
                dbHelper.rollbackTransaction();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error updating enrollment: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mendapatkan statistik mahasiswa untuk admin dashboard
     * @return Map dengan statistik
     */
    public Map<String, Object> getMahasiswaStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try {
            // Total mahasiswa berdasarkan status
            String statusQuery = "SELECT status, COUNT(*) as jumlah FROM mahasiswa GROUP BY status";
            ResultSet rs = dbHelper.executeQuery(statusQuery);
            Map<String, Integer> statusStats = new HashMap<>();
            while (rs.next()) {
                statusStats.put(rs.getString("status"), rs.getInt("jumlah"));
            }
            stats.put("status_distribution", statusStats);

            // Total mahasiswa berdasarkan program studi
            String prodiQuery = "SELECT prodi, COUNT(*) as jumlah FROM mahasiswa GROUP BY prodi ORDER BY jumlah DESC";
            rs = dbHelper.executeQuery(prodiQuery);
            Map<String, Integer> prodiStats = new HashMap<>();
            while (rs.next()) {
                prodiStats.put(rs.getString("prodi"), rs.getInt("jumlah"));
            }
            stats.put("prodi_distribution", prodiStats);

            // Total mahasiswa berdasarkan semester
            String semesterQuery = "SELECT semester, COUNT(*) as jumlah FROM mahasiswa GROUP BY semester ORDER BY semester";
            rs = dbHelper.executeQuery(semesterQuery);
            Map<Integer, Integer> semesterStats = new HashMap<>();
            while (rs.next()) {
                semesterStats.put(rs.getInt("semester"), rs.getInt("jumlah"));
            }
            stats.put("semester_distribution", semesterStats);

        } catch (SQLException e) {
            System.err.println("Error getting mahasiswa statistics: " + e.getMessage());
        }

        return stats;
    }

    /**
     * Mengecek apakah NIM sudah ada
     * @param nim NIM yang akan dicek
     * @return true jika sudah ada, false jika belum
     */
    public boolean isNimExists(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM mahasiswa WHERE nim = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, nim)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking NIM existence: " + e.getMessage());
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
     * Mengecek apakah email sudah digunakan mahasiswa lain (untuk update)
     * @param email Email yang akan dicek
     * @param currentNim NIM mahasiswa saat ini
     * @return true jika sudah digunakan mahasiswa lain, false jika belum
     */
    public boolean isEmailExistsForUpdate(String email, String currentNim) {
        if (email == null || email.trim().isEmpty() || currentNim == null) {
            return false;
        }

        String query = """
            SELECT COUNT(*) FROM person p 
            JOIN mahasiswa m ON p.id = m.id_person 
            WHERE p.email = ? AND m.nim != ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, email, currentNim)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking email existence for update: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mendapatkan jumlah total mahasiswa
     * @return Jumlah mahasiswa
     */
    public int getTotalMahasiswa() {
        return dbHelper.getRecordCount("mahasiswa");
    }

    /**
     * Mendapatkan daftar program studi yang tersedia
     * @return List program studi
     */
    public List<String> getAvailableProdi() {
        List<String> prodiList = new ArrayList<>();

        String query = "SELECT DISTINCT prodi FROM mahasiswa ORDER BY prodi";

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                prodiList.add(rs.getString("prodi"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting available prodi: " + e.getMessage());
        }

        return prodiList;
    }
}