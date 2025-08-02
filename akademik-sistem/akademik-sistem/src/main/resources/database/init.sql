-- Database Schema untuk Sistem Akademik - FIXED VERSION
-- File: src/main/resources/database/init.sql

-- Tabel Person (superclass)
CREATE TABLE IF NOT EXISTS person (
                                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                                      nama TEXT NOT NULL,
                                      email TEXT UNIQUE NOT NULL,
                                      alamat TEXT,
                                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabel Admin (FK ke person)
CREATE TABLE IF NOT EXISTS admin (
                                     id INTEGER PRIMARY KEY,
                                     username TEXT UNIQUE NOT NULL,
                                     password TEXT NOT NULL,
                                     role TEXT DEFAULT 'admin',
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     FOREIGN KEY (id) REFERENCES person(id) ON DELETE CASCADE
    );

-- Tabel Mahasiswa (FK ke person)
CREATE TABLE IF NOT EXISTS mahasiswa (
                                         nim TEXT PRIMARY KEY,
                                         prodi TEXT NOT NULL,
                                         semester INTEGER NOT NULL,
                                         id_person INTEGER NOT NULL,
                                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                         FOREIGN KEY (id_person) REFERENCES person(id) ON DELETE CASCADE
    );

-- Tabel Dosen (FK ke person)
CREATE TABLE IF NOT EXISTS dosen (
                                     nip TEXT PRIMARY KEY,
                                     jabatan TEXT NOT NULL,
                                     id_person INTEGER NOT NULL,
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     FOREIGN KEY (id_person) REFERENCES person(id) ON DELETE CASCADE
    );

-- Tabel Mata Kuliah - FIXED: Tambah kolom semester dan dosen_nip nullable
CREATE TABLE IF NOT EXISTS matakuliah (
                                          kode_mk TEXT PRIMARY KEY,
                                          nama_mk TEXT NOT NULL,
                                          sks INTEGER NOT NULL CHECK (sks > 0 AND sks <= 6),
    semester INTEGER NOT NULL CHECK (semester > 0 AND semester <= 8),
    dosen_nip TEXT NULL,  -- Changed to NULL (optional)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dosen_nip) REFERENCES dosen(nip) ON DELETE SET NULL
    );

-- Tabel Nilai (FK ke mahasiswa dan matakuliah)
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
    );

-- Insert data admin default
INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES
(1, 'Super Admin', 'admin@universitas.com', 'Kampus Utama');

INSERT OR IGNORE INTO admin (id, username, password, role) VALUES
(1, 'admin', 'admin123', 'admin');

-- Insert data dosen contoh
INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES
(2, 'Dr. Budi Santoso', 'budi@universitas.com', 'Jl. Akademik No. 1'),
(3, 'Prof. Siti Nurhaliza', 'siti@universitas.com', 'Jl. Pendidikan No. 2'),
(4, 'Ahmad Fauzi', 'ahmad@student.com', 'Jl. Mahasiswa No. 1'),
(5, 'Sari Dewi', 'sari@student.com', 'Jl. Mahasiswa No. 2');

INSERT OR IGNORE INTO dosen (nip, jabatan, id_person) VALUES
('D001', 'Dosen Tetap', 2),
('D002', 'Profesor', 3);

-- Insert data mata kuliah contoh - FIXED: Tambah semester
INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip) VALUES
('IF101', 'Pemrograman Java', 3, 3, 'D001'),
('IF102', 'Basis Data', 3, 4, 'D001'),
('IF201', 'Algoritma dan Struktur Data', 4, 2, 'D002'),
('IF301', 'Rekayasa Perangkat Lunak', 3, 5, NULL);  -- Example with no dosen assigned yet

-- Insert data mahasiswa contoh
INSERT OR IGNORE INTO mahasiswa (nim, prodi, semester, id_person) VALUES
('2023001', 'Teknik Informatika', 3, 4),
('2023002', 'Sistem Informasi', 3, 5);

-- Insert data nilai contoh
INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES
('2023001', 'IF101', 85.5, 'A'),
('2023001', 'IF102', 78.0, 'B'),
('2023002', 'IF101', 90.0, 'A'),
('2023002', 'IF201', 82.5, 'B');

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_person_email ON person(email);
CREATE INDEX IF NOT EXISTS idx_admin_username ON admin(username);
CREATE INDEX IF NOT EXISTS idx_mahasiswa_nim ON mahasiswa(nim);
CREATE INDEX IF NOT EXISTS idx_mahasiswa_prodi ON mahasiswa(prodi);
CREATE INDEX IF NOT EXISTS idx_dosen_nip ON dosen(nip);
CREATE INDEX IF NOT EXISTS idx_matakuliah_kode ON matakuliah(kode_mk);
CREATE INDEX IF NOT EXISTS idx_matakuliah_semester ON matakuliah(semester);
CREATE INDEX IF NOT EXISTS idx_matakuliah_dosen ON matakuliah(dosen_nip);
CREATE INDEX IF NOT EXISTS idx_nilai_nim ON nilai(nim);
CREATE INDEX IF NOT EXISTS idx_nilai_kode_mk ON nilai(kode_mk);

