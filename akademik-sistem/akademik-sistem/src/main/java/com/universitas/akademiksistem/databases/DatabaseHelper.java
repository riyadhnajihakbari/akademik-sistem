package com.universitas.akademiksistem.database;

import java.sql.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.stream.Collectors;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * Database Helper class untuk menangani koneksi dan operasi database SQLite
 * UPDATED: Admin Dashboard Support dengan password management dan enrollment
 * REVISED: Menambahkan data default sesuai permintaan
 */
public class DatabaseHelper {
    private static final String DB_NAME = "akademik_sistem.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_NAME;
    private static DatabaseHelper instance;
    private Connection connection;

    // Private constructor untuk Singleton pattern
    private DatabaseHelper() {
        try {
            initializeDatabase();
            initializeAdminDashboard(); // Initialize admin dashboard features
            addDefaultData(); // ✅ TAMBAHKAN DATA DEFAULT
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Singleton pattern
    public static DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }

    // Inisialisasi database
    private void initializeDatabase() throws SQLException {
        connection = DriverManager.getConnection(DB_URL);

        // Enable foreign key constraints
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }

        // Create tables if not exists
        createTables();
    }

    // ✅ METHOD BARU: Menambahkan data default sesuai permintaan
    /**
     * Method untuk menambahkan data default sesuai permintaan
     * - 2 Dosen: Uce Indahyanti & Ika Ratna Indra Astutik
     * - 2 Mata Kuliah: Pemrograman Berbasis Web & Pemrograman Berbasis Objek
     * - 2 Mahasiswa: Riyadh Najih Akbari & Muhammad Rafif Nugraha
     */
    public void addDefaultData() {
        try {
            System.out.println("🔄 Adding default data...");

            // ===== MENAMBAH DATA DOSEN =====

            // Dosen 1: Uce Indahyanti, M.Kom
            executeUpdate("INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES (?, ?, ?, ?)",
                    10, "Uce Indahyanti, M.Kom", "informatika@umsida.ac.id", "Candi – Sidoarjo");
            executeUpdate("INSERT OR IGNORE INTO dosen (nip, jabatan, password, role, status, id_person) VALUES (?, ?, ?, ?, ?, ?)",
                    "0711057103", "Dosen Tetap", "dosen0711057103", "dosen", "aktif", 10);

            // Dosen 2: Ika Ratna Indra Astutik, S.Kom., MT
            executeUpdate("INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES (?, ?, ?, ?)",
                    11, "Ika Ratna Indra Astutik, S.Kom., MT", "iinformatika@umsida.ac.id", "Durungbedung RT.002/ RW. 001 Candi Sidoarjo");
            executeUpdate("INSERT OR IGNORE INTO dosen (nip, jabatan, password, role, status, id_person) VALUES (?, ?, ?, ?, ?, ?)",
                    "0731078202", "Dosen Tetap", "dosen0731078202", "dosen", "aktif", 11);

            // ===== MENAMBAH DATA MATA KULIAH =====

            // Mata Kuliah 1: Pemrograman Berbasis Web
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "WEB101", "Pemrograman Berbasis Web", 3, 5, "0711057103", "wajib",
                    "Mata kuliah yang mengajarkan pengembangan aplikasi web menggunakan HTML, CSS, JavaScript, dan framework modern");

            // Mata Kuliah 2: Pemrograman Berbasis Objek
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "OOP201", "Pemrograman Berbasis Objek", 3, 3, "0731078202", "wajib",
                    "Mata kuliah yang mengajarkan konsep OOP menggunakan Java, meliputi class, object, inheritance, polymorphism, dan encapsulation");

            // ===== MENAMBAH DATA MAHASISWA =====

