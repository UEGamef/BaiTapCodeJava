package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.ClassUni;
import model.Student;
import service.DataService;

import java.time.format.DateTimeFormatter;

public class StudentController {

    @FXML private TableView<Student> tableStudents;
    @FXML private TableColumn<Student, String> colMaSV, colHoTen, colNgaySinh, colGioiTinh, colMaLop, colSDT, colEmail, colCCCD, colDiaChi;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<ClassUni> cbFilterClass;

    private final DataService dataService = DataService.getInstance();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private FilteredList<Student> filteredData;

    @FXML
    public void initialize() {
        filteredData = new FilteredList<>(dataService.getStudents(), p -> true);
        setupClassFilter();

        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        cbFilterClass.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        tableStudents.setItems(filteredData);

        colMaSV.setCellValueFactory(data -> data.getValue().maSVProperty());
        colHoTen.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHo() + " " + data.getValue().getTen()));
        colNgaySinh.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getNgaySinh() != null ? data.getValue().getNgaySinh().format(dateFormatter) : ""
        ));
        colGioiTinh.setCellValueFactory(data -> data.getValue().gioiTinhProperty());
        colMaLop.setCellValueFactory(data -> data.getValue().maLopProperty());
        colSDT.setCellValueFactory(data -> data.getValue().soDienThoaiProperty());
        colEmail.setCellValueFactory(data -> data.getValue().emailProperty());
        colCCCD.setCellValueFactory(data -> data.getValue().cccdProperty());
        colDiaChi.setCellValueFactory(data -> data.getValue().diaChiProperty());
    }

    private void setupClassFilter() {
        cbFilterClass.setItems(FXCollections.observableArrayList());
        cbFilterClass.getItems().add(null);
        cbFilterClass.getItems().addAll(dataService.getClasses());

        cbFilterClass.setConverter(new StringConverter<>() {
            @Override
            public String toString(ClassUni cls) {
                return cls == null ? "Tất cả lớp" : cls.toString();
            }

            @Override
            public ClassUni fromString(String string) {
                return null;
            }
        });

        cbFilterClass.getSelectionModel().selectFirst();
    }

    private void refreshClassFilter() {
        ClassUni current = cbFilterClass.getValue();
        setupClassFilter();

        if (current != null) {
            for (ClassUni cls : dataService.getClasses()) {
                if (cls.getMaLop().equals(current.getMaLop())) {
                    cbFilterClass.setValue(cls);
                    return;
                }
            }
        }
    }

    private void applyFilters() {
        String searchText = txtSearch.getText();
        ClassUni selectedClass = cbFilterClass.getValue();

        filteredData.setPredicate(student -> {
            boolean matchesSearch = true;
            if (searchText != null && !searchText.isBlank()) {
                String lowerCaseFilter = searchText.toLowerCase();
                matchesSearch = student.getMaSV().toLowerCase().contains(lowerCaseFilter)
                        || student.getTen().toLowerCase().contains(lowerCaseFilter)
                        || (student.getSoDienThoai() != null && student.getSoDienThoai().contains(searchText))
                        || (student.getCccd() != null && student.getCccd().contains(searchText));
            }

            boolean matchesClass = true;
            if (selectedClass != null) {
                matchesClass = selectedClass.getMaLop() != null
                        && selectedClass.getMaLop().equals(student.getMaLop());
            }

            return matchesSearch && matchesClass;
        });
    }

    @FXML
    private void handleAddStudent() {
        Student tempStudent = new Student();
        boolean saveClicked = showStudentDialog(tempStudent, false);
        if (saveClicked) {
            dataService.getStudents().add(tempStudent);
            dataService.saveData();
            refreshClassFilter();
            applyFilters();
        }
    }

    @FXML
    private void handleEditStudent() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showStudentDialog(selected, true);
            tableStudents.refresh();
            dataService.saveData();
            refreshClassFilter();
            applyFilters();
        } else {
            showAlert("Cảnh báo", "Vui lòng chọn một sinh viên để sửa!");
        }
    }

    @FXML
    private void handleDeleteStudent() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "Bạn có chắc muốn xóa sinh viên này?",
                    ButtonType.YES, ButtonType.NO);
            if (alert.showAndWait().isPresent() && alert.getResult() == ButtonType.YES) {
                dataService.getStudents().remove(selected);
                dataService.saveData();
                applyFilters();
            }
        }
    }

    private boolean showStudentDialog(Student student, boolean isEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/StudentDialog.fxml"));
            Stage stage = new Stage();
            stage.setTitle(isEdit ? "Sửa thông tin" : "Thêm sinh viên mới");
            stage.setScene(new Scene(loader.load()));

            StudentDialogController controller = loader.getController();
            controller.setStudent(student, isEdit);

            stage.showAndWait();
            return controller.isSaveClicked();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showAlert(String title, String content) {
        new Alert(Alert.AlertType.WARNING, content).showAndWait();
    }
}