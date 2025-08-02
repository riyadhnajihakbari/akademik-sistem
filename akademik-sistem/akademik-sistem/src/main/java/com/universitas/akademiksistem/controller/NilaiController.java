package com.universitas.akademiksistem.controller;

import com.universitas.akademiksistem.database.DatabaseHelper;
import com.universitas.akademiksistem.model.Nilai;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Controller untuk menangani CRUD operasi Nilai
 * FIXED: Updated query column names to match database structure
 */
public class NilaiController {
    private DatabaseHelper dbHelper;

    public NilaiController() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    /**
     * Mendapatkan semua data nilai
     * @return List nilai
     */
    public List<Nilai> getAllNilai() {
        List<Nilai> nilaiList = new ArrayList<>();

        // FIXED: Changed n.id to n.id_nilai, n.nim_mahasiswa to n.nim
        String query = """
            SELECT n.id_nilai, n.nim, n.kode_mk, n.nilai, n.grade, n.created_at,
                   p.nama as nama_mahasiswa, mk.nama_mk, mk.sks, mk.semester
            FROM nilai n
            JOIN mahasiswa m ON n.nim = m.nim
            JOIN person p ON m.id_person = p.id
            JOIN matakuliah mk ON n.kode_mk = mk.kode_mk
            ORDER BY n.nim, mk.semester, n.kode_mk
            """;

        try (ResultSet rs = dbHelper.executeQuery(query)) {
            while (rs.next()) {
                Nilai nilai = new Nilai();
                nilai.setId(rs.getInt("id_nilai")); // FIXED: Changed from "id"
                nilai.setNimMahasiswa(rs.getString("nim")); // FIXED: Changed from "nim_mahasiswa"
                nilai.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
                nilai.setKodeMk(rs.getString("kode_mk"));
                nilai.setNamaMatakuliah(rs.getString("nama_mk"));
                nilai.setNilai(rs.getDouble("nilai"));
                nilai.setGrade(rs.getString("grade"));
                nilai.setSks(rs.getInt("sks"));
                nilai.setSemester(rs.getInt("semester"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    nilai.setCreatedAtFromString(createdAtStr);
                }

                nilaiList.add(nilai);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all nilai: " + e.getMessage());
            e.printStackTrace();
        }

        return nilaiList;
    }

    /**
     * Mendapatkan nilai berdasarkan NIM mahasiswa
     * @param nimMahasiswa NIM mahasiswa
     * @return List nilai mahasiswa
     */
    public List<Nilai> getNilaiByMahasiswa(String nimMahasiswa) {
        List<Nilai> nilaiList = new ArrayList<>();

        if (nimMahasiswa == null || nimMahasiswa.trim().isEmpty()) {
            return nilaiList;
        }

        // FIXED: Changed n.id to n.id_nilai, n.nim_mahasiswa to n.nim
        String query = """
            SELECT n.id_nilai, n.nim, n.kode_mk, n.nilai, n.grade, n.created_at,
                   p.nama as nama_mahasiswa, mk.nama_mk, mk.sks, mk.semester
            FROM nilai n
            JOIN mahasiswa m ON n.nim = m.nim
            JOIN person p ON m.id_person = p.id
            JOIN matakuliah mk ON n.kode_mk = mk.kode_mk
            WHERE n.nim = ?
            ORDER BY mk.semester, n.kode_mk
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, nimMahasiswa)) {
            while (rs.next()) {
                Nilai nilai = new Nilai();
                nilai.setId(rs.getInt("id_nilai")); // FIXED: Changed from "id"
                nilai.setNimMahasiswa(rs.getString("nim")); // FIXED: Changed from "nim_mahasiswa"
                nilai.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
                nilai.setKodeMK(rs.getString("kode_mk"));
                nilai.setNamaMK(rs.getString("nama_mk"));
                nilai.setNilai(rs.getDouble("nilai"));
                nilai.setGrade(rs.getString("grade"));
                nilai.setSks(rs.getInt("sks"));
                nilai.setSemester(rs.getInt("semester"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    nilai.setCreatedAtFromString(createdAtStr);
                }

                nilaiList.add(nilai);
            }
        } catch (SQLException e) {
            System.err.println("Error getting nilai by mahasiswa: " + e.getMessage());
        }

        return nilaiList;
    }

    /**
     * Mendapatkan nilai berdasarkan mata kuliah
     * @param kodeMK Kode mata kuliah
     * @return List nilai mata kuliah
     */
    public List<Nilai> getNilaiByMataKuliah(String kodeMK) {
        List<Nilai> nilaiList = new ArrayList<>();

        if (kodeMK == null || kodeMK.trim().isEmpty()) {
            return nilaiList;
        }

        // FIXED: Changed n.id to n.id_nilai, n.nim_mahasiswa to n.nim
        String query = """
            SELECT n.id_nilai, n.nim, n.kode_mk, n.nilai, n.grade, n.created_at,
                   p.nama as nama_mahasiswa, mk.nama_mk, mk.sks, mk.semester
            FROM nilai n
            JOIN mahasiswa m ON n.nim = m.nim
            JOIN person p ON m.id_person = p.id
            JOIN matakuliah mk ON n.kode_mk = mk.kode_mk
            WHERE n.kode_mk = ?
            ORDER BY p.nama
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, kodeMK)) {
            while (rs.next()) {
                Nilai nilai = new Nilai();
                nilai.setId(rs.getInt("id_nilai")); // FIXED: Changed from "id"
                nilai.setNimMahasiswa(rs.getString("nim")); // FIXED: Changed from "nim_mahasiswa"
                nilai.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
                nilai.setKodeMK(rs.getString("kode_mk"));
                nilai.setNamaMK(rs.getString("nama_mk"));
                nilai.setNilai(rs.getDouble("nilai"));
                nilai.setGrade(rs.getString("grade"));
                nilai.setSks(rs.getInt("sks"));
                nilai.setSemester(rs.getInt("semester"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    nilai.setCreatedAtFromString(createdAtStr);
                }

                nilaiList.add(nilai);
            }
        } catch (SQLException e) {
            System.err.println("Error getting nilai by mata kuliah: " + e.getMessage());
        }

        return nilaiList;
    }

    /**
     * Mendapatkan nilai spesifik berdasarkan NIM dan kode MK
     * @param nimMahasiswa NIM mahasiswa
     * @param kodeMK Kode mata kuliah
     * @return Nilai object jika ditemukan, null jika tidak
     */
    public Nilai getNilai(String nimMahasiswa, String kodeMK) {
        if (nimMahasiswa == null || nimMahasiswa.trim().isEmpty() ||
                kodeMK == null || kodeMK.trim().isEmpty()) {
            return null;
        }

        // FIXED: Changed n.id to n.id_nilai, n.nim_mahasiswa to n.nim
        String query = """
            SELECT n.id_nilai, n.nim, n.kode_mk, n.nilai, n.grade, n.created_at,
                   p.nama as nama_mahasiswa, mk.nama_mk, mk.sks, mk.semester
            FROM nilai n
            JOIN mahasiswa m ON n.nim = m.nim
            JOIN person p ON m.id_person = p.id
            JOIN matakuliah mk ON n.kode_mk = mk.kode_mk
            WHERE n.nim = ? AND n.kode_mk = ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, nimMahasiswa, kodeMK)) {
            if (rs.next()) {
                Nilai nilai = new Nilai();
                nilai.setId(rs.getInt("id_nilai")); // FIXED: Changed from "id"
                nilai.setNimMahasiswa(rs.getString("nim")); // FIXED: Changed from "nim_mahasiswa"
                nilai.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
                nilai.setKodeMK(rs.getString("kode_mk"));
                nilai.setNamaMK(rs.getString("nama_mk"));
                nilai.setNilai(rs.getDouble("nilai"));
                nilai.setGrade(rs.getString("grade"));
                nilai.setSks(rs.getInt("sks"));
                nilai.setSemester(rs.getInt("semester"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    nilai.setCreatedAtFromString(createdAtStr);
                }

                return nilai;
            }
        } catch (SQLException e) {
            System.err.println("Error getting nilai: " + e.getMessage());
        }

        return null;
    }

    /**
     * Menambahkan nilai baru
     * @param nilai Nilai object yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean addNilai(Nilai nilai) {
        if (nilai == null || !nilai.isValid()) {
            return false;
        }

        // Cek apakah nilai sudah ada
        if (isNilaiExists(nilai.getNimMahasiswa(), nilai.getKodeMK())) {
            return false;
        }

        // Validasi mahasiswa dan mata kuliah
        if (!isMahasiswaExists(nilai.getNimMahasiswa()) || !isMataKuliahExists(nilai.getKodeMK())) {
            return false;
        }

        try {
            // FIXED: Changed nim_mahasiswa to nim
            String query = "INSERT INTO nilai (nim, kode_mk, nilai, grade) VALUES (?, ?, ?, ?)";
            int result = dbHelper.executeUpdate(query,
                    nilai.getNimMahasiswa(), nilai.getKodeMK(), nilai.getNilai(), nilai.getGrade());

            return result > 0;

        } catch (SQLException e) {
            System.err.println("Error adding nilai: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengupdate nilai
     * @param nilai Nilai object dengan data baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateNilai(Nilai nilai) {
        if (nilai == null || !nilai.isValid()) {
            return false;
        }

        // Cek apakah nilai ada
        Nilai existingNilai = getNilai(nilai.getNimMahasiswa(), nilai.getKodeMK());
        if (existingNilai == null) {
            return false;
        }

        try {
            // FIXED: Changed nim_mahasiswa to nim
            String query = "UPDATE nilai SET nilai = ?, grade = ? WHERE nim = ? AND kode_mk = ?";
            int result = dbHelper.executeUpdate(query,
                    nilai.getNilai(), nilai.getGrade(), nilai.getNimMahasiswa(), nilai.getKodeMK());

            return result > 0;

        } catch (SQLException e) {
            System.err.println("Error updating nilai: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus nilai
     * @param nimMahasiswa NIM mahasiswa
     * @param kodeMK Kode mata kuliah
     * @return true jika berhasil, false jika gagal
     */
    public boolean deleteNilai(String nimMahasiswa, String kodeMK) {
        if (nimMahasiswa == null || nimMahasiswa.trim().isEmpty() ||
                kodeMK == null || kodeMK.trim().isEmpty()) {
            return false;
        }

        // Cek apakah nilai ada
        Nilai nilai = getNilai(nimMahasiswa, kodeMK);
        if (nilai == null) {
            return false;
        }

        try {
            // FIXED: Changed nim_mahasiswa to nim
            String query = "DELETE FROM nilai WHERE nim = ? AND kode_mk = ?";
            int result = dbHelper.executeUpdate(query, nimMahasiswa, kodeMK);

            return result > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting nilai: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mencari nilai berdasarkan keyword
     * @param keyword Kata kunci pencarian
     * @return List nilai yang cocok
     */
    public List<Nilai> searchNilai(String keyword) {
        List<Nilai> nilaiList = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllNilai();
        }

        // FIXED: Changed n.id to n.id_nilai, n.nim_mahasiswa to n.nim
        String query = """
            SELECT n.id_nilai, n.nim, n.kode_mk, n.nilai, n.grade, n.created_at,
                   p.nama as nama_mahasiswa, mk.nama_mk, mk.sks, mk.semester
            FROM nilai n
            JOIN mahasiswa m ON n.nim = m.nim
            JOIN person p ON m.id_person = p.id
            JOIN matakuliah mk ON n.kode_mk = mk.kode_mk
            WHERE n.nim LIKE ? OR p.nama LIKE ? OR n.kode_mk LIKE ? OR mk.nama_mk LIKE ?
            ORDER BY n.nim, mk.semester, n.kode_mk
            """;

        String searchPattern = "%" + keyword + "%";

        try (ResultSet rs = dbHelper.executeQuery(query, searchPattern, searchPattern, searchPattern, searchPattern)) {
            while (rs.next()) {
                Nilai nilai = new Nilai();
                nilai.setId(rs.getInt("id_nilai")); // FIXED: Changed from "id"
                nilai.setNimMahasiswa(rs.getString("nim")); // FIXED: Changed from "nim_mahasiswa"
                nilai.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
                nilai.setKodeMK(rs.getString("kode_mk"));
                nilai.setNamaMK(rs.getString("nama_mk"));
                nilai.setNilai(rs.getDouble("nilai"));
                nilai.setGrade(rs.getString("grade"));
                nilai.setSks(rs.getInt("sks"));
                nilai.setSemester(rs.getInt("semester"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    nilai.setCreatedAtFromString(createdAtStr);
                }

                nilaiList.add(nilai);
            }
        } catch (SQLException e) {
            System.err.println("Error searching nilai: " + e.getMessage());
        }

        return nilaiList;
    }

    /**
     * Menghitung IPK mahasiswa
     * @param nimMahasiswa NIM mahasiswa
     * @return IPK mahasiswa
     */
    public double calculateIPK(String nimMahasiswa) {
        if (nimMahasiswa == null || nimMahasiswa.trim().isEmpty()) {
            return 0.0;
        }

        try {
            // FIXED: Changed n.nim_mahasiswa to n.nim
            String query = """
                SELECT SUM(mk.sks * n.nilai) as total_nilai_sks,
                       SUM(mk.sks) as total_sks
                FROM nilai n
                JOIN matakuliah mk ON n.kode_mk = mk.kode_mk
                WHERE n.nim = ?
                """;

            ResultSet rs = dbHelper.executeQuery(query, nimMahasiswa);

            if (rs.next()) {
                double totalNilaiSks = rs.getDouble("total_nilai_sks");
                int totalSks = rs.getInt("total_sks");

                if (totalSks > 0) {
                    return totalNilaiSks / totalSks;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calculating IPK: " + e.getMessage());
        }

        return 0.0;
    }

    /**
     * Mendapatkan statistik nilai
     * @return Map dengan statistik
     */
    public Map<String, Object> getStatistikNilai() {
        Map<String, Object> statistik = new HashMap<>();

        try {
            // Total nilai
            String totalQuery = "SELECT COUNT(*) as total FROM nilai";
            ResultSet rs = dbHelper.executeQuery(totalQuery);
            if (rs.next()) {
                statistik.put("total_nilai", rs.getInt("total"));
            }

            // Distribusi grade
            String gradeQuery = """
                SELECT grade, COUNT(*) as jumlah 
                FROM nilai 
                GROUP BY grade 
                ORDER BY grade
                """;
            rs = dbHelper.executeQuery(gradeQuery);
            Map<String, Integer> gradeDistribution = new HashMap<>();
            while (rs.next()) {
                gradeDistribution.put(rs.getString("grade"), rs.getInt("jumlah"));
            }
            statistik.put("grade_distribution", gradeDistribution);

            // Rata-rata nilai
            String avgQuery = "SELECT AVG(nilai) as rata_rata FROM nilai";
            rs = dbHelper.executeQuery(avgQuery);
            if (rs.next()) {
                statistik.put("rata_rata", rs.getDouble("rata_rata"));
            }

            // Nilai tertinggi dan terendah
            String minMaxQuery = "SELECT MAX(nilai) as tertinggi, MIN(nilai) as terendah FROM nilai";
            rs = dbHelper.executeQuery(minMaxQuery);
            if (rs.next()) {
                statistik.put("nilai_tertinggi", rs.getDouble("tertinggi"));
                statistik.put("nilai_terendah", rs.getDouble("terendah"));
            }

        } catch (SQLException e) {
            System.err.println("Error getting statistik nilai: " + e.getMessage());
        }

        return statistik;
    }

    /**
     * Mengecek apakah nilai sudah ada
     * @param nimMahasiswa NIM mahasiswa
     * @param kodeMK Kode mata kuliah
     * @return true jika sudah ada, false jika belum
     */
    public boolean isNilaiExists(String nimMahasiswa, String kodeMK) {
        if (nimMahasiswa == null || nimMahasiswa.trim().isEmpty() ||
                kodeMK == null || kodeMK.trim().isEmpty()) {
            return false;
        }

        // FIXED: Changed nim_mahasiswa to nim
        String query = "SELECT COUNT(*) FROM nilai WHERE nim = ? AND kode_mk = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, nimMahasiswa, kodeMK)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking nilai existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mengecek apakah mahasiswa ada
     * @param nimMahasiswa NIM mahasiswa
     * @return true jika ada, false jika tidak
     */
    private boolean isMahasiswaExists(String nimMahasiswa) {
        if (nimMahasiswa == null || nimMahasiswa.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM mahasiswa WHERE nim = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, nimMahasiswa)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking mahasiswa existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mengecek apakah mata kuliah ada
     * @param kodeMK Kode mata kuliah
     * @return true jika ada, false jika tidak
     */
    private boolean isMataKuliahExists(String kodeMK) {
        if (kodeMK == null || kodeMK.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM matakuliah WHERE kode_mk = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, kodeMK)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking mata kuliah existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Mendapatkan jumlah total nilai
     * @return Jumlah nilai
     */
    public int getTotalNilai() {
        return dbHelper.getRecordCount("nilai");
    }
}