-- Create views for common queries
CREATE VIEW IF NOT EXISTS v_matakuliah_detail AS
SELECT
    mk.kode_mk,
    mk.nama_mk,
    mk.sks,
    mk.semester,
    mk.dosen_nip,
    p.nama as dosen_nama,
    mk.created_at
FROM matakuliah mk
         LEFT JOIN dosen d ON mk.dosen_nip = d.nip
         LEFT JOIN person p ON d.id_person = p.id;

CREATE VIEW IF NOT EXISTS v_mahasiswa_detail AS
SELECT
    m.nim,
    p.nama,
    p.email,
    p.alamat,
    m.prodi,
    m.semester,
    m.created_at
FROM mahasiswa m
         JOIN person p ON m.id_person = p.id;

CREATE VIEW IF NOT EXISTS v_dosen_detail AS
SELECT
    d.nip,
    p.nama,
    p.email,
    p.alamat,
    d.jabatan,
    d.created_at
FROM dosen d
         JOIN person p ON d.id_person = p.id;
-- Database Schema untuk Sistem Akademik - ADMIN DASHBOARD VERSION
-- File: src/main/resources/database/init.sql

-- Tabel Person (superclass)
CREATE TABLE IF NOT EXISTS person (
                                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                                      nama TEXT NOT NULL,
                                      email TEXT UNIQUE NOT NULL,
                                      alamat TEXT,
                                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabel Admin (FK ke person)
CREATE TABLE IF NOT EXISTS admin (
                                     id INTEGER PRIMARY KEY,
                                     username TEXT UNIQUE NOT NULL,
                                     password TEXT NOT NULL,
                                     role TEXT DEFAULT 'admin',
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     FOREIGN KEY (id) REFERENCES person(id) ON DELETE CASCADE
    );

-- Tabel Mahasiswa (FK ke person) - UPDATED: Add password & role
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
    );

-- Tabel Dosen (FK ke person) - UPDATED: Add password & role
CREATE TABLE IF NOT EXISTS dosen (
                                     nip TEXT PRIMARY KEY,
                                     jabatan TEXT NOT NULL,
                                     password TEXT NOT NULL DEFAULT 'password123',
                                     role TEXT DEFAULT 'dosen',
                                     status TEXT DEFAULT 'aktif',
                                     id_person INTEGER NOT NULL,
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     FOREIGN KEY (id_person) REFERENCES person(id) ON DELETE CASCADE
    );

-- Tabel Mata Kuliah
CREATE TABLE IF NOT EXISTS matakuliah (
                                          kode_mk TEXT PRIMARY KEY,
                                          nama_mk TEXT NOT NULL,
                                          sks INTEGER NOT NULL CHECK (sks > 0 AND sks <= 6),
    semester INTEGER NOT NULL CHECK (semester > 0 AND semester <= 8),
    dosen_nip TEXT NULL,
    jenis TEXT DEFAULT 'wajib' CHECK (jenis IN ('wajib', 'pilihan')),
    prasyarat TEXT,
    deskripsi TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dosen_nip) REFERENCES dosen(nip) ON DELETE SET NULL
    );

-- Tabel Nilai (FK ke mahasiswa dan matakuliah)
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
    );

-- NEW TABLE: Enrollment - Mahasiswa mengambil mata kuliah (Admin yang menentukan)
CREATE TABLE IF NOT EXISTS enrollment (
                                          id_enrollment INTEGER PRIMARY KEY AUTOINCREMENT,
                                          nim TEXT NOT NULL,
                                          kode_mk TEXT NOT NULL,
                                          tahun_akademik TEXT NOT NULL,
                                          semester_akademik TEXT NOT NULL CHECK (semester_akademik IN ('ganjil', 'genap')),
    status TEXT DEFAULT 'aktif' CHECK (status IN ('aktif', 'mengulang', 'lulus', 'gagal')),
    tanggal_daftar TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by TEXT DEFAULT 'admin',
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim) ON DELETE CASCADE,
    FOREIGN KEY (kode_mk) REFERENCES matakuliah(kode_mk) ON DELETE CASCADE,
    UNIQUE(nim, kode_mk, tahun_akademik, semester_akademik)
    );

