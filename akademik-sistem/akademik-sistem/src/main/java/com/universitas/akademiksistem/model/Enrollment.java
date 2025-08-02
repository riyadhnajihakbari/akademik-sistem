
// NEW Model: Enrollment.java
package com.universitas.akademiksistem.model;

import java.time.LocalDateTime;

/**
 * Model class untuk Enrollment - Mahasiswa mengambil mata kuliah
 * Admin yang menentukan mata kuliah mana yang diambil mahasiswa
 */
public class Enrollment {
    private int idEnrollment;
    private String nim;
    private String kodeMk;
    private String tahunAkademik;
    private String semesterAkademik;
    private String status;
    private LocalDateTime tanggalDaftar;
    private String createdBy;

    // Additional fields for display
    private String namaMahasiswa;
    private String namaMataKuliah;
    private int sks;
    private double nilai;
    private String grade;

    // Constructor default
    public Enrollment() {
        this.tanggalDaftar = LocalDateTime.now();
        this.status = "aktif";
        this.createdBy = "admin";
    }

    // Constructor lengkap
    public Enrollment(String nim, String kodeMk, String tahunAkademik, String semesterAkademik) {
        this.nim = nim;
        this.kodeMk = kodeMk;
        this.tahunAkademik = tahunAkademik;
        this.semesterAkademik = semesterAkademik;
        this.status = "aktif";
        this.tanggalDaftar = LocalDateTime.now();
        this.createdBy = "admin";
    }

    // Getters dan Setters
    public int getIdEnrollment() {
        return idEnrollment;
    }

    public void setIdEnrollment(int idEnrollment) {
        this.idEnrollment = idEnrollment;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getTahunAkademik() {
        return tahunAkademik;
    }

    public void setTahunAkademik(String tahunAkademik) {
        this.tahunAkademik = tahunAkademik;
    }

    public String getSemesterAkademik() {
        return semesterAkademik;
    }

    public void setSemesterAkademik(String semesterAkademik) {
        this.semesterAkademik = semesterAkademik;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(LocalDateTime tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    // Display fields
    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

    public String getNamaMataKuliah() {
        return namaMataKuliah;
    }

    public void setNamaMataKuliah(String namaMataKuliah) {
        this.namaMataKuliah = namaMataKuliah;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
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

    // Method untuk validasi
    public boolean isValid() {
        return nim != null && !nim.trim().isEmpty() &&
                kodeMk != null && !kodeMk.trim().isEmpty() &&
                tahunAkademik != null && !tahunAkademik.trim().isEmpty() &&
                semesterAkademik != null && !semesterAkademik.trim().isEmpty();
    }

    // Method untuk cek status aktif
    public boolean isActive() {
        return "aktif".equals(status);
    }

    // Method untuk mendapatkan periode akademik lengkap
    public String getPeriodeAkademik() {
        return tahunAkademik + " - " + semesterAkademik;
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "idEnrollment=" + idEnrollment +
                ", nim='" + nim + '\'' +
                ", kodeMk='" + kodeMk + '\'' +
                ", tahunAkademik='" + tahunAkademik + '\'' +
                ", semesterAkademik='" + semesterAkademik + '\'' +
                ", status='" + status + '\'' +
                ", tanggalDaftar=" + tanggalDaftar +
                ", createdBy='" + createdBy + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Enrollment that = (Enrollment) obj;
        return nim.equals(that.nim) && kodeMk.equals(that.kodeMk) &&
                tahunAkademik.equals(that.tahunAkademik) && semesterAkademik.equals(that.semesterAkademik);
    }

    @Override
    public int hashCode() {
        return (nim + kodeMk + tahunAkademik + semesterAkademik).hashCode();
    }
}