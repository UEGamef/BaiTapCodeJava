package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.ClassUni;
import model.Department;
import service.DataService;

public class ClassDialogController {
    @FXML private TextField txtMaLop, txtTenLop, txtNienKhoa;
    @FXML private ComboBox<Department> cbKhoa;

    private ClassUni classUni;
    private boolean saveClicked = false;
    private boolean isEdit = false;

    @FXML
    public void initialize() {
        cbKhoa.setItems(DataService.getInstance().getDepartments());
    }

    public void setClassUni(ClassUni cls, boolean isEdit) {
        this.classUni = cls;
        this.isEdit = isEdit;

        if (isEdit) {
            txtMaLop.setText(cls.getMaLop());
            txtMaLop.setEditable(false);
            txtTenLop.setText(cls.getTenLop());
            txtNienKhoa.setText(cls.getNienKhoa());

            if (cls.getKhoa() != null) {
                for (Department dep : cbKhoa.getItems()) {
                    if (cls.getKhoa().equals(dep.getTenKhoa())) {
                        cbKhoa.setValue(dep);
                        break;
                    }
                }
            }
        }
    }

    public boolean isSaveClicked() { return saveClicked; }

    @FXML
    private void handleSave() {
        if (txtMaLop.getText() == null || txtMaLop.getText().isBlank()
                || txtTenLop.getText() == null || txtTenLop.getText().isBlank()
                || txtNienKhoa.getText() == null || txtNienKhoa.getText().isBlank()
                || cbKhoa.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng nhập đầy đủ thông tin lớp!").showAndWait();
            return;
        }

        String maLop = txtMaLop.getText().trim();

        if (!isEdit && DataService.getInstance().getClasses().stream().anyMatch(c -> maLop.equals(c.getMaLop()))) {
            new Alert(Alert.AlertType.WARNING, "Mã lớp đã tồn tại!").showAndWait();
            return;
        }

        classUni.setMaLop(maLop);
        classUni.setTenLop(txtTenLop.getText().trim());
        classUni.setKhoa(cbKhoa.getValue().getTenKhoa());
        classUni.setNienKhoa(txtNienKhoa.getText().trim());

        saveClicked = true;
        closeStage();
    }

    @FXML
    private void handleCancel() { closeStage(); }

    private void closeStage() {
        ((Stage) txtMaLop.getScene().getWindow()).close();
    }
}