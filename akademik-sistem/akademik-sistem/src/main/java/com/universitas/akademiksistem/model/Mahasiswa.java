// Updated Mahasiswa.java - Add password, status, role support
package com.universitas.akademiksistem.model;

/**
 * Model class untuk Mahasiswa yang extends dari Person
 * UPDATED: Support untuk admin dashboard - password, status, role
 */
public class Mahasiswa extends Person {
    private String nim;
    private String prodi;
    private int semester;
    private String password;
    private String role;
    private String status;
    private int idPerson;

    // Constructor default
    public Mahasiswa() {
        super();
        this.role = "mahasiswa";
        this.status = "aktif";
    }

    // Constructor lengkap
    public Mahasiswa(int id, String nama, String email, String alamat, String nim, String prodi,
                     int semester, String password, String status, int idPerson) {
        super(id, nama, email, alamat);
        this.nim = nim;
        this.prodi = prodi;
        this.semester = semester;
        this.password = password;
        this.role = "mahasiswa";
        this.status = status;
        this.idPerson = idPerson;
    }

    // Constructor tanpa id (untuk insert baru)
    public Mahasiswa(String nama, String email, String alamat, String nim, String prodi,
                     int semester, String password, String status, int idPerson) {
        super(nama, email, alamat);
        this.nim = nim;
        this.prodi = prodi;
        this.semester = semester;
        this.password = password;
        this.role = "mahasiswa";
        this.status = status;
        this.idPerson = idPerson;
    }

    // Constructor untuk tampilan simple
    public Mahasiswa(String nim, String nama, String prodi, int semester) {
        super();
        this.nim = nim;
        this.nama = nama;
        this.prodi = prodi;
        this.semester = semester;
        this.role = "mahasiswa";
        this.status = "aktif";
    }

    // Getters dan Setters
    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = prodi;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getIdPerson() {
        return idPerson;
    }

    public void setIdPerson(int idPerson) {
        this.idPerson = idPerson;
    }

    // Method untuk validasi data mahasiswa
    @Override
    public boolean isValid() {
        return super.isValid() &&
                nim != null && !nim.trim().isEmpty() &&
                prodi != null && !prodi.trim().isEmpty() &&
                password != null && !password.trim().isEmpty() &&
                semester > 0 && semester <= 14; // Maksimal 14 semester
    }

    // Method untuk validasi NIM
    public boolean isValidNim() {
        return nim != null && nim.trim().length() >= 6 && nim.trim().length() <= 15;
    }

    // Method untuk validasi semester
    public boolean isValidSemester() {
        return semester > 0 && semester <= 14;
    }

    // Method untuk validasi password
    public boolean isValidPassword() {
        return password != null && password.trim().length() >= 6;
    }

    // Method untuk mendapatkan status berdasarkan semester
    public String getAcademicStatus() {
        if (semester <= 2) return "Mahasiswa Baru";
        else if (semester <= 6) return "Mahasiswa Aktif";
        else if (semester <= 8) return "Mahasiswa Tingkat Akhir";
        else return "Mahasiswa Lama";
    }

    // Method untuk mendapatkan tahun angkatan berdasarkan NIM
    public String getTahunAngkatan() {
        if (nim != null && nim.length() >= 4) {
            return nim.substring(0, 4);
        }
        return "Unknown";
    }

    // Method untuk cek status aktif
    public boolean isActive() {
        return "aktif".equals(status);
    }

    // Method untuk login validation
    public boolean validateLogin(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    // Method untuk generate default password
    public static String generateDefaultPassword(String nim) {
        return "mhs" + nim;
    }

    @Override
    public String toString() {
        return "Mahasiswa{" +
                "id=" + id +
                ", nama='" + nama + '\'' +
                ", email='" + email + '\'' +
                ", alamat='" + alamat + '\'' +
                ", nim='" + nim + '\'' +
                ", prodi='" + prodi + '\'' +
                ", semester=" + semester +
                ", password='" + password + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                ", idPerson=" + idPerson +
                ", createdAt=" + createdAt +
                '}';
    }

    // Method untuk display di tabel
    public String toDisplayString() {
        return String.format("%-10s | %-25s | %-20s | Semester %d | %s",
                nim, nama, prodi, semester, status);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Mahasiswa mahasiswa = (Mahasiswa) obj;
        return nim.equals(mahasiswa.nim);
    }

    @Override
    public int hashCode() {
        return nim != null ? nim.hashCode() : 0;
    }
}