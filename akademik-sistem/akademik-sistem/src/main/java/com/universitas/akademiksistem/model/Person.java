package com.universitas.akademiksistem.model;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Base model class untuk Person
 */
public abstract class Person {
    protected int id;
    protected String nama;
    protected String email;
    protected String alamat;
    protected LocalDateTime createdAt;

    // Pattern untuk validasi email
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Constructor default
    public Person() {
        this.createdAt = LocalDateTime.now();
    }

    // Constructor dengan id
    public Person(int id, String nama, String email, String alamat) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.alamat = alamat;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor tanpa id
    public Person(String nama, String email, String alamat) {
        this.nama = nama;
        this.email = email;
        this.alamat = alamat;
        this.createdAt = LocalDateTime.now();
    }

    // Getters dan Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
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

    // Method untuk validasi data person
    public boolean isValid() {
        return nama != null && !nama.trim().isEmpty() &&
                email != null && !email.trim().isEmpty() && isValidEmail(email) &&
                alamat != null && !alamat.trim().isEmpty();
    }

    // Method untuk validasi email
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    // Method untuk validasi nama
    public boolean isValidNama() {
        return nama != null && nama.trim().length() >= 2 && nama.trim().length() <= 100;
    }

    // Method untuk formatting nama
    public String getFormattedNama() {
        if (nama == null) return "";

        String[] words = nama.toLowerCase().split("\\s+");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                formatted.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return formatted.toString().trim();
    }

    // Method untuk mendapatkan inisial
    public String getInitials() {
        if (nama == null || nama.trim().isEmpty()) return "";

        String[] words = nama.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                initials.append(Character.toUpperCase(word.charAt(0)));
            }
        }

        return initials.toString();
    }

    // Method untuk mendapatkan domain email
    public String getEmailDomain() {
        if (email == null || !email.contains("@")) return "";
        return email.substring(email.lastIndexOf("@") + 1);
    }

    @Override
    public String toString() {
        return "Person{" +
                "id=" + id +
                ", nama='" + nama + '\'' +
                ", email='" + email + '\'' +
                ", alamat='" + alamat + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Person person = (Person) obj;
        return id == person.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}