-- NEW TABLE: Program Studi - Master data untuk dropdown
CREATE TABLE IF NOT EXISTS program_studi (
                                             kode_prodi TEXT PRIMARY KEY,
                                             nama_prodi TEXT NOT NULL,
                                             fakultas TEXT NOT NULL,
                                             akreditasi TEXT DEFAULT 'B',
                                             jenjang TEXT DEFAULT 'S1',
                                             status TEXT DEFAULT 'aktif',
                                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert data admin default
INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES
(1, 'Super Admin', 'admin@universitas.com', 'Kampus Utama');

INSERT OR IGNORE INTO admin (id, username, password, role) VALUES
(1, 'admin', 'admin123', 'admin');

-- Insert master data Program Studi
INSERT OR IGNORE INTO program_studi (kode_prodi, nama_prodi, fakultas, jenjang) VALUES
('IF', 'Teknik Informatika', 'Fakultas Teknik', 'S1'),
('SI', 'Sistem Informasi', 'Fakultas Teknik', 'S1'),
('TI', 'Teknologi Informasi', 'Fakultas Teknik', 'S1'),
('MI', 'Manajemen Informatika', 'Fakultas Teknik', 'D3'),
('RPL', 'Rekayasa Perangkat Lunak', 'Fakultas Teknik', 'S1'),
('DKV', 'Desain Komunikasi Visual', 'Fakultas Seni', 'S1');

-- Insert data dosen contoh dengan password
INSERT OR IGNORE INTO person (id, nama, email, alamat) VALUES
(2, 'Dr. Budi Santoso', 'budi@universitas.com', 'Jl. Akademik No. 1'),
(3, 'Prof. Siti Nurhaliza', 'siti@universitas.com', 'Jl. Pendidikan No. 2'),
(4, 'Ahmad Fauzi', 'ahmad@student.com', 'Jl. Mahasiswa No. 1'),
(5, 'Sari Dewi', 'sari@student.com', 'Jl. Mahasiswa No. 2');

INSERT OR IGNORE INTO dosen (nip, jabatan, password, id_person) VALUES
('D001', 'Dosen Tetap', 'dosen123', 2),
('D002', 'Profesor', 'prof123', 3);

-- Insert data mata kuliah contoh
INSERT OR IGNORE INTO matakuliah (kode_mk, nama_mk, sks, semester, dosen_nip, jenis, deskripsi) VALUES
('IF101', 'Pemrograman Dasar', 3, 1, 'D001', 'wajib', 'Mata kuliah dasar pemrograman'),
('IF102', 'Basis Data', 3, 2, 'D001', 'wajib', 'Konsep dan implementasi basis data'),
('IF201', 'Algoritma dan Struktur Data', 4, 3, 'D002', 'wajib', 'Algoritma fundamental dan struktur data'),
('IF301', 'Rekayasa Perangkat Lunak', 3, 5, NULL, 'wajib', 'Metodologi pengembangan software'),
('IF401', 'Kecerdasan Buatan', 3, 7, 'D002', 'pilihan', 'Pengantar AI dan machine learning'),
('SI101', 'Pengantar Sistem Informasi', 3, 1, 'D001', 'wajib', 'Konsep dasar sistem informasi'),
('SI201', 'Analisis dan Perancangan Sistem', 4, 4, 'D002', 'wajib', 'Metodologi analisis sistem');

-- Insert data mahasiswa contoh dengan password
INSERT OR IGNORE INTO mahasiswa (nim, prodi, semester, password, id_person) VALUES
('2023001', 'IF', 3, 'mhs2023001', 4),
('2023002', 'SI', 3, 'mhs2023002', 5);

-- Insert data enrollment contoh - Admin menentukan mata kuliah yang diambil mahasiswa
INSERT OR IGNORE INTO enrollment (nim, kode_mk, tahun_akademik, semester_akademik, status) VALUES
('2023001', 'IF101', '2023/2024', 'ganjil', 'lulus'),
('2023001', 'IF102', '2023/2024', 'genap', 'lulus'),
('2023001', 'IF201', '2024/2025', 'ganjil', 'aktif'),
('2023002', 'SI101', '2023/2024', 'ganjil', 'lulus'),
('2023002', 'IF101', '2023/2024', 'ganjil', 'lulus'),
('2023002', 'SI201', '2024/2025', 'ganjil', 'aktif');

-- Insert data nilai contoh
INSERT OR IGNORE INTO nilai (nim, kode_mk, nilai, grade) VALUES
('2023001', 'IF101', 85.5, 'A'),
('2023001', 'IF102', 78.0, 'B'),
('2023002', 'SI101', 90.0, 'A'),
('2023002', 'IF101', 82.5, 'B');

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_person_email ON person(email);
CREATE INDEX IF NOT EXISTS idx_admin_username ON admin(username);
CREATE INDEX IF NOT EXISTS idx_mahasiswa_nim ON mahasiswa(nim);
CREATE INDEX IF NOT EXISTS idx_mahasiswa_prodi ON mahasiswa(prodi);
CREATE INDEX IF NOT EXISTS idx_mahasiswa_status ON mahasiswa(status);
CREATE INDEX IF NOT EXISTS idx_dosen_nip ON dosen(nip);
CREATE INDEX IF NOT EXISTS idx_dosen_status ON dosen(status);
CREATE INDEX IF NOT EXISTS idx_matakuliah_kode ON matakuliah(kode_mk);
CREATE INDEX IF NOT EXISTS idx_matakuliah_semester ON matakuliah(semester);
CREATE INDEX IF NOT EXISTS idx_matakuliah_jenis ON matakuliah(jenis);
CREATE INDEX IF NOT EXISTS idx_matakuliah_dosen ON matakuliah(dosen_nip);
CREATE INDEX IF NOT EXISTS idx_nilai_nim ON nilai(nim);
CREATE INDEX IF NOT EXISTS idx_nilai_kode_mk ON nilai(kode_mk);
CREATE INDEX IF NOT EXISTS idx_enrollment_nim ON enrollment(nim);
CREATE INDEX IF NOT EXISTS idx_enrollment_kode_mk ON enrollment(kode_mk);
CREATE INDEX IF NOT EXISTS idx_enrollment_status ON enrollment(status);
CREATE INDEX IF NOT EXISTS idx_program_studi_kode ON program_studi(kode_prodi);

-- Create views for common admin queries
CREATE VIEW IF NOT EXISTS v_mahasiswa_detail AS
SELECT
    m.nim,
    p.nama,
    p.email,
    p.alamat,
    m.prodi,
    ps.nama_prodi,
    m.semester,
    m.status,
    m.role,
    COUNT(e.kode_mk) as jumlah_mk_diambil,
    AVG(n.nilai) as ipk,
    m.created_at
FROM mahasiswa m
         JOIN person p ON m.id_person = p.id
         LEFT JOIN program_studi ps ON m.prodi = ps.kode_prodi
         LEFT JOIN enrollment e ON m.nim = e.nim
         LEFT JOIN nilai n ON m.nim = n.nim
GROUP BY m.nim, p.nama, p.email, p.alamat, m.prodi, ps.nama_prodi, m.semester, m.status, m.role, m.created_at;

CREATE VIEW IF NOT EXISTS v_dosen_detail AS
SELECT
    d.nip,
    p.nama,
    p.email,
    p.alamat,
    d.jabatan,
    d.status,
    d.role,
    COUNT(mk.kode_mk) as jumlah_mk_diampu,
    d.created_at
FROM dosen d
         JOIN person p ON d.id_person = p.id
         LEFT JOIN matakuliah mk ON d.nip = mk.dosen_nip
GROUP BY d.nip, p.nama, p.email, p.alamat, d.jabatan, d.status, d.role, d.created_at;

CREATE VIEW IF NOT EXISTS v_enrollment_detail AS
SELECT
    e.id_enrollment,
    e.nim,
    p.nama as nama_mahasiswa,
    m.prodi,
    e.kode_mk,
    mk.nama_mk,
    mk.sks,
    e.tahun_akademik,
    e.semester_akademik,
    e.status,
    n.nilai,
    n.grade,
    e.tanggal_daftar
FROM enrollment e
         JOIN mahasiswa m ON e.nim = m.nim
         JOIN person p ON m.id_person = p.id
         JOIN matakuliah mk ON e.kode_mk = mk.kode_mk
         LEFT JOIN nilai n ON e.nim = n.nim AND e.kode_mk = n.kode_mk;

-- Triggers untuk audit trail
CREATE TRIGGER IF NOT EXISTS audit_mahasiswa_update
    AFTER UPDATE ON mahasiswa
BEGIN
INSERT INTO audit_log (table_name, record_id, action, old_values, new_values, changed_by, changed_at)
VALUES ('mahasiswa', NEW.nim, 'UPDATE',
        json_object('prodi', OLD.prodi, 'semester', OLD.semester, 'status', OLD.status),
        json_object('prodi', NEW.prodi, 'semester', NEW.semester, 'status', NEW.status),
        'admin', datetime('now'));
END;

-- Create audit_log table if not exists
CREATE TABLE IF NOT EXISTS audit_log (
                                         id INTEGER PRIMARY KEY AUTOINCREMENT,
                                         table_name TEXT NOT NULL,
                                         record_id TEXT NOT NULL,
                                         action TEXT NOT NULL,
                                         old_values TEXT,
                                         new_values TEXT,
                                         changed_by TEXT DEFAULT 'admin',
                                         changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);