package ru.course.employmentbureau;

import javafx.application.Application;
import javafx.stage.Stage;
import ru.course.employmentbureau.view.LoginView;

public class EmploymentBureauApplication extends Application {

    @Override
    public void start(Stage stage) {
        new LoginView().show(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
