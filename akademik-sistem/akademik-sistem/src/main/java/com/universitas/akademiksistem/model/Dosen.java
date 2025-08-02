
// Updated Dosen.java - Add password, status, role support  
package com.universitas.akademiksistem.model;

/**
 * Model class untuk Dosen yang extends dari Person
 * UPDATED: Support untuk admin dashboard - password, status, role
 */
public class Dosen extends Person {
    private String nip;
    private String jabatan;
    private String password;
    private String role;
    private String status;
    private int idPerson;

    // Constructor default
    public Dosen() {
        super();
        this.role = "dosen";
        this.status = "aktif";
    }

    // Constructor lengkap
    public Dosen(int id, String nama, String email, String alamat, String nip, String jabatan,
                 String password, String status, int idPerson) {
        super(id, nama, email, alamat);
        this.nip = nip;
        this.jabatan = jabatan;
        this.password = password;
        this.role = "dosen";
        this.status = status;
        this.idPerson = idPerson;
    }

    // Constructor tanpa id (untuk insert baru)
    public Dosen(String nama, String email, String alamat, String nip, String jabatan,
                 String password, String status, int idPerson) {
        super(nama, email, alamat);
        this.nip = nip;
        this.jabatan = jabatan;
        this.password = password;
        this.role = "dosen";
        this.status = status;
        this.idPerson = idPerson;
    }

    // Constructor untuk tampilan simple
    public Dosen(String nip, String nama, String jabatan) {
        super();
        this.nip = nip;
        this.nama = nama;
        this.jabatan = jabatan;
        this.role = "dosen";
        this.status = "aktif";
    }

    // Getters dan Setters
    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public String getJabatan() {
        return jabatan;
    }

    public void setJabatan(String jabatan) {
        this.jabatan = jabatan;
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

    // Method untuk validasi data dosen
    @Override
    public boolean isValid() {
        return super.isValid() &&
                nip != null && !nip.trim().isEmpty() &&
                jabatan != null && !jabatan.trim().isEmpty() &&
                password != null && !password.trim().isEmpty();
    }

    // Method untuk validasi NIP
    public boolean isValidNip() {
        return nip != null && nip.trim().length() >= 3 && nip.trim().length() <= 20;
    }

    // Method untuk validasi password
    public boolean isValidPassword() {
        return password != null && password.trim().length() >= 6;
    }

    // Method untuk mendapatkan gelar berdasarkan jabatan
    public String getGelar() {
        if (jabatan == null) return "";

        switch (jabatan.toLowerCase()) {
            case "profesor":
                return "Prof.";
            case "doktor":
                return "Dr.";
            case "magister":
                return "M.";
            default:
                return "";
        }
    }

    // Method untuk mendapatkan nama lengkap dengan gelar
    public String getNamaLengkap() {
        String gelar = getGelar();
        if (!gelar.isEmpty()) {
            return gelar + " " + nama;
        }
        return nama;
    }

    // Method untuk mendapatkan level jabatan
    public int getLevelJabatan() {
        if (jabatan == null) return 0;

        switch (jabatan.toLowerCase()) {
            case "profesor":
                return 5;
            case "doktor":
            case "lektor kepala":
                return 4;
            case "lektor":
            case "magister":
                return 3;
            case "asisten ahli":
            case "dosen tetap":
                return 2;
            case "dosen kontrak":
                return 1;
            default:
                return 0;
        }
    }

    // Method untuk mengecek apakah dosen bisa mengajar mata kuliah tertentu
    public boolean canTeach(String mataKuliah) {
        // Logic bisa dikembangkan berdasarkan keahlian dosen
        return getLevelJabatan() >= 2; // Minimal dosen tetap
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
    public static String generateDefaultPassword(String nip) {
        return "dosen" + nip;
    }

    @Override
    public String toString() {
        return "Dosen{" +
                "id=" + id +
                ", nama='" + nama + '\'' +
                ", email='" + email + '\'' +
                ", alamat='" + alamat + '\'' +
                ", nip='" + nip + '\'' +
                ", jabatan='" + jabatan + '\'' +
                ", password='" + password + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                ", idPerson=" + idPerson +
                ", createdAt=" + createdAt +
                '}';
    }

    // Method untuk display di tabel
    public String toDisplayString() {
        return String.format("%-10s | %-25s | %-20s | %s | %s",
                nip, getNamaLengkap(), email, jabatan, status);
    }

    // Method untuk display di ComboBox
    public String toComboString() {
        return nip + " - " + getNamaLengkap();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Dosen dosen = (Dosen) obj;
        return nip.equals(dosen.nip);
    }

    @Override
    public int hashCode() {
        return nip != null ? nip.hashCode() : 0;
    }
}
