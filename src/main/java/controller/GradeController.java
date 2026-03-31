package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.*;
import service.DataService;

public class GradeController {
    @FXML private ComboBox<Student> cbStudent;
    @FXML private TableView<Grade> tableGrades;
    @FXML private TableColumn<Grade, String> colSubject, colSemester, colAttendance, colProcess, colExam, colFinal, colLetter;
    @FXML private Label lblGPA, lblRank;

    private final DataService dataService = DataService.getInstance();

    @FXML
    public void initialize() {
        cbStudent.setItems(dataService.getStudents());

        cbStudent.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateGradeTable(newVal.getMaSV());
            } else {
                tableGrades.getItems().clear();
                lblGPA.setText("GPA Hệ 4: 0.00");
                lblRank.setText("Xếp loại: ---");
            }
        });

        colSubject.setCellValueFactory(d -> {
            Subject s = dataService.findSubjectById(d.getValue().getMaMonHoc());
            return new SimpleStringProperty(s != null ? s.getTenMonHoc() : "N/A");
        });
        colSemester.setCellValueFactory(d -> d.getValue().hocKyProperty());
        colAttendance.setCellValueFactory(d -> d.getValue().diemChuyenCanProperty().asString("%.1f"));
        colProcess.setCellValueFactory(d -> d.getValue().diemQuaTrinhProperty().asString("%.1f"));
        colExam.setCellValueFactory(d -> d.getValue().diemCuoiKyProperty().asString("%.1f"));
        colFinal.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getDiemTongKet())));
        colLetter.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDiemChu(d.getValue().getDiemTongKet())));
    }

    private void updateGradeTable(String maSV) {
        tableGrades.setItems(dataService.getGradesByStudent(maSV));
        calculateGPA(maSV);
    }

    private void calculateGPA(String maSV) {
        double totalPoints = 0;
        int totalCredits = 0;

        for (Grade g : dataService.getGradesByStudent(maSV)) {
            Subject s = dataService.findSubjectById(g.getMaMonHoc());
            if (s != null) {
                double diem10 = g.getDiemTongKet();
                totalPoints += g.getDiemHe4(diem10) * s.getSoTinChi();
                totalCredits += s.getSoTinChi();
            }
        }

        double gpa = totalCredits > 0 ? totalPoints / totalCredits : 0.0;
        lblGPA.setText(String.format("GPA Hệ 4: %.2f", gpa));

        if (gpa >= 3.6) lblRank.setText("Xếp loại: Xuất sắc");
        else if (gpa >= 3.2) lblRank.setText("Xếp loại: Giỏi");
        else if (gpa >= 2.5) lblRank.setText("Xếp loại: Khá");
        else lblRank.setText("Xếp loại: Trung bình/Yếu");
    }

    @FXML
    private void handleAddNewGrade() {
        Student selectedStudent = cbStudent.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn sinh viên trước!").showAndWait();
            return;
        }

        Grade newGrade = new Grade();
        newGrade.setMaSV(selectedStudent.getMaSV());

        if (showGradeDialog(newGrade, false)) {
            dataService.getGrades().add(newGrade);
            dataService.saveData();
            updateGradeTable(selectedStudent.getMaSV());
        }
    }

    @FXML
    private void handleDeleteGrade() {
        Grade selected = tableGrades.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Student currentStudent = cbStudent.getValue();
        dataService.getGrades().remove(selected);
        dataService.saveData();

        if (currentStudent != null) {
            updateGradeTable(currentStudent.getMaSV());
        }
    }

    private boolean showGradeDialog(Grade grade, boolean isEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GradeDialog.fxml"));
            Stage stage = new Stage();
            stage.setTitle(isEdit ? "Sửa điểm" : "Nhập điểm mới");
            stage.setScene(new Scene(loader.load()));

            GradeDialogController controller = loader.getController();
            controller.setGrade(grade, isEdit);

            stage.showAndWait();
            return controller.isSaveClicked();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}