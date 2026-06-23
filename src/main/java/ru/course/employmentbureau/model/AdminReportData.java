package ru.course.employmentbureau.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AdminReportData {
    private List<VacancyTableRow> openVacancies = new ArrayList<>();
    private List<EmploymentDocumentTableRow> employmentDocuments = new ArrayList<>();
    private BigDecimal totalCommissionAmount = BigDecimal.ZERO;
    private List<StatusCountRow> vacancyStatusCounts = new ArrayList<>();
    private List<StatusCountRow> applicationStatusCounts = new ArrayList<>();

    public AdminReportData() {
    }

    public List<VacancyTableRow> getOpenVacancies() {
        return openVacancies;
    }

    public void setOpenVacancies(List<VacancyTableRow> openVacancies) {
        this.openVacancies = openVacancies;
    }

    public List<EmploymentDocumentTableRow> getEmploymentDocuments() {
        return employmentDocuments;
    }

    public void setEmploymentDocuments(List<EmploymentDocumentTableRow> employmentDocuments) {
        this.employmentDocuments = employmentDocuments;
    }

    public BigDecimal getTotalCommissionAmount() {
        return totalCommissionAmount;
    }

    public void setTotalCommissionAmount(BigDecimal totalCommissionAmount) {
        this.totalCommissionAmount = totalCommissionAmount;
    }

    public List<StatusCountRow> getVacancyStatusCounts() {
        return vacancyStatusCounts;
    }

    public void setVacancyStatusCounts(List<StatusCountRow> vacancyStatusCounts) {
        this.vacancyStatusCounts = vacancyStatusCounts;
    }

    public List<StatusCountRow> getApplicationStatusCounts() {
        return applicationStatusCounts;
    }

    public void setApplicationStatusCounts(List<StatusCountRow> applicationStatusCounts) {
        this.applicationStatusCounts = applicationStatusCounts;
    }
}
