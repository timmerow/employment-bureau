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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import ru.course.employmentbureau.controller.EmploymentDocumentController;
import ru.course.employmentbureau.model.ConfirmedApplicationRow;
import ru.course.employmentbureau.model.EmploymentDocumentTableRow;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.EmploymentDocumentResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EmploymentDocumentView {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String ADMIN_ROLE_OLD = "РђРґРјРёРЅРёСЃС‚СЂР°С‚РѕСЂ";

    private final EmploymentDocumentController employmentDocumentController;

    public EmploymentDocumentView(User currentUser) {
        employmentDocumentController = new EmploymentDocumentController(currentUser);
    }

    public Node build() {
        boolean admin = isAdmin(employmentDocumentController.getRoleName());

        TableView<EmploymentDocumentTableRow> tableView = new TableView<>();
        tableView.getColumns().add(createIntColumn("id документа", "idEmploymentDocument"));
        tableView.getColumns().add(createDateColumn("Дата оформления", "registrationDate"));
        tableView.getColumns().add(createBigDecimalColumn("Комиссионные", "commissionAmount"));
        tableView.getColumns().add(createStringColumn("Должность", "positionTitle"));
        tableView.getColumns().add(createIntColumn("id отклика", "idApplication"));
        tableView.getColumns().add(createStringColumn("Организация", "organizationName"));
        tableView.getColumns().add(createStringColumn("ФИО соискателя", "applicantFullName"));
        tableView.getColumns().add(createStringColumn("Профессия", "professionName"));
        tableView.getColumns().add(createIntColumn("id вакансии", "idOpenVacancy"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        ComboBox<ConfirmedApplicationRow> applicationComboBox = new ComboBox<>();
        TextField positionTitleField = new TextField();
        TextField commissionField = new TextField();
        Label applicationMessageLabel = new Label();
        Label messageLabel = new Label();
        Button createButton = new Button("Создать документ");
        Button refreshButton = new Button("Обновить");

        setupApplicationComboBox(applicationComboBox, positionTitleField, applicationMessageLabel);

        applicationComboBox.setOnAction(event -> {
            ConfirmedApplicationRow selectedApplication = applicationComboBox.getValue();
            if (selectedApplication != null) {
                positionTitleField.setText(selectedApplication.getPositionTitle());
            }
        });

        createButton.setOnAction(event -> {
            EmploymentDocumentResult result = employmentDocumentController.createDocument(
                    applicationComboBox.getValue(),
                    positionTitleField.getText(),
                    commissionField.getText()
            );
            messageLabel.setText(result.getMessage());
            refreshTable(tableView);
            setupApplicationComboBox(applicationComboBox, positionTitleField, applicationMessageLabel);
            if (result.isSuccess()) {
                commissionField.clear();
            }
        });

        refreshButton.setOnAction(event -> {
            refreshTable(tableView);
            setupApplicationComboBox(applicationComboBox, positionTitleField, applicationMessageLabel);
        });

        VBox createBox = new VBox(6,
                new Label("Подтверждённый отклик"),
                applicationComboBox,
                applicationMessageLabel,
                new Label("Должность"),
                positionTitleField,
                new Label("Комиссионные"),
                commissionField,
                createButton
        );

        if (!admin) {
            createBox.setVisible(false);
            createBox.setManaged(false);
        }

        HBox buttons = new HBox(10, refreshButton);
        VBox root = new VBox(12, new Label("Документы трудоустройства"), tableView, createBox, buttons, messageLabel);
        root.setPadding(new Insets(20));

        refreshTable(tableView);
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private void refreshTable(TableView<EmploymentDocumentTableRow> tableView) {
        tableView.setItems(FXCollections.observableArrayList(
                employmentDocumentController.findDocumentsForCurrentUser()
        ));
    }

    private void setupApplicationComboBox(ComboBox<ConfirmedApplicationRow> comboBox,
                                          TextField positionTitleField, Label messageLabel) {
        List<ConfirmedApplicationRow> applications =
                employmentDocumentController.findConfirmedApplicationsWithoutDocument();
        comboBox.setItems(FXCollections.observableArrayList(applications));
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ConfirmedApplicationRow application) {
                if (application == null) {
                    return "";
                }

                return application.getIdApplication() + " — " + application.getOrganizationName()
                        + " — " + application.getApplicantFullName()
                        + " — " + application.getPositionTitle()
                        + " — " + application.getProfessionName();
            }

            @Override
            public ConfirmedApplicationRow fromString(String string) {
                return null;
            }
        });

        if (comboBox.getItems().isEmpty()) {
            comboBox.setValue(null);
            positionTitleField.clear();
            messageLabel.setText("Нет подтверждённых откликов без документа.");
        } else {
            comboBox.setValue(comboBox.getItems().get(0));
            positionTitleField.setText(comboBox.getValue().getPositionTitle());
            messageLabel.setText("");
        }
    }

    private boolean isAdmin(String roleName) {
        return ADMIN_ROLE.equals(roleName) || ADMIN_ROLE_OLD.equals(roleName);
    }

    private TableColumn<EmploymentDocumentTableRow, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<EmploymentDocumentTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmploymentDocumentTableRow, String> createStringColumn(String title, String propertyName) {
        TableColumn<EmploymentDocumentTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmploymentDocumentTableRow, LocalDate> createDateColumn(String title, String propertyName) {
        TableColumn<EmploymentDocumentTableRow, LocalDate> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmploymentDocumentTableRow, BigDecimal> createBigDecimalColumn(String title,
                                                                                       String propertyName) {
        TableColumn<EmploymentDocumentTableRow, BigDecimal> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }
}
