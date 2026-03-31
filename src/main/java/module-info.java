module main.slinkv2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base;

    // DÒNG QUAN TRỌNG NHẤT:
    requires com.google.gson;

    opens controller to javafx.fxml;

    // Cho phép Gson có quyền đọc/ghi các class trong package model
    opens model to javafx.base, com.google.gson;

    exports main.slinkv2;
}