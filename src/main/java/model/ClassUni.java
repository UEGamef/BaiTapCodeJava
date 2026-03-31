package model;

import javafx.beans.property.*;

public class ClassUni {
    // Sử dụng các Property để hỗ trợ Data Binding
    private final StringProperty maLop = new SimpleStringProperty(this, "maLop");
    private final StringProperty tenLop = new SimpleStringProperty(this, "tenLop");
    private final StringProperty khoa = new SimpleStringProperty(this, "khoa"); // Ví dụ: CNTT, Kinh tế
    private final StringProperty nienKhoa = new SimpleStringProperty(this, "nienKhoa"); // Ví dụ: 2023-2027

    // Constructor mặc định
    public ClassUni() {}

    // Constructor đầy đủ tham số
    public ClassUni(String maLop, String tenLop, String khoa, String nienKhoa) {
        setMaLop(maLop);
        setTenLop(tenLop);
        setKhoa(khoa);
        setNienKhoa(nienKhoa);
    }

    // --- Mã Lớp ---
    public StringProperty maLopProperty() { return maLop; }
    public String getMaLop() { return maLop.get(); }
    public void setMaLop(String value) { maLop.set(value); }

    // --- Tên Lớp ---
    public StringProperty tenLopProperty() { return tenLop; }
    public String getTenLop() { return tenLop.get(); }
    public void setTenLop(String value) { tenLop.set(value); }

    // --- Khoa ---
    public StringProperty khoaProperty() { return khoa; }
    public String getKhoa() { return khoa.get(); }
    public void setKhoa(String value) { khoa.set(value); }

    // --- Niên Khóa ---
    public StringProperty nienKhoaProperty() { return nienKhoa; }
    public String getNienKhoa() { return nienKhoa.get(); }
    public void setNienKhoa(String value) { nienKhoa.set(value); }

    @Override
    public String toString() {
        return String.format("%s (%s)", getTenLop(), getMaLop());
    }
}
