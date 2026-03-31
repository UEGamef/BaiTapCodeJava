package service;

import com.google.gson.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DataService {
    private static DataService instance;
    private final String DATA_FILE = "data.json";

    private final ObservableList<Department> departments = FXCollections.observableArrayList();
    private final ObservableList<ClassUni> classes = FXCollections.observableArrayList();
    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final ObservableList<Subject> subjects = FXCollections.observableArrayList();
    private final ObservableList<Grade> grades = FXCollections.observableArrayList();

    // Bộ cấu hình Gson chuẩn hóa
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, t, c) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (j, t, c) -> LocalDate.parse(j.getAsString()))

            // Adapter cho StringProperty
            .registerTypeHierarchyAdapter(StringProperty.class, (JsonSerializer<StringProperty>) (src, t, c) -> new JsonPrimitive(src.getValue()))
            .registerTypeHierarchyAdapter(StringProperty.class, (JsonDeserializer<StringProperty>) (j, t, c) -> new SimpleStringProperty(j.getAsString()))

            // Adapter cho DoubleProperty
            .registerTypeHierarchyAdapter(DoubleProperty.class, (JsonSerializer<DoubleProperty>) (src, t, c) -> new JsonPrimitive(src.getValue()))
            .registerTypeHierarchyAdapter(DoubleProperty.class, (JsonDeserializer<DoubleProperty>) (j, t, c) -> new SimpleDoubleProperty(j.getAsDouble()))

            // Adapter cho IntegerProperty
            .registerTypeHierarchyAdapter(IntegerProperty.class, (JsonSerializer<IntegerProperty>) (src, t, c) -> new JsonPrimitive(src.getValue()))
            .registerTypeHierarchyAdapter(IntegerProperty.class, (JsonDeserializer<IntegerProperty>) (j, t, c) -> new SimpleIntegerProperty(j.getAsInt()))

            // Adapter cho ObjectProperty
            .registerTypeHierarchyAdapter(ObjectProperty.class, (JsonSerializer<ObjectProperty<?>>) (src, t, c) -> c.serialize(src.getValue()))
            .registerTypeHierarchyAdapter(ObjectProperty.class, (JsonDeserializer<ObjectProperty<?>>) (j, t, c) -> {
                LocalDate date = c.deserialize(j, LocalDate.class);
                return new SimpleObjectProperty<>(date);
            })

            .setExclusionStrategies(new ExclusionStrategy() {
                @Override
                public boolean shouldSkipField(FieldAttributes f) {
                    return f.getName().equals("bean") || f.getName().equals("name") || f.getName().equals("helper") ||
                            f.getName().equals("listenerManager") || f.getName().equals("parent");
                }
                @Override
                public boolean shouldSkipClass(Class<?> clazz) { return false; }
            })
            .setPrettyPrinting()
            .create();

    private DataService() {}

    public static DataService getInstance() {
        if (instance == null) instance = new DataService();
        return instance;
    }

    public void saveData() {
        try (Writer writer = new FileWriter(DATA_FILE)) {
            JsonObject root = new JsonObject();
            root.add("departments", gson.toJsonTree(new ArrayList<>(departments)));
            root.add("classes", gson.toJsonTree(new ArrayList<>(classes)));
            root.add("students", gson.toJsonTree(new ArrayList<>(students)));
            root.add("subjects", gson.toJsonTree(new ArrayList<>(subjects)));
            root.add("grades", gson.toJsonTree(new ArrayList<>(grades)));

            gson.toJson(root, writer);
            System.out.println(">>> ĐÃ LƯU TOÀN BỘ DỮ LIỆU!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            initMockData();
            return;
        }

        try (Reader reader = new FileReader(DATA_FILE)) {
            JsonObject root = gson.fromJson(reader, JsonObject.class);
            if (root != null) {
                if (root.has("departments")) {
                    Department[] depArray = gson.fromJson(root.get("departments"), Department[].class);
                    departments.setAll(depArray);
                }
                if (root.has("classes")) {
                    ClassUni[] classArray = gson.fromJson(root.get("classes"), ClassUni[].class);
                    classes.setAll(classArray);
                }
                if (root.has("students")) students.setAll(gson.fromJson(root.get("students"), Student[].class));
                if (root.has("subjects")) subjects.setAll(gson.fromJson(root.get("subjects"), Subject[].class));
                if (root.has("grades")) grades.setAll(gson.fromJson(root.get("grades"), Grade[].class));
            }
        } catch (Exception e) {
            e.printStackTrace();
            initMockData();
        }
    }

    private void initMockData() {
        departments.add(new Department("K01", "Công nghệ thông tin", "0123456789", "cntt@example.com", "A101"));
        classes.add(new ClassUni("L01", "CNTT K1", "Công nghệ thông tin", "2023-2027"));

        subjects.add(new Subject("JAVA01", "Lập trình Java", 3, 0.1, 0.3, 0.6));
        students.add(new Student("SV001", "Nguyễn", "An", "Nam", "09876", "an@g.com", "123", LocalDate.of(2005, 1, 15), "HN", "L01"));
        grades.add(new Grade("SV001", "JAVA01", "2023.1", 8.5, 7.0, 9.0));
    }

    public ObservableList<Department> getDepartments() {
        return departments;
    }

    public ObservableList<ClassUni> getClasses() {
        return classes;
    }

    public ObservableList<Student> getStudents() { return students; }
    public ObservableList<Subject> getSubjects() { return subjects; }
    public ObservableList<Grade> getGrades() { return grades; }
    public Subject findSubjectById(String id) { return subjects.stream().filter(s -> s.getMaMonHoc().equals(id)).findFirst().orElse(null); }
    public ObservableList<Grade> getGradesByStudent(String maSV) { return grades.filtered(g -> g.getMaSV().equals(maSV)); }
}