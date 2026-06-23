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
import ru.course.employmentbureau.controller.ProfessionController;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ProfessionResult;

public class ProfessionView {
    private final ProfessionController professionController;

    public ProfessionView(User currentUser) {
        professionController = new ProfessionController(currentUser);
    }

    public Node build() {
        TableView<Profession> tableView = new TableView<>();
        tableView.getColumns().add(createIntColumn("id", "idProfession"));
        tableView.getColumns().add(createStringColumn("Название профессии", "professionName"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TextField nameField = new TextField();
        nameField.setPromptText("Название профессии");
        Label messageLabel = new Label();

        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                nameField.setText(newValue.getProfessionName());
            }
        });

        Button addButton = new Button("Добавить");
        Button updateButton = new Button("Изменить");
        Button deleteButton = new Button("Удалить");
        Button refreshButton = new Button("Обновить");

        addButton.setOnAction(event -> {
            ProfessionResult result = professionController.create(nameField.getText());
            messageLabel.setText(result.getMessage());
            if (result.isSuccess()) {
                nameField.clear();
                refreshTable(tableView);
            }
        });

        updateButton.setOnAction(event -> {
            ProfessionResult result = professionController.update(tableView.getSelectionModel().getSelectedItem(), nameField.getText());
            messageLabel.setText(result.getMessage());
            if (result.isSuccess()) {
                refreshTable(tableView);
            }
        });

        deleteButton.setOnAction(event -> {
            ProfessionResult result = professionController.delete(tableView.getSelectionModel().getSelectedItem());
            messageLabel.setText(result.getMessage());
            if (result.isSuccess()) {
                nameField.clear();
                refreshTable(tableView);
            }
        });

        refreshButton.setOnAction(event -> refreshTable(tableView));

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, refreshButton);
        VBox root = new VBox(12, new Label("Профессии"), tableView, nameField, buttons, messageLabel);
        root.setPadding(new Insets(20));
        refreshTable(tableView);

        return root;
    }

    private void refreshTable(TableView<Profession> tableView) {
        tableView.setItems(FXCollections.observableArrayList(professionController.findAll()));
    }

    private TableColumn<Profession, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<Profession, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<Profession, String> createStringColumn(String title, String propertyName) {
        TableColumn<Profession, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }
}
