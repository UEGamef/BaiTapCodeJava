package main.slinkv2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import service.DataService;

import java.io.IOException;

public class MainApp extends Application
{
    @Override
    public void start(Stage stage) throws IOException
    {
        DataService.getInstance().loadData();

        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/view/MainView.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("Slink V2 - Quản lý Sinh viên & Kết Quả Học Tập");
        stage.setScene(scene);

        stage.getIcons().add(new Image(MainApp.class.getResourceAsStream("/image/logo.png")));

        stage.setOnCloseRequest(event -> {
            DataService.getInstance().saveData();
        });

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}