package com.universitas.akademiksistem.model;

import java.time.LocalDateTime;

/**
 * Model class untuk Nilai
 */
public class Nilai {
    private int id;
    private String nimMahasiswa;
    private String namaMahasiswa;
    private String kodeMK;
    private String namaMK;
    private double nilai;
    private String grade;
    private int sks;
    private int semester;
    private LocalDateTime createdAt;

    // Constructor default
    public Nilai() {
        this.createdAt = LocalDateTime.now();
    }

    // Constructor lengkap
    public Nilai(int id, String nimMahasiswa, String kodeMK, double nilai, String grade) {
        this.id = id;
        this.nimMahasiswa = nimMahasiswa;
        this.kodeMK = kodeMK;
        this.nilai = nilai;
        this.grade = grade;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor tanpa id (untuk insert baru)
    public Nilai(String nimMahasiswa, String kodeMK, double nilai, String grade) {
        this.nimMahasiswa = nimMahasiswa;
        this.kodeMK = kodeMK;
        this.nilai = nilai;
        this.grade = grade;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor dengan nama mahasiswa dan mata kuliah
    public Nilai(String nimMahasiswa, String namaMahasiswa, String kodeMK, String namaMK,
                 double nilai, String grade, int sks, int semester) {
        this.nimMahasiswa = nimMahasiswa;
        this.namaMahasiswa = namaMahasiswa;
        this.kodeMK = kodeMK;
        this.namaMK = namaMK;
        this.nilai = nilai;
        this.grade = grade;
        this.sks = sks;
        this.semester = semester;
        this.createdAt = LocalDateTime.now();
    }

    // Getters dan Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNimMahasiswa() {
        return nimMahasiswa;
    }

    // Alias untuk backward compatibility
    public String getNim() {
        return nimMahasiswa;
    }

    public void setNimMahasiswa(String nimMahasiswa) {
        this.nimMahasiswa = nimMahasiswa;
    }

    // Alias untuk backward compatibility
    public void setNim(String nimMahasiswa) {
        this.nimMahasiswa = nimMahasiswa;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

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

    // Alias untuk backward compatibility
    public String getNamaMatakuliah() {
        return namaMK;
    }

    public void setNamaMK(String namaMK) {
        this.namaMK = namaMK;
    }

    // Alias untuk backward compatibility
    public void setNamaMk(String namaMK) {
        this.namaMK = namaMK;
    }

    // Alias untuk backward compatibility
    public void setNamaMatakuliah(String namaMK) {
        this.namaMK = namaMK;
    }

    public double getNilai() {
        return nilai;
    }

    public void setNilai(double nilai) {
        this.nilai = nilai;
        this.grade = calculateGrade(nilai); // Auto-calculate grade
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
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

    // Method untuk validasi data nilai
    public boolean isValid() {
        return nimMahasiswa != null && !nimMahasiswa.trim().isEmpty() &&
                kodeMK != null && !kodeMK.trim().isEmpty() &&
                nilai >= 0 && nilai <= 100 &&
                grade != null && !grade.trim().isEmpty();
    }

    // Method untuk menghitung grade berdasarkan nilai
    public static String calculateGrade(double nilai) {
        if (nilai >= 85) return "A";
        else if (nilai >= 70) return "B";
        else if (nilai >= 60) return "C";
        else if (nilai >= 50) return "D";
        else return "E";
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

    // Method untuk mendapatkan weighted grade point (grade point * sks)
    public double getWeightedGradePoint() {
        return getGradePoint() * sks;
    }

    // Method untuk mendapatkan status kelulusan
    public String getPassStatus() {
        if (nilai >= 60) return "LULUS";
        else if (nilai >= 40) return "REMEDIAL";
        else return "TIDAK LULUS";
    }

    // Method untuk mengecek apakah nilai sudah diinput
    public boolean isGraded() {
        return nilai > 0;
    }

    // Method untuk mendapatkan kualifikasi nilai
    public String getQualification() {
        if (nilai >= 90) return "Sangat Baik";
        else if (nilai >= 80) return "Baik";
        else if (nilai >= 70) return "Cukup";
        else if (nilai >= 60) return "Kurang";
        else return "Sangat Kurang";
    }

    // Method untuk mendapatkan kategori prestasi
    public String getAchievementCategory() {
        if (nilai >= 85) return "Cum Laude";
        else if (nilai >= 75) return "Sangat Memuaskan";
        else if (nilai >= 65) return "Memuaskan";
        else if (nilai >= 55) return "Cukup";
        else return "Kurang";
    }

    // Method untuk format display
    public String toDisplayString() {
        return String.format("%-10s | %-8s | %.1f | %s | %s",
                nimMahasiswa, kodeMK, nilai, grade, getPassStatus());
    }

    // Method untuk display di tabel
    public String toTableString() {
        return String.format("%-25s | %-8s | %6.1f | %s",
                namaMahasiswa != null ? namaMahasiswa : nimMahasiswa,
                kodeMK, nilai, grade);
    }

    // Method untuk export data
    public String toCsvString() {
        return String.format("%s,%s,%s,%s,%.2f,%s,%d,%d",
                nimMahasiswa, namaMahasiswa, kodeMK, namaMK, nilai, grade, sks, semester);
    }

    // Method untuk transcript display
    public String toTranscriptString() {
        return String.format("%-8s %-30s %2d %6.1f %s",
                kodeMK, namaMK, sks, nilai, grade);
    }

    @Override
    public String toString() {
        return "Nilai{" +
                "id=" + id +
                ", nimMahasiswa='" + nimMahasiswa + '\'' +
                ", namaMahasiswa='" + namaMahasiswa + '\'' +
                ", kodeMK='" + kodeMK + '\'' +
                ", namaMK='" + namaMK + '\'' +
                ", nilai=" + nilai +
                ", grade='" + grade + '\'' +
                ", sks=" + sks +
                ", semester=" + semester +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Nilai nilai1 = (Nilai) obj;
        return nimMahasiswa.equals(nilai1.nimMahasiswa) && kodeMK.equals(nilai1.kodeMK);
    }

    @Override
    public int hashCode() {
        return (nimMahasiswa + kodeMK).hashCode();
    }
}