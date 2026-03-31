package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Department;
import service.DataService;

public class DepartmentDialogController {
    @FXML private TextField txtMaKhoa, txtTenKhoa, txtSDT, txtEmail, txtVanPhong;

    private Department department;
    private boolean saveClicked = false;
    private boolean isEdit = false;

    public void setDepartment(Department department, boolean isEdit) {
        this.department = department;
        this.isEdit = isEdit;

        if (isEdit) {
            txtMaKhoa.setText(department.getMaKhoa());
            txtMaKhoa.setEditable(false);
            txtTenKhoa.setText(department.getTenKhoa());
            txtSDT.setText(department.getSoDienThoai());
            txtEmail.setText(department.getEmail());
            txtVanPhong.setText(department.getVanPhong());
        }
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleSave() {
        if (txtMaKhoa.getText() == null || txtMaKhoa.getText().isBlank()
                || txtTenKhoa.getText() == null || txtTenKhoa.getText().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng nhập ít nhất Mã khoa và Tên khoa!").showAndWait();
            return;
        }

        String maKhoa = txtMaKhoa.getText().trim();

        if (!isEdit && DataService.getInstance().getDepartments().stream().anyMatch(d -> maKhoa.equals(d.getMaKhoa()))) {
            new Alert(Alert.AlertType.WARNING, "Mã khoa đã tồn tại!").showAndWait();
            return;
        }

        department.setMaKhoa(maKhoa);
        department.setTenKhoa(txtTenKhoa.getText().trim());
        department.setSoDienThoai(txtSDT.getText() == null ? "" : txtSDT.getText().trim());
        department.setEmail(txtEmail.getText() == null ? "" : txtEmail.getText().trim());
        department.setVanPhong(txtVanPhong.getText() == null ? "" : txtVanPhong.getText().trim());

        saveClicked = true;
        closeStage();
    }

    @FXML
    private void handleCancel() {
        closeStage();
    }

    private void closeStage() {
        ((Stage) txtMaKhoa.getScene().getWindow()).close();
    }
}