            // Mahasiswa 1: Riyadh Najih Akbari
            executeUpdate("INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES (?, ?, ?, ?)",
                    12, "Riyadh Najih Akbari", "riyadh@gmail.com", "Alamat Default - Sidoarjo");
            executeUpdate("INSERT OR IGNORE INTO mahasiswa (nim, prodi, semester, password, role, status, id_person) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "231080200145", "IF", 1, "mhs231080200145", "mahasiswa", "aktif", 12);

            // Mahasiswa 2: Muhammad Rafif Nugraha
            executeUpdate("INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES (?, ?, ?, ?)",
                    13, "Muhammad Rafif Nugraha", "rafif@gmail.com", "Alamat Default - Sidoarjo");
            executeUpdate("INSERT OR IGNORE INTO mahasiswa (nim, prodi, semester, password, role, status, id_person) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "231080200111", "IF", 1, "mhs231080200111", "mahasiswa", "aktif", 13);

            // ===== MENAMBAH DATA ENROLLMENT =====

            // Enrollment untuk Riyadh Najih Akbari (231080200145)
            executeUpdate("INSERT OR IGNORE INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, status) VALUES (?, ?, ?, ?, ?)",
                    "231080200145", "IF101", "2023/2024", "ganjil", "lulus");
            executeUpdate("INSERT OR IGNORE INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, status) VALUES (?, ?, ?, ?, ?)",
                    "231080200145", "IF102", "2023/2024", "genap", "lulus");
            executeUpdate("INSERT OR IGNORE INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, status) VALUES (?, ?, ?, ?, ?)",
                    "231080200145", "OOP201", "2024/2025", "ganjil", "aktif");

            // Enrollment untuk Muhammad Rafif Nugraha (231080200111)
            executeUpdate("INSERT OR IGNORE INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, status) VALUES (?, ?, ?, ?, ?)",
                    "231080200111", "IF101", "2023/2024", "ganjil", "lulus");
            executeUpdate("INSERT OR IGNORE INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, status) VALUES (?, ?, ?, ?, ?)",
                    "231080200111", "IF102", "2023/2024", "genap", "lulus");
            executeUpdate("INSERT OR IGNORE INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, status) VALUES (?, ?, ?, ?, ?)",
                    "231080200111", "OOP201", "2024/2025", "ganjil", "aktif");

            // ===== MENAMBAH DATA NILAI CONTOH =====

            // Nilai untuk Riyadh Najih Akbari
            executeUpdate("INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES (?, ?, ?, ?)",
                    "231080200145", "IF101", 87.5, "A");
            executeUpdate("INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES (?, ?, ?, ?)",
                    "231080200145", "IF102", 82.0, "B");
            executeUpdate("INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES (?, ?, ?, ?)",
                    "231080200145", "OOP201", 90.0, "A");

            // Nilai untuk Muhammad Rafif Nugraha
            executeUpdate("INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES (?, ?, ?, ?)",
                    "231080200111", "IF101", 85.0, "A");
            executeUpdate("INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES (?, ?, ?, ?)",
                    "231080200111", "IF102", 78.5, "B");
            executeUpdate("INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES (?, ?, ?, ?)",
                    "231080200111", "OOP201", 88.0, "A");

            // ===== MENAMBAH MATA KULIAH TAMBAHAN =====

            // Mata kuliah semester 1
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "MTK101", "Matematika Diskrit", 3, 1, "0731078202", "wajib", "Mata kuliah matematika dasar untuk ilmu komputer");
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "ENG101", "Bahasa Inggris", 2, 1, null, "wajib", "Mata kuliah bahasa Inggris untuk keperluan akademik");

