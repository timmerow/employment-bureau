package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ru.course.employmentbureau.controller.UserAdminController;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.UserTableRow;
import ru.course.employmentbureau.service.UserAdminResult;

import java.time.LocalDateTime;

public class UserAdminView {
    private final UserAdminController userAdminController;

    public UserAdminView(User currentUser) {
        userAdminController = new UserAdminController(currentUser);
    }

    public Node build() {
        TableView<UserTableRow> tableView = new TableView<>();
        tableView.getColumns().add(createIntColumn("id", "idUser"));
        tableView.getColumns().add(createStringColumn("Логин", "login"));
        tableView.getColumns().add(createStringColumn("Роль", "roleName"));
        tableView.getColumns().add(createStringColumn("Статус", "accountStatus"));
        tableView.getColumns().add(createDateColumn("Дата создания", "createdAt"));
        tableView.getColumns().add(createDateColumn("Дата изменения", "updatedAt"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        Label messageLabel = new Label();
        Button refreshButton = new Button("Обновить");
        Button blockButton = new Button("Заблокировать");
        Button unblockButton = new Button("Разблокировать");

        refreshButton.setOnAction(event -> refreshTable(tableView));
        blockButton.setOnAction(event -> {
            UserAdminResult result = userAdminController.blockUser(tableView.getSelectionModel().getSelectedItem());
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });
        unblockButton.setOnAction(event -> {
            UserAdminResult result = userAdminController.unblockUser(tableView.getSelectionModel().getSelectedItem());
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        HBox buttons = new HBox(10, refreshButton, blockButton, unblockButton);
        VBox root = new VBox(12, new Label("Пользователи"), tableView, buttons, messageLabel);
        root.setPadding(new Insets(20));

        refreshTable(tableView);
        return root;
    }

    private void refreshTable(TableView<UserTableRow> tableView) {
        tableView.setItems(FXCollections.observableArrayList(userAdminController.findAllUsers()));
    }

    private TableColumn<UserTableRow, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<UserTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<UserTableRow, String> createStringColumn(String title, String propertyName) {
        TableColumn<UserTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<UserTableRow, LocalDateTime> createDateColumn(String title, String propertyName) {
        TableColumn<UserTableRow, LocalDateTime> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }
}
