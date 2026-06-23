package ru.course.employmentbureau.model;

import java.math.BigDecimal;

public class EmployerReportData {
    private int vacancyCount;
    private int openVacancyCount;
    private int closedVacancyCount;
    private int applicationCount;
    private BigDecimal totalCommissionAmount = BigDecimal.ZERO;

    public EmployerReportData() {
    }

    public int getVacancyCount() {
        return vacancyCount;
    }

    public void setVacancyCount(int vacancyCount) {
        this.vacancyCount = vacancyCount;
    }

    public int getOpenVacancyCount() {
        return openVacancyCount;
    }

    public void setOpenVacancyCount(int openVacancyCount) {
        this.openVacancyCount = openVacancyCount;
    }

    public int getClosedVacancyCount() {
        return closedVacancyCount;
    }

    public void setClosedVacancyCount(int closedVacancyCount) {
        this.closedVacancyCount = closedVacancyCount;
    }

    public int getApplicationCount() {
        return applicationCount;
    }

    public void setApplicationCount(int applicationCount) {
        this.applicationCount = applicationCount;
    }

    public BigDecimal getTotalCommissionAmount() {
        return totalCommissionAmount;
    }

    public void setTotalCommissionAmount(BigDecimal totalCommissionAmount) {
        this.totalCommissionAmount = totalCommissionAmount;
    }
}
