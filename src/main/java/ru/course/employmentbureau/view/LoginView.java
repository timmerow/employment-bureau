package ru.course.employmentbureau.view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.course.employmentbureau.controller.LoginController;
import ru.course.employmentbureau.service.AuthResult;

public class LoginView {
    private final LoginController loginController;

    public LoginView() {
        loginController = new LoginController();
    }

    public void show(Stage stage) {
        Label titleLabel = new Label("Вход в систему");
        TextField loginField = new TextField();
        loginField.setPromptText("Логин");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");

        Label messageLabel = new Label();
        Button loginButton = new Button("Войти");
        Button registrationButton = new Button("Зарегистрироваться");

        loginButton.setOnAction(event -> {
            AuthResult result = loginController.login(loginField.getText(), passwordField.getText());
            messageLabel.setText(result.getMessage());

            if (result.isSuccess()) {
                showSuccessMessage(result.getMessage());
            }
        });

        registrationButton.setOnAction(event -> new RegistrationView().show(stage));

        VBox root = new VBox(10, titleLabel, loginField, passwordField, loginButton, registrationButton, messageLabel);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 360, 270);
        stage.setTitle("Бюро по трудоустройству");
        stage.setScene(scene);
        stage.show();
    }

    private void showSuccessMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Вход выполнен");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
