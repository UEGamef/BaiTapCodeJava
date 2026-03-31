package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Grade;
import model.Subject;
import service.DataService;

public class GradeDialogController {
    @FXML private ComboBox<Subject> cbSubject;
    @FXML private TextField txtSemester, txtAttendance, txtProcess, txtExam;

    private Grade grade;
    private boolean saveClicked = false;
    private final DataService dataService = DataService.getInstance();

    @FXML
    public void initialize() {
        cbSubject.setItems(dataService.getSubjects());
    }

    public void setGrade(Grade grade, boolean isEdit) {
        this.grade = grade;
        if (isEdit) {
            cbSubject.setValue(dataService.findSubjectById(grade.getMaMonHoc()));
            cbSubject.setDisable(true);
            txtSemester.setText(grade.getHocKy());
            txtAttendance.setText(String.valueOf(grade.getDiemChuyenCan()));
            txtProcess.setText(String.valueOf(grade.getDiemQuaTrinh()));
            txtExam.setText(String.valueOf(grade.getDiemCuoiKy()));
        }
    }

    public boolean isSaveClicked() { return saveClicked; }

    @FXML
    private void handleSave() {
        if (cbSubject.getValue() == null
                || txtSemester.getText() == null || txtSemester.getText().isBlank()
                || txtAttendance.getText() == null || txtAttendance.getText().isBlank()
                || txtProcess.getText() == null || txtProcess.getText().isBlank()
                || txtExam.getText() == null || txtExam.getText().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng nhập đầy đủ thông tin điểm!").showAndWait();
            return;
        }

        try {
            grade.setMaMonHoc(cbSubject.getValue().getMaMonHoc());
            grade.setHocKy(txtSemester.getText().trim());
            grade.setDiemChuyenCan(Double.parseDouble(txtAttendance.getText().trim()));
            grade.setDiemQuaTrinh(Double.parseDouble(txtProcess.getText().trim()));
            grade.setDiemCuoiKy(Double.parseDouble(txtExam.getText().trim()));
            saveClicked = true;
            closeStage();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Các điểm phải là số thực!").showAndWait();
        }
    }

    @FXML private void handleCancel() { closeStage(); }
    private void closeStage() { ((Stage) txtSemester.getScene().getWindow()).close(); }
}