            // Mata kuliah semester 2
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "ALG201", "Algoritma dan Pemrograman", 4, 2, "0711057103", "wajib", "Mata kuliah dasar algoritma dan pemrograman");
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "DB201", "Sistem Basis Data", 3, 2, "0731078202", "wajib", "Pengantar sistem basis data dan SQL");

            // Mata kuliah semester 4
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "NET401", "Jaringan Komputer", 3, 4, "0711057103", "wajib", "Konsep dasar jaringan komputer dan protokol");
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "OS401", "Sistem Operasi", 3, 4, "0731078202", "wajib", "Pengantar sistem operasi dan manajemen resource");

            // Mata kuliah semester 6
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "AI601", "Kecerdasan Buatan", 3, 6, "0711057103", "pilihan", "Pengantar AI dan machine learning");
            executeUpdate("INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "MOB601", "Pemrograman Mobile", 3, 6, "0731078202", "pilihan", "Pengembangan aplikasi mobile Android dan iOS");

            System.out.println("✅ Default data added successfully!");
            System.out.println("📊 Summary:");
            System.out.println("   - 2 Dosen baru ditambahkan");
            System.out.println("   - 10 Mata kuliah baru ditambahkan");
            System.out.println("   - 2 Mahasiswa baru ditambahkan");
            System.out.println("   - Data enrollment dan nilai untuk testing");
            System.out.println();
            System.out.println("🔑 Login Information:");
            System.out.println("   Admin: admin / admin123");
            System.out.println("   Dosen: 0711057103 / dosen0711057103");
            System.out.println("   Dosen: 0731078202 / dosen0731078202");
            System.out.println("   Mahasiswa: 231080200145 / mhs231080200145");
            System.out.println("   Mahasiswa: 231080200111 / mhs231080200111");

        } catch (SQLException e) {
            System.err.println("❌ Error adding default data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ✅ METHOD BARU: Verifikasi data yang sudah ditambahkan
    /**
     * Method untuk memverifikasi data default yang sudah ditambahkan
     */
    public void verifyDefaultData() {
        try {
            System.out.println("🔍 Verifying default data...");

            // Verifikasi dosen
            try (ResultSet rs = executeQuery("SELECT COUNT(*) FROM dosen WHERE nip IN ('0711057103', '0731078202')")) {
                if (rs.next()) {
                    System.out.println("   ✅ Dosen: " + rs.getInt(1) + "/2 found");
                }
            }

            // Verifikasi mata kuliah
            try (ResultSet rs = executeQuery("SELECT COUNT(*) FROM matakuliah WHERE kode_mk IN ('WEB101', 'OOP201')")) {
                if (rs.next()) {
                    System.out.println("   ✅ Mata Kuliah: " + rs.getInt(1) + "/2 found");
                }
            }

            // Verifikasi mahasiswa
            try (ResultSet rs = executeQuery("SELECT COUNT(*) FROM mahasiswa WHERE nim IN ('231080200145', '231080200111')")) {
                if (rs.next()) {
                    System.out.println("   ✅ Mahasiswa: " + rs.getInt(1) + "/2 found");
                }
            }

            // Verifikasi enrollment
            try (ResultSet rs = executeQuery("SELECT COUNT(*) FROM enrollment WHERE nim IN ('231080200145', '231080200111')")) {
                if (rs.next()) {
                    System.out.println("   ✅ Enrollment: " + rs.getInt(1) + " records found");
                }
            }

            // Verifikasi nilai
            try (ResultSet rs = executeQuery("SELECT COUNT(*) FROM nilai WHERE nim IN ('231080200145', '231080200111')")) {
                if (rs.next()) {
                    System.out.println("   ✅ Nilai: " + rs.getInt(1) + " records found");
                }
            }

            System.out.println("✅ Data verification completed!");

        } catch (SQLException e) {
            System.err.println("❌ Error verifying default data: " + e.getMessage());
        }
    }

    // Membuat tabel-tabel dari file SQL dengan auto-fix
    private void createTables() {
        try {
            String sqlScript = readSQLFile("/database/init.sql");
            if (sqlScript != null) {
                // Split script menjadi statement-statement individual
                String[] statements = sqlScript.split(";");

                try (Statement stmt = connection.createStatement()) {
                    for (String statement : statements) {
                        statement = statement.trim();
                        if (!statement.isEmpty()) {
                            try {
                                stmt.execute(statement);
                            } catch (SQLException e) {
                                // Log error but continue with other statements
                                System.err.println("Error executing statement: " + statement);
                                System.err.println("Error: " + e.getMessage());
                            }
                        }
                    }
                }

                // AUTO-FIX: Check and fix matakuliah table if needed
                autoFixMatakuliahTable();

                System.out.println("Database tables created successfully!");
            } else {
                // If init.sql is not found, create basic tables manually
                createBasicTables();
            }
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Method untuk auto-fix tabel matakuliah
    private void autoFixMatakuliahTable() {
        try {
            // Check if matakuliah table exists
            if (!tableExists("matakuliah")) {
                System.out.println("Creating matakuliah table...");
                createMatakuliahTable();
                return;
            }

            // Check if semester column exists
            boolean hasSemester = false;
            try (ResultSet rs = executeQuery("PRAGMA table_info(matakuliah)")) {
                while (rs.next()) {
                    if ("semester".equals(rs.getString("name"))) {
                        hasSemester = true;
                        break;
                    }
                }
            }

            // If no semester column, fix the table
            if (!hasSemester) {
                System.out.println("Fixing matakuliah table structure - adding semester column...");
                fixMatakuliahTableStructure();
            } else {
                System.out.println("Matakuliah table structure is correct.");
            }

        } catch (SQLException e) {
            System.err.println("Error in auto-fix matakuliah table: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Method untuk membuat tabel matakuliah dengan struktur yang benar
    private void createMatakuliahTable() throws SQLException {
        String createMatakuliahTable = """
            CREATE TABLE IF NOT EXISTS matakuliah (
                kode_mk TEXT PRIMARY KEY,
                nama_mk TEXT NOT NULL,
                sks INTEGER NOT NULL CHECK (sks > 0 AND sks <= 6),
                semester INTEGER NOT NULL CHECK (semester > 0 AND semester <= 8),
                dosen_nip TEXT,
                jenis TEXT DEFAULT 'wajib' CHECK (jenis IN ('wajib', 'pilihan')),
                deskripsi TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (dosen_nip) REFERENCES dosen(nip) ON DELETE SET NULL
            )
            """;
        executeUpdate(createMatakuliahTable);
        System.out.println("Matakuliah table created with correct structure.");
    }

    // Method untuk memperbaiki struktur tabel matakuliah yang sudah ada
    private void fixMatakuliahTableStructure() throws SQLException {
        try {
            beginTransaction();

            // Create new table with correct structure
            executeUpdate("""
                CREATE TABLE matakuliah_new (
                    kode_mk TEXT PRIMARY KEY,
                    nama_mk TEXT NOT NULL,
                    sks INTEGER NOT NULL CHECK (sks > 0 AND sks <= 6),
                    semester INTEGER NOT NULL DEFAULT 1 CHECK (semester > 0 AND semester <= 8),
                    dosen_nip TEXT,
                    jenis TEXT DEFAULT 'wajib' CHECK (jenis IN ('wajib', 'pilihan')),
                    deskripsi TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (dosen_nip) REFERENCES dosen(nip) ON DELETE SET NULL
                )
                """);

            // Copy existing data with default semester value
            executeUpdate("""
                INSERT INTO matakuliah_new (kode_mk, nama_mk, sks, semester, dosen_nip, created_at)
                SELECT kode_mk, nama_mk, sks, 
                       CASE 
                           WHEN kode_mk LIKE '%1%' THEN 1
                           WHEN kode_mk LIKE '%2%' THEN 2
                           WHEN kode_mk LIKE '%3%' THEN 3
                           WHEN kode_mk LIKE '%4%' THEN 4
                           WHEN kode_mk LIKE '%5%' THEN 5
                           WHEN kode_mk LIKE '%6%' THEN 6
                           WHEN kode_mk LIKE '%7%' THEN 7
                           WHEN kode_mk LIKE '%8%' THEN 8
                           ELSE 1
                       END as semester,
                       dosen_nip, 
                       COALESCE(created_at, CURRENT_TIMESTAMP)
                FROM matakuliah
                """);

            // Drop old table and rename new one
            executeUpdate("DROP TABLE matakuliah");
            executeUpdate("ALTER TABLE matakuliah_new RENAME TO matakuliah");

            // Recreate indexes
            executeUpdate("CREATE INDEX IF NOT EXISTS idx_matakuliah_kode ON matakuliah(kode_mk)");
            executeUpdate("CREATE INDEX IF NOT EXISTS idx_matakuliah_semester ON matakuliah(semester)");
            executeUpdate("CREATE INDEX IF NOT EXISTS idx_matakuliah_dosen ON matakuliah(dosen_nip)");

            commitTransaction();
            System.out.println("Matakuliah table structure fixed successfully!");

        } catch (SQLException e) {
            rollbackTransaction();
            throw new SQLException("Failed to fix matakuliah table structure: " + e.getMessage(), e);
        }
    }

    // Method untuk membuat tabel dasar jika init.sql tidak ditemukan
    private void createBasicTables() throws SQLException {
        System.out.println("Creating basic tables manually...");

        // Person table
        executeUpdate("""
            CREATE TABLE IF NOT EXISTS person (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                alamat TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """);

        // Admin table
        executeUpdate("""
            CREATE TABLE IF NOT EXISTS admin (
                id INTEGER PRIMARY KEY,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                role TEXT DEFAULT 'admin',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id) REFERENCES person(id) ON DELETE CASCADE
            )
            """);

        // Dosen table - WITH admin dashboard columns
        executeUpdate("""
            CREATE TABLE IF NOT EXISTS dosen (
                nip TEXT PRIMARY KEY,
                jabatan TEXT NOT NULL,
                password TEXT NOT NULL DEFAULT 'password123',
                role TEXT DEFAULT 'dosen',
                status TEXT DEFAULT 'aktif',
                id_person INTEGER NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id_person) REFERENCES person(id) ON DELETE CASCADE
            )
            """);

        // Mahasiswa table - WITH admin dashboard columns
        executeUpdate("""
            CREATE TABLE IF NOT EXISTS mahasiswa (
                nim TEXT PRIMARY KEY,
                prodi TEXT NOT NULL,
                semester INTEGER NOT NULL,
                password TEXT NOT NULL DEFAULT 'password123',
                role TEXT DEFAULT 'mahasiswa',
                status TEXT DEFAULT 'aktif',
                id_person INTEGER NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id_person) REFERENCES person(id) ON DELETE CASCADE
            )
            """);

        // Matakuliah table with correct structure
        createMatakuliahTable();

        // Nilai table
        executeUpdate("""
            CREATE TABLE IF NOT EXISTS nilai (
                id_nilai INTEGER PRIMARY KEY AUTOINCREMENT,
                nim TEXT NOT NULL,
                kode_mk TEXT NOT NULL,
                nilai REAL NOT NULL CHECK (nilai >= 0 AND nilai <= 100),
                grade TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (nim) REFERENCES mahasiswa(nim) ON DELETE CASCADE,
                FOREIGN KEY (kode_mk) REFERENCES matakuliah(kode_mk) ON DELETE CASCADE,
                UNIQUE(nim, kode_mk)
            )
            """);

        // Enrollment table for admin dashboard
        createEnrollmentTableIfNotExists();

        // Program studi table
        createProgramStudiTableIfNotExists();

        // Insert default admin
        insertDefaultData();

        System.out.println("Basic tables created successfully!");
    }

    // Method untuk insert data default
    private void insertDefaultData() throws SQLException {
        // Insert default admin
        executeUpdate("INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES (1, 'Super Admin', 'admin@universitas.com', 'Kampus Utama')");
        executeUpdate("INSERT OR IGNORE INTO admin (id, username, password, role) VALUES (1, 'admin', 'admin123', 'admin')");

        System.out.println("Default admin created: username=admin, password=admin123");
    }

    // Membaca file SQL dari resources
    private String readSQLFile(String fileName) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getClass().getResourceAsStream(fileName)))) {

            return reader.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            System.err.println("Error reading SQL file " + fileName + ": " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("SQL file " + fileName + " not found in resources");
            return null;
        }
    }

    // ========================================
    // ADMIN DASHBOARD METHODS
    // ========================================

    /**
     * Initialize admin dashboard saat aplikasi start
     */
    public void initializeAdminDashboard() {
        try {
            System.out.println("Initializing Admin Dashboard...");

            // Ensure required columns exist
            ensureAdminDashboardColumns();

            // Create enrollment table if needed
            createEnrollmentTableIfNotExists();

            // Create program studi table if needed
            createProgramStudiTableIfNotExists();

            // Create audit log table if needed
            createAuditLogTableIfNotExists();

            // Generate default passwords for existing users
            generateDefaultPasswords();

            System.out.println("Admin Dashboard initialized successfully!");

        } catch (Exception e) {
            System.err.println("Error initializing admin dashboard: " + e.getMessage());
            // Don't throw exception, just log the error
        }
    }

    /**
     * Ensure admin dashboard columns exist
     */
    public void ensureAdminDashboardColumns() {
        try {
            System.out.println("Ensuring admin dashboard columns exist...");

            // Check and add columns for mahasiswa table
            if (!columnExists("mahasiswa", "password")) {
                executeUpdate("ALTER TABLE mahasiswa ADD COLUMN password TEXT DEFAULT 'password123'");
                System.out.println("Added password column to mahasiswa table");
            }

            if (!columnExists("mahasiswa", "role")) {
                executeUpdate("ALTER TABLE mahasiswa ADD COLUMN role TEXT DEFAULT 'mahasiswa'");
                System.out.println("Added role column to mahasiswa table");
            }

            if (!columnExists("mahasiswa", "status")) {
                executeUpdate("ALTER TABLE mahasiswa ADD COLUMN status TEXT DEFAULT 'aktif'");
                System.out.println("Added status column to mahasiswa table");
            }

            // Check and add columns for dosen table
            if (!columnExists("dosen", "password")) {
                executeUpdate("ALTER TABLE dosen ADD COLUMN password TEXT DEFAULT 'password123'");
                System.out.println("Added password column to dosen table");
            }

            if (!columnExists("dosen", "role")) {
                executeUpdate("ALTER TABLE dosen ADD COLUMN role TEXT DEFAULT 'dosen'");
                System.out.println("Added role column to dosen table");
            }

            if (!columnExists("dosen", "status")) {
                executeUpdate("ALTER TABLE dosen ADD COLUMN status TEXT DEFAULT 'aktif'");
                System.out.println("Added status column to dosen table");
            }

            // Check and add columns for matakuliah table
            if (!columnExists("matakuliah", "jenis")) {
                executeUpdate("ALTER TABLE matakuliah ADD COLUMN jenis TEXT DEFAULT 'wajib'");
                System.out.println("Added jenis column to matakuliah table");
            }

            if (!columnExists("matakuliah", "deskripsi")) {
                executeUpdate("ALTER TABLE matakuliah ADD COLUMN deskripsi TEXT");
                System.out.println("Added deskripsi column to matakuliah table");
            }

            System.out.println("Admin dashboard columns ensured successfully!");

        } catch (SQLException e) {
            System.err.println("Error ensuring admin dashboard columns: " + e.getMessage());
            // Don't throw exception, just log the error
        }
    }

    /**
     * Check if column exists in table
     */
    public boolean columnExists(String tableName, String columnName) {
        try {
            String query = "PRAGMA table_info(" + tableName + ")";
            try (ResultSet rs = executeQuery(query)) {
                while (rs.next()) {
                    if (columnName.equals(rs.getString("name"))) {
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking column existence: " + e.getMessage());
        }
        return false;
    }

    /**
     * Create enrollment table if not exists
     */
    private void createEnrollmentTableIfNotExists() {
        try {
            if (!tableExists("enrollment")) {
                String createEnrollmentTable = """
                    CREATE TABLE enrollment (
                        id_enrollment INTEGER PRIMARY KEY AUTOINCREMENT,
                        nim TEXT NOT NULL,
                        kode_mk TEXT NOT NULL,
                        tahun_akademik TEXT NOT NULL DEFAULT '2024/2025',
                        semester_akademik TEXT NOT NULL DEFAULT 'ganjil',
                        status TEXT DEFAULT 'aktif',
                        tanggal_daftar TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        created_by TEXT DEFAULT 'admin',
                        FOREIGN KEY (nim) REFERENCES mahasiswa(nim) ON DELETE CASCADE,
                        FOREIGN KEY (kode_mk) REFERENCES matakuliah(kode_mk) ON DELETE CASCADE,
                        UNIQUE(nim, kode_mk, tahun_akademik, semester_akademik)
                    )
                    """;
                executeUpdate(createEnrollmentTable);

                // Create indexes
                executeUpdate("CREATE INDEX IF NOT EXISTS idx_enrollment_nim ON enrollment(nim)");
                executeUpdate("CREATE INDEX IF NOT EXISTS idx_enrollment_kode_mk ON enrollment(kode_mk)");

                System.out.println("Enrollment table created successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Error creating enrollment table: " + e.getMessage());
        }
    }

    /**
     * Create program studi table if not exists
     */
    private void createProgramStudiTableIfNotExists() {
        try {
            if (!tableExists("program_studi")) {
                String createProgramStudiTable = """
                    CREATE TABLE program_studi (
                        kode_prodi TEXT PRIMARY KEY,
                        nama_prodi TEXT NOT NULL,
                        fakultas TEXT NOT NULL,
                        akreditasi TEXT DEFAULT 'B',
                        jenjang TEXT DEFAULT 'S1',
                        status TEXT DEFAULT 'aktif',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """;
                executeUpdate(createProgramStudiTable);

                // Insert default data
                insertDefaultProgramStudi();

                System.out.println("Program Studi table created successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Error creating program studi table: " + e.getMessage());
        }
    }

    /**
     * Create audit log table if not exists
     */
    private void createAuditLogTableIfNotExists() {
        try {
            if (!tableExists("audit_log")) {
                String createAuditTable = """
                    CREATE TABLE audit_log (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        table_name TEXT NOT NULL,
                        record_id TEXT NOT NULL,
                        action TEXT NOT NULL,
                        old_values TEXT,
                        new_values TEXT,
                        changed_by TEXT DEFAULT 'admin',
                        changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """;
                executeUpdate(createAuditTable);
                System.out.println("Audit log table created.");
            }
        } catch (SQLException e) {
            System.err.println("Error creating audit log table: " + e.getMessage());
        }
    }

    /**
     * Insert default program studi data
     */
    private void insertDefaultProgramStudi() throws SQLException {
        String[] programStudi = {
                "('IF', 'Teknik Informatika', 'Fakultas Teknik', 'A', 'S1', 'aktif')",
                "('SI', 'Sistem Informasi', 'Fakultas Teknik', 'B', 'S1', 'aktif')",
                "('TI', 'Teknologi Informasi', 'Fakultas Teknik', 'B', 'S1', 'aktif')",
                "('MI', 'Manajemen Informatika', 'Fakultas Teknik', 'B', 'D3', 'aktif')",
                "('RPL', 'Rekayasa Perangkat Lunak', 'Fakultas Teknik', 'B', 'S1', 'aktif')",
                "('DKV', 'Desain Komunikasi Visual', 'Fakultas Seni', 'B', 'S1', 'aktif')"
        };

        for (String prodi : programStudi) {
            executeUpdate("INSERT OR IGNORE INTO program_studi (kode_prodi, nama_prodi, fakultas, akreditasi, jenjang, status) VALUES " + prodi);
        }
    }

    /**
     * Generate default passwords for existing users
     */
    private void generateDefaultPasswords() {
        try {
            // Update mahasiswa with default passwords
            executeUpdate("UPDATE mahasiswa SET password = 'mhs' || nim WHERE password IS NULL OR password = 'password123'");

            // Update dosen with default passwords
            executeUpdate("UPDATE dosen SET password = 'dosen' || nip WHERE password IS NULL OR password = 'password123'");

            System.out.println("Default passwords generated for users without passwords.");

        } catch (SQLException e) {
            System.err.println("Error generating default passwords: " + e.getMessage());
        }
    }

    /**
     * Log admin action for audit trail
     */
    public void logAdminAction(String action, String tableName, String recordId, String details) {
        try {
            // Ensure audit table exists
            createAuditLogTableIfNotExists();

            // Insert log entry
            String query = "INSERT INTO audit_log (table_name, record_id, action, new_values, changed_by) VALUES (?, ?, ?, ?, ?)";
            executeUpdate(query, tableName, recordId, action, details, "admin");

        } catch (SQLException e) {
            System.err.println("Error logging admin action: " + e.getMessage());
            // Don't throw exception, just log the error
        }
    }

    /**
     * Get all program studi data for dropdown
     */
    public List<String> getAllProgramStudi() {
        List<String> prodiList = new ArrayList<>();

        try {
            String query = "SELECT kode_prodi, nama_prodi FROM program_studi WHERE status = 'aktif' ORDER BY nama_prodi";
            try (ResultSet rs = executeQuery(query)) {
                while (rs.next()) {
                    String item = rs.getString("kode_prodi") + " - " + rs.getString("nama_prodi");
                    prodiList.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting program studi: " + e.getMessage());
        }

        return prodiList;
    }

    /**
     * Enrollment management methods
     */
    public boolean addEnrollment(String nim, String kodeMk, String tahunAkademik, String semesterAkademik) {
        try {
            String query = "INSERT INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik) VALUES (?, ?, ?, ?)";
            int result = executeUpdate(query, nim, kodeMk, tahunAkademik, semesterAkademik);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error adding enrollment: " + e.getMessage());
            return false;
        }
    }

    public boolean removeEnrollment(String nim, String kodeMk) {
        try {
            String query = "DELETE FROM enrollment WHERE nim = ? AND kode_mk = ?";
            int result = executeUpdate(query, nim, kodeMk);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error removing enrollment: " + e.getMessage());
            return false;
        }
    }

    public List<String> getEnrolledMataKuliah(String nim) {
        List<String> mataKuliahList = new ArrayList<>();

        try {
            String query = """
                SELECT mk.kode_mk, mk.nama_mk, mk.sks 
                FROM enrollment e
                JOIN matakuliah mk ON e.kode_mk = mk.kode_mk
                WHERE e.nim = ? AND e.status = 'aktif'
                ORDER BY mk.kode_mk
                """;

            try (ResultSet rs = executeQuery(query, nim)) {
                while (rs.next()) {
                    String item = rs.getString("kode_mk") + " - " + rs.getString("nama_mk") + " (" + rs.getInt("sks") + " SKS)";
                    mataKuliahList.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrolled mata kuliah: " + e.getMessage());
        }

        return mataKuliahList;
    }

    /**
     * Mata kuliah assignment methods
     */
    public boolean updateMataKuliahDosen(String kodeMk, String dosenNip) {
        try {
            String query = "UPDATE matakuliah SET dosen_nip = ? WHERE kode_mk = ?";
            int result = executeUpdate(query, dosenNip, kodeMk);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating mata kuliah dosen: " + e.getMessage());
            return false;
        }
    }

    public boolean removeMataKuliahFromDosen(String kodeMk) {
        try {
            String query = "UPDATE matakuliah SET dosen_nip = NULL WHERE kode_mk = ?";
            int result = executeUpdate(query, kodeMk);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error removing mata kuliah from dosen: " + e.getMessage());
            return false;
        }
    }

    /**
     * Password management methods
     */
    public boolean resetMahasiswaPassword(String nim, String newPassword) {
        try {
            String query = "UPDATE mahasiswa SET password = ? WHERE nim = ?";
            int result = executeUpdate(query, newPassword, nim);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error resetting mahasiswa password: " + e.getMessage());
            return false;
        }
    }

    public boolean resetDosenPassword(String nip, String newPassword) {
        try {
            String query = "UPDATE dosen SET password = ? WHERE nip = ?";
            int result = executeUpdate(query, newPassword, nip);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error resetting dosen password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Login validation methods
     */
    public boolean validateMahasiswaLogin(String nim, String password) {
        try {
            String query = "SELECT COUNT(*) FROM mahasiswa WHERE nim = ? AND password = ? AND status = 'aktif'";
            try (ResultSet rs = executeQuery(query, nim, password)) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating mahasiswa login: " + e.getMessage());
        }
        return false;
    }

    public boolean validateDosenLogin(String nip, String password) {
        try {
            String query = "SELECT COUNT(*) FROM dosen WHERE nip = ? AND password = ? AND status = 'aktif'";
            try (ResultSet rs = executeQuery(query, nip, password)) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating dosen login: " + e.getMessage());
        }
        return false;
    }

    /**
     * Admin dashboard statistics
     */
    public Map<String, Integer> getAdminDashboardStats() {
        Map<String, Integer> stats = new HashMap<>();

        try {
            // Total mahasiswa aktif
            String queryMhs = "SELECT COUNT(*) FROM mahasiswa WHERE status = 'aktif'";
            try (ResultSet rs = executeQuery(queryMhs)) {
                if (rs.next()) {
                    stats.put("total_mahasiswa_aktif", rs.getInt(1));
                }
            }

            // Total dosen aktif
            String queryDosen = "SELECT COUNT(*) FROM dosen WHERE status = 'aktif'";
            try (ResultSet rs = executeQuery(queryDosen)) {
                if (rs.next()) {
                    stats.put("total_dosen_aktif", rs.getInt(1));
                }
            }

            // Total mata kuliah
            String queryMK = "SELECT COUNT(*) FROM matakuliah";
            try (ResultSet rs = executeQuery(queryMK)) {
                if (rs.next()) {
                    stats.put("total_mata_kuliah", rs.getInt(1));
                }
            }

            // Total enrollment aktif
            String queryEnroll = "SELECT COUNT(*) FROM enrollment WHERE status = 'aktif'";
            try (ResultSet rs = executeQuery(queryEnroll)) {
                if (rs.next()) {
                    stats.put("total_enrollment_aktif", rs.getInt(1));
                }
            }

            // Mata kuliah tanpa dosen
            String queryMKNoDosen = "SELECT COUNT(*) FROM matakuliah WHERE dosen_nip IS NULL";
            try (ResultSet rs = executeQuery(queryMKNoDosen)) {
                if (rs.next()) {
                    stats.put("mata_kuliah_tanpa_dosen", rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting admin dashboard stats: " + e.getMessage());
        }

        return stats;
    }

    // ========================================
    // CORE DATABASE METHODS (UNCHANGED)
    // ========================================

    // Mendapatkan koneksi database
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
                // Enable foreign key constraints
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("PRAGMA foreign_keys = ON;");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting connection: " + e.getMessage());
        }
        return connection;
    }

    // Menutup koneksi database
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    // Method untuk menjalankan query SELECT
    public ResultSet executeQuery(String query, Object... parameters) throws SQLException {
        PreparedStatement pstmt = getConnection().prepareStatement(query);

        // Set parameters jika ada
        for (int i = 0; i < parameters.length; i++) {
            pstmt.setObject(i + 1, parameters[i]);
        }

        return pstmt.executeQuery();
    }

    // Method untuk menjalankan query INSERT, UPDATE, DELETE
    public int executeUpdate(String query, Object... parameters) throws SQLException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(query)) {

            // Set parameters jika ada
            for (int i = 0; i < parameters.length; i++) {
                pstmt.setObject(i + 1, parameters[i]);
            }

            return pstmt.executeUpdate();
        }
    }

    // Method untuk menjalankan query INSERT dengan generated key - FIXED untuk SQLite
    public int executeInsert(String query, Object... parameters) throws SQLException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(query)) {

            // Set parameters jika ada
            for (int i = 0; i < parameters.length; i++) {
                pstmt.setObject(i + 1, parameters[i]);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Gunakan last_insert_rowid() untuk SQLite
                try (PreparedStatement lastIdStmt = getConnection().prepareStatement("SELECT last_insert_rowid()")) {
                    try (ResultSet rs = lastIdStmt.executeQuery()) {
                        if (rs.next()) {
                            return rs.getInt(1);
                        }
                    }
                }
            }

            return -1;
        }
    }

    // Method untuk memulai transaksi
    public void beginTransaction() throws SQLException {
        getConnection().setAutoCommit(false);
    }

    // Method untuk commit transaksi
    public void commitTransaction() throws SQLException {
        getConnection().commit();
        getConnection().setAutoCommit(true);
    }

    // Method untuk rollback transaksi
    public void rollbackTransaction() throws SQLException {
        getConnection().rollback();
        getConnection().setAutoCommit(true);
    }

    // Method untuk mengecek apakah tabel ada
    public boolean tableExists(String tableName) {
        try {
            DatabaseMetaData md = getConnection().getMetaData();
            try (ResultSet rs = md.getTables(null, null, tableName, null)) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error checking table existence: " + e.getMessage());
            return false;
        }
    }

    // Method untuk mendapatkan jumlah record dalam tabel
    public int getRecordCount(String tableName) {
        try {
            String query = "SELECT COUNT(*) FROM " + tableName;
            try (ResultSet rs = executeQuery(query)) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting record count for " + tableName + ": " + e.getMessage());
        }
        return 0;
    }

    // Method untuk testing koneksi
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                // Test with a simple query
                try (ResultSet rs = executeQuery("SELECT 1")) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
        }
        return false;
    }

    // Method untuk debugging - print table structure
    public void printTableInfo(String tableName) {
        try {
            System.out.println("\n=== Table Info for: " + tableName + " ===");
            try (ResultSet rs = executeQuery("PRAGMA table_info(" + tableName + ")")) {
                System.out.println("Columns:");
                while (rs.next()) {
                    System.out.printf("  - %s (%s) %s %s%n",
                            rs.getString("name"),
                            rs.getString("type"),
                            rs.getInt("notnull") == 1 ? "NOT NULL" : "NULL",
                            rs.getInt("pk") == 1 ? "PRIMARY KEY" : "");
                }
            }

            // Show record count
            int count = getRecordCount(tableName);
            System.out.println("Record count: " + count);

        } catch (SQLException e) {
            System.err.println("Error getting table info: " + e.getMessage());
        }
    }

    // Method untuk cleanup resources
    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing ResultSet: " + e.getMessage());
            }
        }
    }

    // Method untuk cleanup resources
    public static void closeStatement(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing Statement: " + e.getMessage());
            }
        }
    }

    // Method untuk backup database
    public void backupDatabase(String backupPath) {
        try {
            String query = "VACUUM INTO '" + backupPath + "'";
            executeUpdate(query);
            System.out.println("Database backup created: " + backupPath);
        } catch (SQLException e) {
            System.err.println("Error creating backup: " + e.getMessage());
        }
    }

    // Method untuk mengecek integritas database
    public boolean checkIntegrity() {
        try {
            try (ResultSet rs = executeQuery("PRAGMA integrity_check")) {
                if (rs.next()) {
                    String result = rs.getString(1);
                    boolean isOk = "ok".equalsIgnoreCase(result);
                    System.out.println("Database integrity check: " + result);
                    return isOk;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking integrity: " + e.getMessage());
        }
        return false;
    }

    // Method untuk mendapatkan versi database
    public String getDatabaseVersion() {
        try {
            try (ResultSet rs = executeQuery("SELECT sqlite_version()")) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting database version: " + e.getMessage());
        }
        return "Unknown";
    }

    // Method untuk optimasi database
    public void optimizeDatabase() {
        try {
            executeUpdate("VACUUM");
            executeUpdate("ANALYZE");
            System.out.println("Database optimized successfully!");
        } catch (SQLException e) {
            System.err.println("Error optimizing database: " + e.getMessage());
        }
    }

    // Method untuk execute multiple queries dalam transaksi
    public boolean executeBatch(String... queries) {
        try {
            beginTransaction();

            for (String query : queries) {
                executeUpdate(query);
            }

            commitTransaction();
            return true;
        } catch (SQLException e) {
            try {
                rollbackTransaction();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error executing batch: " + e.getMessage());
            return false;
        }
    }

    // Method untuk clear all data dari tabel
    public void clearTable(String tableName) {
        try {
            String query = "DELETE FROM " + tableName;
            executeUpdate(query);
            System.out.println("Table " + tableName + " cleared successfully!");
        } catch (SQLException e) {
            System.err.println("Error clearing table: " + e.getMessage());
        }
    }

    // Method untuk reset auto increment
    public void resetAutoIncrement(String tableName) {
        try {
            String query = "DELETE FROM sqlite_sequence WHERE name = ?";
            executeUpdate(query, tableName);
            System.out.println("Auto increment reset for table: " + tableName);
        } catch (SQLException e) {
            System.err.println("Error resetting auto increment: " + e.getMessage());
        }
    }

    // Cleanup method
    public void cleanup() {
        closeConnection();
    }

    // Static cleanup method for shutdown hook
    public static void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (instance != null) {
                instance.cleanup();
            }
        }));
    }

    // Method untuk debugging - print all table structures
    public void debugPrintAllTables() {
        String[] tables = {"person", "admin", "dosen", "mahasiswa", "matakuliah", "nilai", "enrollment", "program_studi", "audit_log"};

        System.out.println("\n==================== DATABASE DEBUG INFO ====================");
        System.out.println("Database URL: " + DB_URL);
        System.out.println("SQLite Version: " + getDatabaseVersion());
        System.out.println("Connection Status: " + (testConnection() ? "OK" : "FAILED"));

        for (String table : tables) {
            if (tableExists(table)) {
                printTableInfo(table);
            } else {
                System.out.println("\n=== Table '" + table + "' DOES NOT EXIST ===");
            }
        }
        System.out.println("============================================================\n");
    }
}