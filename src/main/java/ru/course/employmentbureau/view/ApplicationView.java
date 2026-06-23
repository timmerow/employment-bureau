package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import ru.course.employmentbureau.controller.ApplicationController;
import ru.course.employmentbureau.model.ApplicationTableRow;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.VacancyTableRow;
import ru.course.employmentbureau.service.ApplicationResult;

import java.util.List;

public class ApplicationView {
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";

    private final ApplicationController applicationController;

    public ApplicationView(User currentUser) {
        applicationController = new ApplicationController(currentUser);
    }

    public Node build() {
        String roleName = applicationController.getRoleName();
        boolean employer = EMPLOYER_ROLE.equals(roleName);
        boolean applicant = APPLICANT_ROLE.equals(roleName);

        TableView<ApplicationTableRow> tableView = new TableView<>();
        tableView.getColumns().add(createIntColumn("id отклика", "idApplication"));
        tableView.getColumns().add(createStringColumn("Статус", "applicationStatus"));
        tableView.getColumns().add(createIntColumn("id вакансии", "idOpenVacancy"));
        tableView.getColumns().add(createStringColumn("Организация", "organizationName"));
        tableView.getColumns().add(createStringColumn("Должность", "positionTitle"));
        tableView.getColumns().add(createStringColumn("Профессия", "professionName"));
        tableView.getColumns().add(createIntColumn("id соискателя", "idApplicant"));
        tableView.getColumns().add(createStringColumn("ФИО", "applicantFullName"));
        tableView.getColumns().add(createStringColumn("Квалификация", "qualification"));
        tableView.getColumns().add(createStringColumn("Email", "email"));
        tableView.getColumns().add(createStringColumn("Телефон", "phone"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        ComboBox<VacancyTableRow> vacancyComboBox = new ComboBox<>();
        Label vacancyMessage = new Label();
        if (applicant) {
            setupVacancyComboBox(vacancyComboBox, vacancyMessage);
        }

        Label messageLabel = new Label();
        Button createButton = new Button("Создать отклик");
        Button approveButton = new Button("Подтвердить");
        Button rejectButton = new Button("Отклонить");
        Button refreshButton = new Button("Обновить");

        createButton.setOnAction(event -> {
            ApplicationResult result = applicationController.createApplication(vacancyComboBox.getValue());
            messageLabel.setText(result.getMessage());
            setupVacancyComboBox(vacancyComboBox, vacancyMessage);
            refreshTable(tableView);
        });

        approveButton.setOnAction(event -> {
            ApplicationResult result = applicationController.approveApplication(
                    tableView.getSelectionModel().getSelectedItem()
            );
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        rejectButton.setOnAction(event -> {
            ApplicationResult result = applicationController.rejectApplication(
                    tableView.getSelectionModel().getSelectedItem()
            );
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
        });

        refreshButton.setOnAction(event -> {
            if (applicant) {
                setupVacancyComboBox(vacancyComboBox, vacancyMessage);
            }
            refreshTable(tableView);
        });

        HBox buttons = new HBox(10, refreshButton);
        VBox applicantBox = new VBox(6, new Label("Открытая вакансия"), vacancyComboBox, vacancyMessage);
        if (applicant) {
            buttons.getChildren().add(createButton);
        } else {
            applicantBox.setVisible(false);
            applicantBox.setManaged(false);
        }

        if (employer) {
            buttons.getChildren().addAll(approveButton, rejectButton);
        }

        VBox root = new VBox(12, new Label("Отклики"), tableView, applicantBox, buttons, messageLabel);
        root.setPadding(new Insets(20));

        refreshTable(tableView);
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private void refreshTable(TableView<ApplicationTableRow> tableView) {
        tableView.setItems(FXCollections.observableArrayList(applicationController.findApplicationsForCurrentUser()));
    }

    private void setupVacancyComboBox(ComboBox<VacancyTableRow> comboBox, Label messageLabel) {
        List<VacancyTableRow> vacancies = applicationController.findOpenVacanciesForApplicant();
        comboBox.setItems(FXCollections.observableArrayList(vacancies));
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(VacancyTableRow vacancy) {
                if (vacancy == null) {
                    return "";
                }

                return vacancy.getOrganizationName() + " — " + vacancy.getPositionTitle();
            }

            @Override
            public VacancyTableRow fromString(String string) {
                return null;
            }
        });

        if (comboBox.getItems().isEmpty()) {
            comboBox.setValue(null);
            messageLabel.setText("Нет открытых вакансий.");
        } else {
            comboBox.setValue(comboBox.getItems().get(0));
            messageLabel.setText("");
        }
    }

    private TableColumn<ApplicationTableRow, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<ApplicationTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<ApplicationTableRow, String> createStringColumn(String title, String propertyName) {
        TableColumn<ApplicationTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }
}
