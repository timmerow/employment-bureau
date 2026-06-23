package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import ru.course.employmentbureau.controller.RegistrationController;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.service.RegistrationResult;

import java.util.List;

public class RegistrationView {
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String EMPLOYER_ROLE = "Работодатель";

    private final RegistrationController registrationController;

    public RegistrationView() {
        registrationController = new RegistrationController();
    }

    public void show(Stage stage) {
        ComboBox<String> roleComboBox = new ComboBox<>(FXCollections.observableArrayList(APPLICANT_ROLE, EMPLOYER_ROLE));
        roleComboBox.setValue(APPLICANT_ROLE);

        TextField loginField = new TextField();
        PasswordField passwordField = new PasswordField();
        PasswordField repeatPasswordField = new PasswordField();

        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField patronymicField = new TextField();
        TextField applicantPhoneField = new TextField();
        TextField emailField = new TextField();
        TextField qualificationField = new TextField();
        TextArea resumeArea = new TextArea();
        resumeArea.setPrefRowCount(3);

        ComboBox<ActivityType> activityTypeComboBox = new ComboBox<>();
        setupActivityTypeComboBox(activityTypeComboBox);
        TextField organizationNameField = new TextField();
        TextField addressField = new TextField();
        TextField employerPhoneField = new TextField();
        TextField contactPersonField = new TextField();

        Label messageLabel = new Label();
        Label activityTypeMessage = new Label();
        if (activityTypeComboBox.getItems().isEmpty()) {
            activityTypeMessage.setText("Сначала нужно добавить вид деятельности через БД или администратора.");
        }

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Роль"), roleComboBox);
        form.addRow(1, new Label("Логин"), loginField);
        form.addRow(2, new Label("Пароль"), passwordField);
        form.addRow(3, new Label("Повтор пароля"), repeatPasswordField);

        VBox applicantFields = new VBox(8,
                fieldRow("Имя", firstNameField),
                fieldRow("Фамилия", lastNameField),
                fieldRow("Отчество", patronymicField),
                fieldRow("Телефон", applicantPhoneField),
                fieldRow("Email", emailField),
                fieldRow("Квалификация", qualificationField),
                fieldRow("Резюме", resumeArea)
        );

        VBox employerFields = new VBox(8,
                fieldRow("Вид деятельности", activityTypeComboBox),
                activityTypeMessage,
                fieldRow("Название организации", organizationNameField),
                fieldRow("Адрес", addressField),
                fieldRow("Телефон", employerPhoneField),
                fieldRow("Контактное лицо", contactPersonField)
        );

        Button registerButton = new Button("Зарегистрироваться");
        Button backButton = new Button("Назад");

        roleComboBox.setOnAction(event -> updateRoleFields(roleComboBox, applicantFields, employerFields));
        updateRoleFields(roleComboBox, applicantFields, employerFields);

        registerButton.setOnAction(event -> {
            RegistrationResult result;

            if (APPLICANT_ROLE.equals(roleComboBox.getValue())) {
                result = registrationController.registerApplicant(
                        loginField.getText(), passwordField.getText(), repeatPasswordField.getText(),
                        firstNameField.getText(), lastNameField.getText(), patronymicField.getText(),
                        applicantPhoneField.getText(), emailField.getText(), qualificationField.getText(),
                        resumeArea.getText()
                );
            } else {
                result = registrationController.registerEmployer(
                        loginField.getText(), passwordField.getText(), repeatPasswordField.getText(),
                        activityTypeComboBox.getValue(), organizationNameField.getText(), addressField.getText(),
                        employerPhoneField.getText(), contactPersonField.getText()
                );
            }

            messageLabel.setText(result.getMessage());
            if (result.isSuccess()) {
                showSuccess(stage);
            }
        });

        backButton.setOnAction(event -> new LoginView().show(stage));

        VBox root = new VBox(12, new Label("Регистрация"), form, applicantFields, employerFields,
                registerButton, backButton, messageLabel);
        root.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);

        stage.setTitle("Регистрация");
        stage.setScene(new Scene(scrollPane, 520, 620));
        stage.show();
    }

    private void setupActivityTypeComboBox(ComboBox<ActivityType> comboBox) {
        List<ActivityType> activityTypes = registrationController.findAllActivityTypes();
        comboBox.setItems(FXCollections.observableArrayList(activityTypes));
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ActivityType activityType) {
                if (activityType == null) {
                    return "";
                }

                return activityType.getActivityName();
            }

            @Override
            public ActivityType fromString(String string) {
                return null;
            }
        });

        if (!comboBox.getItems().isEmpty()) {
            comboBox.setValue(comboBox.getItems().get(0));
        }
    }

    private VBox fieldRow(String labelText, javafx.scene.Node field) {
        return new VBox(3, new Label(labelText), field);
    }

    private void updateRoleFields(ComboBox<String> roleComboBox, VBox applicantFields, VBox employerFields) {
        boolean applicantSelected = APPLICANT_ROLE.equals(roleComboBox.getValue());
        applicantFields.setVisible(applicantSelected);
        applicantFields.setManaged(applicantSelected);
        employerFields.setVisible(!applicantSelected);
        employerFields.setManaged(!applicantSelected);
    }

    private void showSuccess(Stage stage) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Регистрация");
        alert.setHeaderText(null);
        alert.setContentText("Регистрация выполнена.");
        alert.showAndWait();
        new LoginView().show(stage);
    }
}
