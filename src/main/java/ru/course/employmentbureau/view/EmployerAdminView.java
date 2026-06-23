package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import ru.course.employmentbureau.controller.EmployerAdminController;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.EmployerTableRow;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.EmployerAdminResult;

import java.util.List;

public class EmployerAdminView {
    private final EmployerAdminController employerAdminController;

    public EmployerAdminView(User currentUser) {
        employerAdminController = new EmployerAdminController(currentUser);
    }

    public Node build() {
        TableView<EmployerTableRow> tableView = new TableView<>();
        tableView.getColumns().add(createIntColumn("id", "idEmployer"));
        tableView.getColumns().add(createStringColumn("Логин", "login"));
        tableView.getColumns().add(createStringColumn("Статус", "accountStatus"));
        tableView.getColumns().add(createStringColumn("Вид деятельности", "activityName"));
        tableView.getColumns().add(createStringColumn("Организация", "organizationName"));
        tableView.getColumns().add(createStringColumn("Адрес", "address"));
        tableView.getColumns().add(createStringColumn("Телефон", "phone"));
        tableView.getColumns().add(createStringColumn("Контактное лицо", "contactPerson"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TextField loginField = new TextField();
        PasswordField passwordField = new PasswordField();
        ComboBox<ActivityType> activityTypeComboBox = new ComboBox<>();
        setupActivityTypeComboBox(activityTypeComboBox);
        TextField organizationNameField = new TextField();
        TextField addressField = new TextField();
        TextField phoneField = new TextField();
        TextField contactPersonField = new TextField();
        Label messageLabel = new Label();
        Label activityTypeMessage = new Label();
        if (activityTypeComboBox.getItems().isEmpty()) {
            activityTypeMessage.setText("Сначала добавьте вид деятельности.");
        }

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Логин"), loginField);
        form.addRow(1, new Label("Пароль"), passwordField);
        form.addRow(2, new Label("Вид деятельности"), activityTypeComboBox);
        form.addRow(3, new Label("Название организации"), organizationNameField);
        form.addRow(4, new Label("Адрес"), addressField);
        form.addRow(5, new Label("Телефон"), phoneField);
        form.addRow(6, new Label("Контактное лицо"), contactPersonField);

        Button addButton = new Button("Добавить");
        Button updateButton = new Button("Изменить");
        Button deleteButton = new Button("Удалить");
        Button refreshButton = new Button("Обновить");

        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                fillForm(newValue, loginField, passwordField, activityTypeComboBox,
                        organizationNameField, addressField, phoneField, contactPersonField);
            }
        });

        addButton.setOnAction(event -> {
            EmployerAdminResult result = employerAdminController.create(
                    loginField.getText(), passwordField.getText(), activityTypeComboBox.getValue(),
                    organizationNameField.getText(), addressField.getText(), phoneField.getText(),
                    contactPersonField.getText()
            );
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        updateButton.setOnAction(event -> {
            EmployerAdminResult result = employerAdminController.update(
                    tableView.getSelectionModel().getSelectedItem(), activityTypeComboBox.getValue(),
                    organizationNameField.getText(), addressField.getText(), phoneField.getText(),
                    contactPersonField.getText()
            );
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        deleteButton.setOnAction(event -> {
            EmployerAdminResult result = employerAdminController.delete(tableView.getSelectionModel().getSelectedItem());
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        refreshButton.setOnAction(event -> {
            refreshActivityTypes(activityTypeComboBox, activityTypeMessage);
            refreshTable(tableView);
        });

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, refreshButton);
        VBox root = new VBox(12, new Label("Работодатели"), tableView, form, activityTypeMessage, buttons, messageLabel);
        root.setPadding(new Insets(20));

        refreshTable(tableView);
        return root;
    }

    private void setupActivityTypeComboBox(ComboBox<ActivityType> comboBox) {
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
        refreshActivityTypes(comboBox, new Label());
    }

    private void refreshActivityTypes(ComboBox<ActivityType> comboBox, Label messageLabel) {
        List<ActivityType> activityTypes = employerAdminController.findAllActivityTypes();
        comboBox.setItems(FXCollections.observableArrayList(activityTypes));

        if (comboBox.getItems().isEmpty()) {
            messageLabel.setText("Сначала добавьте вид деятельности.");
        } else {
            comboBox.setValue(comboBox.getItems().get(0));
            messageLabel.setText("");
        }
    }

    private void refreshTable(TableView<EmployerTableRow> tableView) {
        tableView.setItems(FXCollections.observableArrayList(employerAdminController.findAllEmployers()));
    }

    private void fillForm(EmployerTableRow employer, TextField loginField, PasswordField passwordField,
                          ComboBox<ActivityType> activityTypeComboBox, TextField organizationNameField,
                          TextField addressField, TextField phoneField, TextField contactPersonField) {
        loginField.setText(employer.getLogin());
        passwordField.clear();
        organizationNameField.setText(employer.getOrganizationName());
        addressField.setText(employer.getAddress());
        phoneField.setText(employer.getPhone());
        contactPersonField.setText(employer.getContactPerson());

        for (ActivityType activityType : activityTypeComboBox.getItems()) {
            if (activityType.getActivityName().equals(employer.getActivityName())) {
                activityTypeComboBox.setValue(activityType);
                break;
            }
        }
    }

    private TableColumn<EmployerTableRow, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<EmployerTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmployerTableRow, String> createStringColumn(String title, String propertyName) {
        TableColumn<EmployerTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }
}
