package controller;

import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Subject;
import service.DataService;

public class SubjectController {
    @FXML private TableView<Subject> tableSubjects;
    @FXML private TableColumn<Subject, String> colMaMon, colTenMon, colSoTinChi, colTrongSoCC, colTrongSoQT, colTrongSoCK;
    @FXML private TextField txtSearch;

    private final DataService dataService = DataService.getInstance();

    @FXML
    public void initialize() {
        colMaMon.setCellValueFactory(d -> d.getValue().maMonHocProperty());
        colTenMon.setCellValueFactory(d -> d.getValue().tenMonHocProperty());
        colSoTinChi.setCellValueFactory(d -> d.getValue().soTinChiProperty().asString());
        colTrongSoCC.setCellValueFactory(d -> d.getValue().trongSoChuyenCanProperty().asString("%.2f"));
        colTrongSoQT.setCellValueFactory(d -> d.getValue().trongSoQuaTrinhProperty().asString("%.2f"));
        colTrongSoCK.setCellValueFactory(d -> d.getValue().trongSoCuoiKyProperty().asString("%.2f"));

        FilteredList<Subject> filteredData = new FilteredList<>(dataService.getSubjects(), p -> true);
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> filteredData.setPredicate(sub -> {
            if (newVal == null || newVal.isBlank()) return true;
            String filter = newVal.toLowerCase();
            return sub.getMaMonHoc().toLowerCase().contains(filter)
                    || sub.getTenMonHoc().toLowerCase().contains(filter);
        }));

        tableSubjects.setItems(filteredData);
    }

    @FXML
    private void handleAddSubject() {
        Subject subject = new Subject();
        if (showSubjectDialog(subject, false)) {
            dataService.getSubjects().add(subject);
            dataService.saveData();
        }
    }

    @FXML
    private void handleEditSubject() {
        Subject selected = tableSubjects.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Vui lòng chọn một môn học để sửa!");
            return;
        }

        if (showSubjectDialog(selected, true)) {
            tableSubjects.refresh();
            dataService.saveData();
        }
    }

    @FXML
    private void handleDeleteSubject() {
        Subject selected = tableSubjects.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Vui lòng chọn một môn học để xóa!");
            return;
        }

        boolean hasGrade = dataService.getGrades().stream()
                .anyMatch(g -> selected.getMaMonHoc().equals(g.getMaMonHoc()));

        if (hasGrade) {
            new Alert(Alert.AlertType.WARNING,
                    "Không thể xóa môn học này vì đã có điểm sử dụng môn đó!").showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa môn học này?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.YES) {
                dataService.getSubjects().remove(selected);
                dataService.saveData();
            }
        });
    }

    private boolean showSubjectDialog(Subject subject, boolean isEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/SubjectDialog.fxml"));
            Stage stage = new Stage();
            stage.setTitle(isEdit ? "Sửa môn học" : "Thêm môn học mới");
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(loader.load()));

            SubjectDialogController controller = loader.getController();
            controller.setSubject(subject, isEdit);

            stage.showAndWait();
            return controller.isSaveClicked();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showAlert(String content) {
        new Alert(Alert.AlertType.WARNING, content).showAndWait();
    }
}