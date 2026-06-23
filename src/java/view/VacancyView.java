package view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import controller.VacancyController;
import model.ActivityType;
import model.EmployerTableRow;
import model.Profession;
import model.User;
import model.VacancyTableRow;
import service.VacancyResult;
import util.TableViewUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class VacancyView {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String ALL_ACTIVITY_TYPES = "Все виды деятельности";

    private final VacancyController vacancyController;

    public VacancyView(User currentUser) {
        vacancyController = new VacancyController(currentUser);
    }

    public Node build() {
        String roleName = vacancyController.getRoleName();
        boolean applicant = APPLICANT_ROLE.equals(roleName);
        boolean admin = ADMIN_ROLE.equals(roleName);

        TableView<VacancyTableRow> tableView = new TableView<>();
        TableViewUtil.setNoDataPlaceholder(tableView);
        tableView.getColumns().add(createIntColumn("id", "idOpenVacancy"));
        tableView.getColumns().add(createStringColumn("Организация", "organizationName"));
        tableView.getColumns().add(createStringColumn("Профессия", "professionName"));
        tableView.getColumns().add(createStringColumn("Должность", "positionTitle"));
        tableView.getColumns().add(createStringColumn("Статус", "vacancyStatus"));
        tableView.getColumns().add(createDecimalColumn("Зарплата от", "salaryFrom"));
        tableView.getColumns().add(createDecimalColumn("Зарплата до", "salaryTo"));
        tableView.getColumns().add(createDateTimeColumn("Дата создания", "createdAt"));
        tableView.getColumns().add(createDateColumn("Дата закрытия", "closedAt"));
        tableView.getColumns().add(createStringColumn("Описание", "description"));
        tableView.getColumns().add(createStringColumn("Требования", "requirements"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        ComboBox<EmployerTableRow> employerComboBox = new ComboBox<>();
        setupEmployerComboBox(employerComboBox);
        ComboBox<Profession> professionComboBox = new ComboBox<>();
        setupProfessionComboBox(professionComboBox);
        ComboBox<ActivityType> activityTypeFilterComboBox = new ComboBox<>();
        if (applicant) {
            setupActivityTypeFilterComboBox(activityTypeFilterComboBox);
        }
        TextField positionTitleField = new TextField();
        TextField salaryFromField = new TextField();
        TextField salaryToField = new TextField();
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(3);
        TextArea requirementsArea = new TextArea();
        requirementsArea.setPrefRowCount(3);
        Label messageLabel = new Label();
        Label employerMessage = new Label();
        Label professionMessage = new Label();

        if (admin && employerComboBox.getItems().isEmpty()) {
            employerMessage.setText("Сначала добавьте работодателя.");
        }
        if (professionComboBox.getItems().isEmpty()) {
            professionMessage.setText("Сначала добавьте профессии.");
        }

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        int row = 0;
        if (admin) {
            form.addRow(row++, new Label("Работодатель"), employerComboBox);
        }
        form.addRow(row++, new Label("Профессия"), professionComboBox);
        form.addRow(row++, new Label("Должность"), positionTitleField);
        form.addRow(row++, new Label("Зарплата от"), salaryFromField);
        form.addRow(row++, new Label("Зарплата до"), salaryToField);
        form.addRow(row++, new Label("Описание"), descriptionArea);
        form.addRow(row, new Label("Требования"), requirementsArea);

        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                fillForm(newValue, employerComboBox, professionComboBox, positionTitleField,
                        salaryFromField, salaryToField, descriptionArea, requirementsArea);
            }
        });

        Button addButton = new Button("Добавить");
        Button updateButton = new Button("Изменить");
        Button closeButton = new Button("Закрыть вакансию");
        Button refreshButton = new Button("Обновить");

        addButton.setOnAction(event -> {
            VacancyResult result = vacancyController.create(employerComboBox.getValue(), professionComboBox.getValue(),
                    positionTitleField.getText(), descriptionArea.getText(), requirementsArea.getText(),
                    salaryFromField.getText(), salaryToField.getText());
            messageLabel.setText(result.getMessage());
            refreshTable(tableView, activityTypeFilterComboBox.getValue());
        });

        updateButton.setOnAction(event -> {
            VacancyResult result = vacancyController.update(tableView.getSelectionModel().getSelectedItem(),
                    employerComboBox.getValue(), professionComboBox.getValue(), positionTitleField.getText(),
                    descriptionArea.getText(), requirementsArea.getText(),
                    salaryFromField.getText(), salaryToField.getText());
            messageLabel.setText(result.getMessage());
            refreshTable(tableView, activityTypeFilterComboBox.getValue());
        });

        closeButton.setOnAction(event -> {
            VacancyResult result = vacancyController.closeVacancy(tableView.getSelectionModel().getSelectedItem());
            messageLabel.setText(result.getMessage());
            refreshTable(tableView, activityTypeFilterComboBox.getValue());
        });

        refreshButton.setOnAction(event -> {
            setupEmployerComboBox(employerComboBox);
            setupProfessionComboBox(professionComboBox);
            if (applicant) {
                setupActivityTypeFilterComboBox(activityTypeFilterComboBox);
            }
            refreshTable(tableView, activityTypeFilterComboBox.getValue());
        });

        activityTypeFilterComboBox.setOnAction(event -> refreshTable(tableView, activityTypeFilterComboBox.getValue()));

        HBox buttons = new HBox(10, refreshButton);
        if (!applicant) {
            buttons.getChildren().addAll(addButton, updateButton, closeButton);
        }

        HBox filterBox = new HBox(10, new Label("Вид деятельности"), activityTypeFilterComboBox);
        VBox root = new VBox(12, new Label("Вакансии"));
        if (applicant) {
            root.getChildren().add(filterBox);
        }
        root.getChildren().addAll(tableView, form, employerMessage, professionMessage, buttons, messageLabel);
        root.setPadding(new Insets(20));
        if (applicant) {
            form.setVisible(false);
            form.setManaged(false);
        }

        refreshTable(tableView, activityTypeFilterComboBox.getValue());
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private void refreshTable(TableView<VacancyTableRow> tableView, ActivityType activityType) {
        tableView.setItems(FXCollections.observableArrayList(
                vacancyController.findVacanciesForCurrentUser(activityType)
        ));
    }

    private void setupActivityTypeFilterComboBox(ComboBox<ActivityType> comboBox) {
        ActivityType allActivityTypes = new ActivityType(0, ALL_ACTIVITY_TYPES);
        List<ActivityType> activityTypes = vacancyController.findAllActivityTypes();
        activityTypes.add(0, allActivityTypes);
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
        comboBox.setValue(allActivityTypes);
    }

    private void setupEmployerComboBox(ComboBox<EmployerTableRow> comboBox) {
        List<EmployerTableRow> employers = vacancyController.findAllEmployers();
        comboBox.setItems(FXCollections.observableArrayList(employers));
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(EmployerTableRow employer) {
                if (employer == null) {
                    return "";
                }

                return employer.getOrganizationName();
            }

            @Override
            public EmployerTableRow fromString(String string) {
                return null;
            }
        });

        if (!comboBox.getItems().isEmpty()) {
            comboBox.setValue(comboBox.getItems().get(0));
        }
    }

    private void setupProfessionComboBox(ComboBox<Profession> comboBox) {
        List<Profession> professions = vacancyController.findAllProfessions();
        comboBox.setItems(FXCollections.observableArrayList(professions));
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Profession profession) {
                if (profession == null) {
                    return "";
                }

                return profession.getProfessionName();
            }

            @Override
            public Profession fromString(String string) {
                return null;
            }
        });

        if (!comboBox.getItems().isEmpty()) {
            comboBox.setValue(comboBox.getItems().get(0));
        }
    }

    private void fillForm(VacancyTableRow vacancy, ComboBox<EmployerTableRow> employerComboBox,
                          ComboBox<Profession> professionComboBox, TextField positionTitleField,
                          TextField salaryFromField, TextField salaryToField,
                          TextArea descriptionArea, TextArea requirementsArea) {
        positionTitleField.setText(valueOrEmpty(vacancy.getPositionTitle()));
        salaryFromField.setText(decimalToText(vacancy.getSalaryFrom()));
        salaryToField.setText(decimalToText(vacancy.getSalaryTo()));
        descriptionArea.setText(valueOrEmpty(vacancy.getDescription()));
        requirementsArea.setText(valueOrEmpty(vacancy.getRequirements()));

        for (EmployerTableRow employer : employerComboBox.getItems()) {
            if (employer.getIdEmployer() == vacancy.getIdEmployer()) {
                employerComboBox.setValue(employer);
                break;
            }
        }

        for (Profession profession : professionComboBox.getItems()) {
            if (profession.getIdProfession() == vacancy.getIdProfession()) {
                professionComboBox.setValue(profession);
                break;
            }
        }
    }

    private TableColumn<VacancyTableRow, Integer> createIntColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<VacancyTableRow, String> createStringColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<VacancyTableRow, BigDecimal> createDecimalColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, BigDecimal> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<VacancyTableRow, LocalDateTime> createDateTimeColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, LocalDateTime> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<VacancyTableRow, LocalDate> createDateColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, LocalDate> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private String decimalToText(BigDecimal value) {
        if (value == null) {
            return "";
        }

        return value.toPlainString();
    }

    private String valueOrEmpty(String value) {
        if (value == null) {
            return "";
        }

        return value;
    }
}
