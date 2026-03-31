package controller;

import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.ClassUni;
import service.DataService;

public class ClassController {
    @FXML private TableView<ClassUni> tableClasses;
    @FXML private TableColumn<ClassUni, String> colMaLop, colTenLop, colKhoa, colNienKhoa;
    @FXML private TextField txtSearch;

    private final DataService dataService = DataService.getInstance();

    @FXML
    public void initialize() {
        colMaLop.setCellValueFactory(d -> d.getValue().maLopProperty());
        colTenLop.setCellValueFactory(d -> d.getValue().tenLopProperty());
        colKhoa.setCellValueFactory(d -> d.getValue().khoaProperty());
        colNienKhoa.setCellValueFactory(d -> d.getValue().nienKhoaProperty());

        FilteredList<ClassUni> filteredData = new FilteredList<>(dataService.getClasses(), p -> true);
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> filteredData.setPredicate(cls -> {
            if (newVal == null || newVal.isBlank()) return true;
            String filter = newVal.toLowerCase();
            return cls.getMaLop().toLowerCase().contains(filter)
                    || cls.getTenLop().toLowerCase().contains(filter)
                    || cls.getKhoa().toLowerCase().contains(filter)
                    || cls.getNienKhoa().toLowerCase().contains(filter);
        }));

        tableClasses.setItems(filteredData);
    }

    @FXML
    private void handleAddClass() {
        ClassUni newClass = new ClassUni();
        if (showClassDialog(newClass, false)) {
            dataService.getClasses().add(newClass);
            dataService.saveData();
        }
    }

    @FXML
    private void handleEditClass() {
        ClassUni selected = tableClasses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Vui lòng chọn một lớp để sửa!");
            return;
        }

        if (showClassDialog(selected, true)) {
            tableClasses.refresh();
            dataService.saveData();
        }
    }

    @FXML
    private void handleDeleteClass() {
        ClassUni selected = tableClasses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Vui lòng chọn một lớp để xóa!");
            return;
        }

        boolean hasStudent = dataService.getStudents().stream()
                .anyMatch(s -> selected.getMaLop().equals(s.getMaLop()));

        if (hasStudent) {
            new Alert(Alert.AlertType.WARNING,
                    "Không thể xóa lớp này vì vẫn còn sinh viên thuộc lớp đó!").showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa lớp này?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.YES) {
                dataService.getClasses().remove(selected);
                dataService.saveData();
            }
        });
    }

    private boolean showClassDialog(ClassUni cls, boolean isEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ClassDialog.fxml"));
            Stage stage = new Stage();
            stage.setTitle(isEdit ? "Sửa lớp học" : "Thêm lớp học mới");
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(loader.load()));

            ClassDialogController controller = loader.getController();
            controller.setClassUni(cls, isEdit);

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