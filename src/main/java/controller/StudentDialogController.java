package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.ClassUni;
import model.Student;
import service.DataService;

public class StudentDialogController {
    @FXML private TextField txtMaSV, txtHo, txtTen, txtEmail, txtSDT, txtCCCD;
    @FXML private TextArea txtDiaChi;
    @FXML private ComboBox<String> cbGioiTinh;
    @FXML private ComboBox<ClassUni> cbClass;
    @FXML private DatePicker dpNgaySinh;

    private Student student;
    private boolean isSaveClicked = false;
    private boolean isEdit = false;

    @FXML
    public void initialize() {
        cbGioiTinh.getItems().addAll("Nam", "Nữ", "Khác");
        cbClass.setItems(DataService.getInstance().getClasses());
    }

    public void setStudent(Student student, boolean isEdit) {
        this.student = student;
        this.isEdit = isEdit;

        if (isEdit) {
            txtMaSV.setText(student.getMaSV());
            txtMaSV.setEditable(false);
            txtHo.setText(student.getHo());
            txtTen.setText(student.getTen());

            if (student.getMaLop() != null) {
                for (ClassUni cls : DataService.getInstance().getClasses()) {
                    if (student.getMaLop().equals(cls.getMaLop())) {
                        cbClass.setValue(cls);
                        break;
                    }
                }
            }

            cbGioiTinh.setValue(student.getGioiTinh());
            dpNgaySinh.setValue(student.getNgaySinh());
            txtEmail.setText(student.getEmail());
            txtSDT.setText(student.getSoDienThoai());
            txtCCCD.setText(student.getCccd());
            txtDiaChi.setText(student.getDiaChi());
        }
    }

    public boolean isSaveClicked() { return isSaveClicked; }

    @FXML
    private void handleSave() {
        if (txtMaSV.getText() == null || txtMaSV.getText().isBlank()
                || txtHo.getText() == null || txtHo.getText().isBlank()
                || txtTen.getText() == null || txtTen.getText().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng nhập ít nhất Mã SV, Họ và Tên!").showAndWait();
            return;
        }

        if (cbClass.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn lớp cho sinh viên!").showAndWait();
            return;
        }

        String maSV = txtMaSV.getText().trim();

        if (!isEdit && DataService.getInstance().getStudents().stream().anyMatch(s -> maSV.equals(s.getMaSV()))) {
            new Alert(Alert.AlertType.WARNING, "Mã sinh viên đã tồn tại!").showAndWait();
            return;
        }

        student.setMaSV(maSV);
        student.setHo(txtHo.getText().trim());
        student.setTen(txtTen.getText().trim());
        student.setMaLop(cbClass.getValue().getMaLop());
        student.setGioiTinh(cbGioiTinh.getValue());
        student.setNgaySinh(dpNgaySinh.getValue());
        student.setEmail(txtEmail.getText() == null ? "" : txtEmail.getText().trim());
        student.setSoDienThoai(txtSDT.getText() == null ? "" : txtSDT.getText().trim());
        student.setCccd(txtCCCD.getText() == null ? "" : txtCCCD.getText().trim());
        student.setDiaChi(txtDiaChi.getText() == null ? "" : txtDiaChi.getText().trim());

        isSaveClicked = true;
        closeStage();
    }

    @FXML private void handleCancel() { closeStage(); }
    private void closeStage() { ((Stage) txtMaSV.getScene().getWindow()).close(); }
}