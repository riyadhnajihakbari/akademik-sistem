package com.universitas.akademiksistem.model;

import java.time.LocalDateTime;

/**
 * Model class untuk Mata Kuliah
 */
public class MataKuliah {
    private String kodeMK;
    private String namaMK;
    private int sks;
    private int semester;
    private String dosenNip;
    private String dosenNama;
    private LocalDateTime createdAt;
    private int studentCount;
    private double nilai;
    private String grade;

    // Constructor default
    public MataKuliah() {
        this.createdAt = LocalDateTime.now();
    }

    // Constructor lengkap
    public MataKuliah(String kodeMK, String namaMK, int sks, int semester, String dosenNip) {
        this.kodeMK = kodeMK;
        this.namaMK = namaMK;
        this.sks = sks;
        this.semester = semester;
        this.dosenNip = dosenNip;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor dengan dosen nama
    public MataKuliah(String kodeMK, String namaMK, int sks, int semester, String dosenNip, String dosenNama) {
        this.kodeMK = kodeMK;
        this.namaMK = namaMK;
        this.sks = sks;
        this.semester = semester;
        this.dosenNip = dosenNip;
        this.dosenNama = dosenNama;
        this.createdAt = LocalDateTime.now();
    }

    // Getters dan Setters
    public String getKodeMK() {
        return kodeMK;
    }

    // Alias untuk backward compatibility
    public String getKodeMk() {
        return kodeMK;
    }

    public void setKodeMK(String kodeMK) {
        this.kodeMK = kodeMK;
    }

    // Alias untuk backward compatibility
    public void setKodeMk(String kodeMK) {
        this.kodeMK = kodeMK;
    }

    public String getNamaMK() {
        return namaMK;
    }

    // Alias untuk backward compatibility
    public String getNamaMk() {
        return namaMK;
    }

    public void setNamaMK(String namaMK) {
        this.namaMK = namaMK;
    }

    // Alias untuk backward compatibility
    public void setNamaMk(String namaMK) {
        this.namaMK = namaMK;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getDosenNip() {
        return dosenNip;
    }

    public void setDosenNip(String dosenNip) {
        this.dosenNip = dosenNip;
    }

    public String getDosenNama() {
        return dosenNama;
    }

    public void setDosenNama(String dosenNama) {
        this.dosenNama = dosenNama;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Helper method untuk parsing string timestamp
    public void setCreatedAtFromString(String createdAtStr) {
        if (createdAtStr != null && !createdAtStr.trim().isEmpty()) {
            try {
                // Handle different timestamp formats
                if (createdAtStr.contains("T")) {
                    this.createdAt = LocalDateTime.parse(createdAtStr);
                } else if (createdAtStr.contains(" ")) {
                    this.createdAt = LocalDateTime.parse(createdAtStr.replace(" ", "T"));
                } else {
                    this.createdAt = LocalDateTime.now();
                }
            } catch (Exception e) {
                this.createdAt = LocalDateTime.now();
            }
        } else {
            this.createdAt = LocalDateTime.now();
        }
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public double getNilai() {
        return nilai;
    }

    public void setNilai(double nilai) {
        this.nilai = nilai;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    // Method untuk validasi data mata kuliah
    public boolean isValid() {
        return kodeMK != null && !kodeMK.trim().isEmpty() &&
                namaMK != null && !namaMK.trim().isEmpty() &&
                sks > 0 && sks <= 6 &&
                semester > 0 && semester <= 8;
    }

    // Method untuk mendapatkan tingkat kesulitan berdasarkan semester
    public String getDifficultyLevel() {
        if (semester <= 2) return "Dasar";
        else if (semester <= 4) return "Menengah";
        else if (semester <= 6) return "Lanjut";
        else return "Tinggi";
    }

    // Method untuk mendapatkan kategori mata kuliah
    public String getCategory() {
        if (kodeMK == null) return "Unknown";

        String prefix = kodeMK.substring(0, 2).toUpperCase();
        switch (prefix) {
            case "IF":
                return "Teknik Informatika";
            case "SI":
                return "Sistem Informasi";
            case "TI":
                return "Teknologi Informasi";
            case "MM":
                return "Multimedia";
            case "RPL":
                return "Rekayasa Perangkat Lunak";
            default:
                return "Umum";
        }
    }

    // Alias untuk backward compatibility
    public String getKategori() {
        return getCategory();
    }

    // Method untuk mendapatkan total jam per minggu (estimasi berdasarkan SKS)
    public int getTotalJamPerMinggu() {
        return sks * 3; // Asumsi 1 SKS = 3 jam per minggu
    }

    // Method untuk mendapatkan bobot nilai berdasarkan SKS
    public double getWeightedScore() {
        return nilai * sks;
    }

    // Method untuk mengecek apakah mata kuliah wajib
    public boolean isMandatory() {
        return semester <= 6; // Assume first 6 semesters are mandatory
    }

    // Method untuk mendapatkan grade point
    public double getGradePoint() {
        if (grade == null) return 0.0;

        switch (grade.toUpperCase()) {
            case "A":
                return 4.0;
            case "B":
                return 3.0;
            case "C":
                return 2.0;
            case "D":
                return 1.0;
            case "E":
                return 0.0;
            default:
                return 0.0;
        }
    }

    // Method untuk mendapatkan status kelulusan
    public String getPassStatus() {
        if (nilai >= 60) return "LULUS";
        else if (nilai >= 40) return "REMEDIAL";
        else return "TIDAK LULUS";
    }

    // Method untuk format display
    public String toDisplayString() {
        return String.format("%-8s | %-30s | %d SKS | Semester %d | %s",
                kodeMK, namaMK, sks, semester, dosenNama != null ? dosenNama : "TBA");
    }

    // Method untuk display di ComboBox
    public String toComboString() {
        return kodeMK + " - " + namaMK;
    }

    // Method untuk export data
    public String toCsvString() {
        return String.format("%s,%s,%d,%d,%s,%s,%.2f,%s",
                kodeMK, namaMK, sks, semester, dosenNip, dosenNama, nilai, grade);
    }

    @Override
    public String toString() {
        return "MataKuliah{" +
                "kodeMK='" + kodeMK + '\'' +
                ", namaMK='" + namaMK + '\'' +
                ", sks=" + sks +
                ", semester=" + semester +
                ", dosenNip='" + dosenNip + '\'' +
                ", dosenNama='" + dosenNama + '\'' +
                ", studentCount=" + studentCount +
                ", nilai=" + nilai +
                ", grade='" + grade + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        MataKuliah that = (MataKuliah) obj;
        return kodeMK.equals(that.kodeMK);
    }

    @Override
    public int hashCode() {
        return kodeMK != null ? kodeMK.hashCode() : 0;
    }
}