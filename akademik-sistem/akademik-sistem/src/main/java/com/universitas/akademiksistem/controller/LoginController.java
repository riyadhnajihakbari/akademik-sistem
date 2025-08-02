package com.universitas.akademiksistem.controller;

import com.universitas.akademiksistem.database.DatabaseHelper;
import com.universitas.akademiksistem.model.Admin;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Controller untuk menangani login admin
 */
public class LoginController {
    private DatabaseHelper dbHelper;

    public LoginController() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    /**
     * Melakukan login admin
     * @param username Username admin
     * @param password Password admin
     * @return Admin object jika login berhasil, null jika gagal
     */
    public Admin login(String username, String password) {
        if (username == null || password == null ||
                username.trim().isEmpty() || password.trim().isEmpty()) {
            return null;
        }

        String query = """
            SELECT a.id, a.username, a.password, a.role, 
                   p.nama, p.email, p.alamat, p.created_at
            FROM admin a
            JOIN person p ON a.id = p.id
            WHERE a.username = ? AND a.password = ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, username, password)) {
            if (rs.next()) {
                Admin admin = new Admin();
                admin.setId(rs.getInt("id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
                admin.setRole(rs.getString("role"));
                admin.setNama(rs.getString("nama"));
                admin.setEmail(rs.getString("email"));
                admin.setAlamat(rs.getString("alamat"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    admin.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                return admin;
            }
        } catch (SQLException e) {
            System.err.println("Error during login: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Validasi username dan password
     * @param username Username untuk divalidasi
     * @param password Password untuk divalidasi
     * @return true jika valid, false jika tidak
     */
    public boolean validateCredentials(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        // Validasi panjang minimal
        if (username.trim().length() < 3 || password.trim().length() < 3) {
            return false;
        }

        // Validasi karakter yang tidak diizinkan
        if (username.contains("'") || username.contains("\"") ||
                password.contains("'") || password.contains("\"")) {
            return false;
        }

        return true;
    }

    /**
     * Mengecek apakah username sudah ada
     * @param username Username untuk dicek
     * @return true jika sudah ada, false jika belum
     */
    public boolean isUsernameExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        String query = "SELECT COUNT(*) FROM admin WHERE username = ?";

        try (ResultSet rs = dbHelper.executeQuery(query, username)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking username existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Menambahkan admin baru
     * @param admin Admin object yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean addAdmin(Admin admin) {
        if (admin == null || !admin.isValid()) {
            return false;
        }

        // Cek apakah username sudah ada
        if (isUsernameExists(admin.getUsername())) {
            return false;
        }

        try {
            dbHelper.beginTransaction();

            // Insert ke tabel person
            String personQuery = "INSERT INTO person (nama, email, alamat) VALUES (?, ?, ?)";
            int personId = dbHelper.executeInsert(personQuery,
                    admin.getNama(), admin.getEmail(), admin.getAlamat());

            if (personId > 0) {
                // Insert ke tabel admin
                String adminQuery = "INSERT INTO admin (id, username, password, role) VALUES (?, ?, ?, ?)";
                int result = dbHelper.executeUpdate(adminQuery,
                        personId, admin.getUsername(), admin.getPassword(), admin.getRole());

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
            System.err.println("Error adding admin: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengubah password admin
     * @param username Username admin
     * @param oldPassword Password lama
     * @param newPassword Password baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        if (username == null || oldPassword == null || newPassword == null ||
                username.trim().isEmpty() || oldPassword.trim().isEmpty() || newPassword.trim().isEmpty()) {
            return false;
        }

        // Validasi password baru
        if (newPassword.length() < 6) {
            return false;
        }

        // Cek apakah password lama benar
        Admin admin = login(username, oldPassword);
        if (admin == null) {
            return false;
        }

        // Update password
        String query = "UPDATE admin SET password = ? WHERE username = ?";

        try {
            int result = dbHelper.executeUpdate(query, newPassword, username);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error changing password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mendapatkan informasi admin berdasarkan username
     * @param username Username admin
     * @return Admin object jika ditemukan, null jika tidak
     */
    public Admin getAdminByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String query = """
            SELECT a.id, a.username, a.password, a.role, 
                   p.nama, p.email, p.alamat, p.created_at
            FROM admin a
            JOIN person p ON a.id = p.id
            WHERE a.username = ?
            """;

        try (ResultSet rs = dbHelper.executeQuery(query, username)) {
            if (rs.next()) {
                Admin admin = new Admin();
                admin.setId(rs.getInt("id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
                admin.setRole(rs.getString("role"));
                admin.setNama(rs.getString("nama"));
                admin.setEmail(rs.getString("email"));
                admin.setAlamat(rs.getString("alamat"));

                // Handle timestamp
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    admin.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
                }

                return admin;
            }
        } catch (SQLException e) {
            System.err.println("Error getting admin by username: " + e.getMessage());
        }

        return null;
    }

    /**
     * Logout admin (cleanup session jika diperlukan)
     * @param admin Admin yang akan logout
     */
    public void logout(Admin admin) {
        // Implementasi logout bisa ditambahkan di sini
        // Misalnya: cleanup session, log activity, dll
        System.out.println("Admin " + (admin != null ? admin.getUsername() : "Unknown") + " logged out");
    }

    /**
     * Validasi kekuatan password
     * @param password Password untuk divalidasi
     * @return rating 0-5 (0: sangat lemah, 5: sangat kuat)
     */
    public int validatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }

        int score = 0;

        // Minimal 6 karakter
        if (password.length() >= 6) score++;

        // Mengandung huruf kecil
        if (password.matches(".*[a-z].*")) score++;

        // Mengandung huruf besar
        if (password.matches(".*[A-Z].*")) score++;

        // Mengandung angka
        if (password.matches(".*\\d.*")) score++;

        // Mengandung karakter khusus
        if (password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) score++;

        return score;
    }
}