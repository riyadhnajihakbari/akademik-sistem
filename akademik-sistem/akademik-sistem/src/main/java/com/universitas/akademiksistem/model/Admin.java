package com.universitas.akademiksistem.model;

/**
 * Model class untuk Admin yang extends dari Person
 */
public class Admin extends Person {
    private String username;
    private String password;
    private String role;

    // Constructor default
    public Admin() {
        super();
        this.role = "admin";
    }

    // Constructor lengkap
    public Admin(int id, String nama, String email, String alamat, String username, String password, String role) {
        super(id, nama, email, alamat);
        this.username = username;
        this.password = password;
        this.role = role != null ? role : "admin";
    }

    // Constructor tanpa id (untuk insert baru)
    public Admin(String nama, String email, String alamat, String username, String password, String role) {
        super(nama, email, alamat);
        this.username = username;
        this.password = password;
        this.role = role != null ? role : "admin";
    }

    // Constructor untuk login
    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
        this.role = "admin";
    }

    // Getters dan Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    // Method untuk validasi login
    public boolean isValidLogin() {
        return username != null && !username.trim().isEmpty() &&
                password != null && !password.trim().isEmpty();
    }

    // Method untuk validasi data admin
    @Override
    public boolean isValid() {
        return super.isValid() &&
                username != null && !username.trim().isEmpty() &&
                password != null && !password.trim().isEmpty() &&
                role != null && !role.trim().isEmpty();
    }

    // Method untuk mengecek apakah password cocok
    public boolean checkPassword(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    // Method untuk mengecek apakah username cocok
    public boolean checkUsername(String inputUsername) {
        return this.username != null && this.username.equals(inputUsername);
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + id +
                ", nama='" + nama + '\'' +
                ", email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Admin admin = (Admin) obj;
        return id == admin.id && username.equals(admin.username);
    }

    @Override
    public int hashCode() {
        return username != null ? username.hashCode() : 0;
    }
}