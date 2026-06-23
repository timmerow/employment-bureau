package ru.course.employmentbureau;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class EmploymentBureauApplication extends Application {

    @Override
    public void start(Stage stage) {
        Label titleLabel = new Label("Бюро по трудоустройству");
        Label statusLabel = new Label("Каркас приложения готов к разработке.");

        VBox root = new VBox(10, titleLabel, statusLabel);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 420, 180);
        stage.setTitle("Бюро по трудоустройству");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
