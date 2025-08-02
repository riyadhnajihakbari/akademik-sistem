module com.universitas.akademiksistem {
    // Requires untuk akses ke SQL API
    requires java.sql;

    // Jika menggunakan JavaFX untuk UI
    requires javafx.controls;
    requires javafx.fxml;

    // Jika menggunakan desktop application
    requires java.desktop;

    // PENTING: Export package utama yang berisi MainApplication
    exports com.universitas.akademiksistem.view;

    // Exports package yang bisa diakses dari luar
    exports com.universitas.akademiksistem.controller;
    exports com.universitas.akademiksistem.model;
    exports com.universitas.akademiksistem.database;

    // Opens untuk reflection jika diperlukan (misalnya untuk FXML)
    opens com.universitas.akademiksistem to javafx.fxml;
    opens com.universitas.akademiksistem.controller to javafx.fxml;
    opens com.universitas.akademiksistem.model to javafx.fxml;
    opens com.universitas.akademiksistem.view to javafx.fxml;
}