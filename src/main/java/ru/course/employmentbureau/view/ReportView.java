package ru.course.employmentbureau.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ru.course.employmentbureau.controller.ReportController;
import ru.course.employmentbureau.model.AdminReportData;
import ru.course.employmentbureau.model.ApplicantReportData;
import ru.course.employmentbureau.model.EmployerReportData;
import ru.course.employmentbureau.model.EmploymentDocumentTableRow;
import ru.course.employmentbureau.model.StatusCountRow;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.VacancyTableRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ReportView {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String ADMIN_ROLE_OLD = "РђРґРјРёРЅРёСЃС‚СЂР°С‚РѕСЂ";
    private static final String EMPLOYER_ROLE_OLD = "Р Р°Р±РѕС‚РѕРґР°С‚РµР»СЊ";
    private static final String APPLICANT_ROLE_OLD = "РЎРѕРёСЃРєР°С‚РµР»СЊ";

    private final ReportController reportController;

    public ReportView(User currentUser) {
        reportController = new ReportController(currentUser);
    }

    public Node build() {
        String roleName = reportController.getRoleName();

        if (isAdmin(roleName)) {
            return buildAdminReport();
        }

        if (isEmployer(roleName)) {
            return buildEmployerReport();
        }

        if (isApplicant(roleName)) {
            return buildApplicantReport();
        }

        VBox root = new VBox(12, new Label("Нет доступа к отчётам."));
        root.setPadding(new Insets(20));
        return root;
    }

    private Node buildAdminReport() {
        Label totalCommissionLabel = new Label();
        Label vacancyStatusLabel = new Label();
        Label applicationStatusLabel = new Label();
        TableView<VacancyTableRow> vacancyTable = createVacancyTable();
        TableView<EmploymentDocumentTableRow> documentTable = createDocumentTable();
        Button refreshButton = new Button("Обновить");

        refreshButton.setOnAction(event -> refreshAdminReport(
                totalCommissionLabel, vacancyStatusLabel, applicationStatusLabel, vacancyTable, documentTable
        ));

        VBox root = new VBox(12,
                new Label("Отчёты"),
                totalCommissionLabel,
                vacancyStatusLabel,
                applicationStatusLabel,
                new Label("Открытые вакансии"),
                vacancyTable,
                new Label("Документы трудоустройства"),
                documentTable,
                new HBox(10, refreshButton)
        );
        root.setPadding(new Insets(20));
        refreshAdminReport(totalCommissionLabel, vacancyStatusLabel, applicationStatusLabel, vacancyTable, documentTable);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private Node buildEmployerReport() {
        Label summaryLabel = new Label();
        Button refreshButton = new Button("Обновить");
        refreshButton.setOnAction(event -> refreshEmployerReport(summaryLabel));

        VBox root = new VBox(12, new Label("Сводка работодателя"), summaryLabel, new HBox(10, refreshButton));
        root.setPadding(new Insets(20));
        refreshEmployerReport(summaryLabel);
        return root;
    }

    private Node buildApplicantReport() {
        Label summaryLabel = new Label();
        Button refreshButton = new Button("Обновить");
        refreshButton.setOnAction(event -> refreshApplicantReport(summaryLabel));

        VBox root = new VBox(12, new Label("Сводка соискателя"), summaryLabel, new HBox(10, refreshButton));
        root.setPadding(new Insets(20));
        refreshApplicantReport(summaryLabel);
        return root;
    }

    private void refreshAdminReport(Label totalCommissionLabel, Label vacancyStatusLabel,
                                    Label applicationStatusLabel, TableView<VacancyTableRow> vacancyTable,
                                    TableView<EmploymentDocumentTableRow> documentTable) {
        AdminReportData data = reportController.loadAdminReport();
        totalCommissionLabel.setText("Сумма комиссионных: " + formatMoney(data.getTotalCommissionAmount()));
        vacancyStatusLabel.setText("Вакансии по статусам: " + formatStatusCounts(data.getVacancyStatusCounts()));
        applicationStatusLabel.setText("Отклики по статусам: " + formatStatusCounts(data.getApplicationStatusCounts()));
        vacancyTable.setItems(FXCollections.observableArrayList(data.getOpenVacancies()));
        documentTable.setItems(FXCollections.observableArrayList(data.getEmploymentDocuments()));
    }

    private void refreshEmployerReport(Label summaryLabel) {
        EmployerReportData data = reportController.loadEmployerReport();
        summaryLabel.setText(
                "Всего вакансий: " + data.getVacancyCount() + "\n"
                        + "Открытых вакансий: " + data.getOpenVacancyCount() + "\n"
                        + "Закрытых вакансий: " + data.getClosedVacancyCount() + "\n"
                        + "Откликов на вакансии: " + data.getApplicationCount() + "\n"
                        + "Сумма комиссионных: " + formatMoney(data.getTotalCommissionAmount())
        );
    }

    private void refreshApplicantReport(Label summaryLabel) {
        ApplicantReportData data = reportController.loadApplicantReport();
        summaryLabel.setText(
                "Всего откликов: " + data.getApplicationCount() + "\n"
                        + "Отклики по статусам: " + formatStatusCounts(data.getApplicationStatusCounts()) + "\n"
                        + "Документов трудоустройства: " + data.getDocumentCount()
        );
    }

    private TableView<VacancyTableRow> createVacancyTable() {
        TableView<VacancyTableRow> tableView = new TableView<>();
        tableView.getColumns().add(createIntVacancyColumn("id", "idOpenVacancy"));
        tableView.getColumns().add(createStringVacancyColumn("Организация", "organizationName"));
        tableView.getColumns().add(createStringVacancyColumn("Профессия", "professionName"));
        tableView.getColumns().add(createStringVacancyColumn("Должность", "positionTitle"));
        tableView.getColumns().add(createStringVacancyColumn("Статус", "vacancyStatus"));
        tableView.getColumns().add(createBigDecimalVacancyColumn("Зарплата от", "salaryFrom"));
        tableView.getColumns().add(createBigDecimalVacancyColumn("Зарплата до", "salaryTo"));
        tableView.getColumns().add(createDateTimeVacancyColumn("Дата создания", "createdAt"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tableView.setPrefHeight(220);
        return tableView;
    }

    private TableView<EmploymentDocumentTableRow> createDocumentTable() {
        TableView<EmploymentDocumentTableRow> tableView = new TableView<>();
        tableView.getColumns().add(createIntDocumentColumn("id", "idEmploymentDocument"));
        tableView.getColumns().add(createDateDocumentColumn("Дата", "registrationDate"));
        tableView.getColumns().add(createBigDecimalDocumentColumn("Комиссионные", "commissionAmount"));
        tableView.getColumns().add(createStringDocumentColumn("Должность", "positionTitle"));
        tableView.getColumns().add(createIntDocumentColumn("id отклика", "idApplication"));
        tableView.getColumns().add(createStringDocumentColumn("Организация", "organizationName"));
        tableView.getColumns().add(createStringDocumentColumn("ФИО соискателя", "applicantFullName"));
        tableView.getColumns().add(createStringDocumentColumn("Профессия", "professionName"));
        tableView.getColumns().add(createIntDocumentColumn("id вакансии", "idOpenVacancy"));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tableView.setPrefHeight(220);
        return tableView;
    }

    private String formatStatusCounts(List<StatusCountRow> rows) {
        if (rows == null || rows.isEmpty()) {
            return "нет данных";
        }

        StringBuilder builder = new StringBuilder();
        for (StatusCountRow row : rows) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(row.getStatus()).append(": ").append(row.getCount());
        }
        return builder.toString();
    }

    private String formatMoney(BigDecimal value) {
        if (value == null) {
            return "0";
        }

        return value.toPlainString();
    }

    private boolean isAdmin(String roleName) {
        return ADMIN_ROLE.equals(roleName) || ADMIN_ROLE_OLD.equals(roleName);
    }

    private boolean isEmployer(String roleName) {
        return EMPLOYER_ROLE.equals(roleName) || EMPLOYER_ROLE_OLD.equals(roleName);
    }

    private boolean isApplicant(String roleName) {
        return APPLICANT_ROLE.equals(roleName) || APPLICANT_ROLE_OLD.equals(roleName);
    }

    private TableColumn<VacancyTableRow, Integer> createIntVacancyColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<VacancyTableRow, String> createStringVacancyColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<VacancyTableRow, BigDecimal> createBigDecimalVacancyColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, BigDecimal> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<VacancyTableRow, LocalDateTime> createDateTimeVacancyColumn(String title, String propertyName) {
        TableColumn<VacancyTableRow, LocalDateTime> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmploymentDocumentTableRow, Integer> createIntDocumentColumn(String title,
                                                                                     String propertyName) {
        TableColumn<EmploymentDocumentTableRow, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmploymentDocumentTableRow, String> createStringDocumentColumn(String title,
                                                                                       String propertyName) {
        TableColumn<EmploymentDocumentTableRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmploymentDocumentTableRow, BigDecimal> createBigDecimalDocumentColumn(String title,
                                                                                               String propertyName) {
        TableColumn<EmploymentDocumentTableRow, BigDecimal> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }

    private TableColumn<EmploymentDocumentTableRow, LocalDate> createDateDocumentColumn(String title,
                                                                                        String propertyName) {
        TableColumn<EmploymentDocumentTableRow, LocalDate> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        return column;
    }
}
