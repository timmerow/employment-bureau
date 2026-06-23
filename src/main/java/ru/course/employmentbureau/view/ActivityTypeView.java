package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ru.course.employmentbureau.controller.ActivityTypeController;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ActivityTypeResult;

public class ActivityTypeView {
    private final ActivityTypeController activityTypeController;

    public ActivityTypeView(User currentUser) {
        activityTypeController = new ActivityTypeController(currentUser);
    }

    public Node build() {
        TableView<ActivityType> tableView = new TableView<>();
        tableView.getColumns().add(createIntColumn("id", "idActivityType"));
        tableView.getColumns().add(createStringColumn("Название вида деятельности", "activityName"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TextField nameField = new TextField();
        nameField.setPromptText("Название вида деятельности");
        Label messageLabel = new Label();

        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                nameField.setText(newValue.getActivityName());
            }
        });

        Button addButton = new Button("Добавить");
        Button updateButton = new Button("Изменить");
        Button deleteButton = new Button("Удалить");
        Button refreshButton = new Button("Обновить");

        addButton.setOnAction(event -> {
            ActivityTypeResult result = activityTypeController.create(nameField.getText());
            messageLabel.setText(result.getMessage());
            if (result.isSuccess()) {
                nameField.clear();
                refreshTable(tableView);
            }
        });

        updateButton.setOnAction(event -> {
            ActivityTypeResult result = activityTypeController.update(tableView.getSelectionModel().getSelectedItem(), nameField.getText());
            messageLabel.setText(result.getMessage());
            if (result.isSuccess()) {
                refreshTable(tableView);
            }
        });

        deleteButton.setOnAction(event -> {
            ActivityTypeResult result = activityTypeController.delete(tableView.getSelectionModel().getSelectedItem());
            messageLabel.setText(result.getMessage());
            if (result.isSuccess()) {
                nameField.clear();
                refreshTable(tableView);
            }
        });

        refreshButton.setOnAction(event -> refreshTable(tableView));

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, refreshButton);
        VBox root = new VBox(12, new Label("Виды деятельности"), tableView, nameField, buttons, messageLabel);
        root.setPadding(new Insets(20));
        refreshTable(tableView);

        return root;
    }

    private void refreshTable(TableView<ActivityType> tableView) {
        tableView.setItems(FXCollections.observableArrayList(activityTypeController.findAll()));
    }

    private TableColumn<ActivityType, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<ActivityType, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<ActivityType, String> createStringColumn(String title, String propertyName) {
        TableColumn<ActivityType, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }
}
