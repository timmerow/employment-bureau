package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ru.course.employmentbureau.controller.ApplicantAdminController;
import ru.course.employmentbureau.model.ApplicantTableRow;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ApplicantAdminResult;

import java.util.ArrayList;
import java.util.List;

public class ApplicantAdminView {
    private final ApplicantAdminController applicantAdminController;

    public ApplicantAdminView(User currentUser) {
        applicantAdminController = new ApplicantAdminController(currentUser);
    }

    public Node build() {
        TableView<ApplicantTableRow> tableView = new TableView<>();
        tableView.getColumns().add(createIntColumn("id", "idApplicant"));
        tableView.getColumns().add(createStringColumn("Логин", "login"));
        tableView.getColumns().add(createStringColumn("Статус", "accountStatus"));
        tableView.getColumns().add(createStringColumn("Фамилия", "lastName"));
        tableView.getColumns().add(createStringColumn("Имя", "firstName"));
        tableView.getColumns().add(createStringColumn("Отчество", "patronymic"));
        tableView.getColumns().add(createStringColumn("Телефон", "phone"));
        tableView.getColumns().add(createStringColumn("Email", "email"));
        tableView.getColumns().add(createStringColumn("Квалификация", "qualification"));
        tableView.getColumns().add(createStringColumn("Профессии", "professions"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TextField loginField = new TextField();
        PasswordField passwordField = new PasswordField();
        TextField lastNameField = new TextField();
        TextField firstNameField = new TextField();
        TextField patronymicField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();
        TextField qualificationField = new TextField();
        TextArea resumeArea = new TextArea();
        resumeArea.setPrefRowCount(3);

        VBox professionBox = new VBox(4);
        List<CheckBox> professionCheckBoxes = new ArrayList<>();
        Label professionMessage = new Label();
        refreshProfessions(professionBox, professionCheckBoxes, professionMessage);

        Label messageLabel = new Label();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Логин"), loginField);
        form.addRow(1, new Label("Пароль"), passwordField);
        form.addRow(2, new Label("Фамилия"), lastNameField);
        form.addRow(3, new Label("Имя"), firstNameField);
        form.addRow(4, new Label("Отчество"), patronymicField);
        form.addRow(5, new Label("Телефон"), phoneField);
        form.addRow(6, new Label("Email"), emailField);
        form.addRow(7, new Label("Квалификация"), qualificationField);
        form.addRow(8, new Label("Резюме"), resumeArea);

        Button addButton = new Button("Добавить");
        Button updateButton = new Button("Изменить");
        Button deleteButton = new Button("Удалить");
        Button refreshButton = new Button("Обновить");

        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                fillForm(newValue, loginField, passwordField, lastNameField, firstNameField, patronymicField,
                        phoneField, emailField, qualificationField, resumeArea, professionCheckBoxes);
            }
        });

        addButton.setOnAction(event -> {
            ApplicantAdminResult result = applicantAdminController.create(
                    loginField.getText(), passwordField.getText(), firstNameField.getText(), lastNameField.getText(),
                    patronymicField.getText(), phoneField.getText(), emailField.getText(),
                    qualificationField.getText(), resumeArea.getText(), getSelectedProfessionIds(professionCheckBoxes)
            );
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        updateButton.setOnAction(event -> {
            ApplicantAdminResult result = applicantAdminController.update(
                    tableView.getSelectionModel().getSelectedItem(), firstNameField.getText(), lastNameField.getText(),
                    patronymicField.getText(), phoneField.getText(), emailField.getText(),
                    qualificationField.getText(), resumeArea.getText(), getSelectedProfessionIds(professionCheckBoxes)
            );
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        deleteButton.setOnAction(event -> {
            ApplicantAdminResult result = applicantAdminController.delete(tableView.getSelectionModel().getSelectedItem());
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        refreshButton.setOnAction(event -> {
            refreshProfessions(professionBox, professionCheckBoxes, professionMessage);
            refreshTable(tableView);
        });

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, refreshButton);
        VBox root = new VBox(12, new Label("Соискатели"), tableView, form, new Label("Профессии"),
                professionMessage, professionBox, buttons, messageLabel);
        root.setPadding(new Insets(20));

        refreshTable(tableView);
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private void refreshTable(TableView<ApplicantTableRow> tableView) {
        tableView.setItems(FXCollections.observableArrayList(applicantAdminController.findAllApplicants()));
    }

    private void refreshProfessions(VBox professionBox, List<CheckBox> checkBoxes, Label messageLabel) {
        professionBox.getChildren().clear();
        checkBoxes.clear();
        List<Profession> professions = applicantAdminController.findAllProfessions();

        if (professions.isEmpty()) {
            messageLabel.setText("Сначала добавьте профессии.");
            return;
        }

        messageLabel.setText("");
        for (Profession profession : professions) {
            CheckBox checkBox = new CheckBox(profession.getProfessionName());
            checkBox.setUserData(profession.getIdProfession());
            checkBoxes.add(checkBox);
            professionBox.getChildren().add(checkBox);
        }
    }

    private void fillForm(ApplicantTableRow applicant, TextField loginField, PasswordField passwordField,
                          TextField lastNameField, TextField firstNameField, TextField patronymicField,
                          TextField phoneField, TextField emailField, TextField qualificationField,
                          TextArea resumeArea, List<CheckBox> professionCheckBoxes) {
        loginField.setText(applicant.getLogin());
        passwordField.clear();
        lastNameField.setText(valueOrEmpty(applicant.getLastName()));
        firstNameField.setText(valueOrEmpty(applicant.getFirstName()));
        patronymicField.setText(valueOrEmpty(applicant.getPatronymic()));
        phoneField.setText(valueOrEmpty(applicant.getPhone()));
        emailField.setText(valueOrEmpty(applicant.getEmail()));
        qualificationField.setText(valueOrEmpty(applicant.getQualification()));
        resumeArea.setText(valueOrEmpty(applicant.getResume()));

        List<Profession> selectedProfessions = applicantAdminController.findApplicantProfessions(applicant.getIdApplicant());
        for (CheckBox checkBox : professionCheckBoxes) {
            int idProfession = (Integer) checkBox.getUserData();
            checkBox.setSelected(hasProfession(selectedProfessions, idProfession));
        }
    }

    private boolean hasProfession(List<Profession> professions, int idProfession) {
        for (Profession profession : professions) {
            if (profession.getIdProfession() == idProfession) {
                return true;
            }
        }

        return false;
    }

    private List<Integer> getSelectedProfessionIds(List<CheckBox> checkBoxes) {
        List<Integer> professionIds = new ArrayList<>();

        for (CheckBox checkBox : checkBoxes) {
            if (checkBox.isSelected()) {
                professionIds.add((Integer) checkBox.getUserData());
            }
        }

        return professionIds;
    }

    private TableColumn<ApplicantTableRow, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<ApplicantTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<ApplicantTableRow, String> createStringColumn(String title, String propertyName) {
        TableColumn<ApplicantTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private String valueOrEmpty(String value) {
        if (value == null) {
            return "";
        }

        return value;
    }
}
