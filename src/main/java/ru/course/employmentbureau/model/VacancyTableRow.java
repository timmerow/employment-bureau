package ru.course.employmentbureau.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class VacancyTableRow {
    private int idOpenVacancy;
    private int idEmployer;
    private int idProfession;
    private String organizationName;
    private String professionName;
    private String positionTitle;
    private String vacancyStatus;
    private BigDecimal salaryFrom;
    private BigDecimal salaryTo;
    private LocalDateTime createdAt;
    private LocalDate closedAt;
    private String description;
    private String requirements;

    public VacancyTableRow() {
    }

    public VacancyTableRow(int idOpenVacancy, int idEmployer, int idProfession, String organizationName,
                           String professionName, String positionTitle, String vacancyStatus,
                           BigDecimal salaryFrom, BigDecimal salaryTo, LocalDateTime createdAt, LocalDate closedAt,
                           String description, String requirements) {
        this.idOpenVacancy = idOpenVacancy;
        this.idEmployer = idEmployer;
        this.idProfession = idProfession;
        this.organizationName = organizationName;
        this.professionName = professionName;
        this.positionTitle = positionTitle;
        this.vacancyStatus = vacancyStatus;
        this.salaryFrom = salaryFrom;
        this.salaryTo = salaryTo;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.description = description;
        this.requirements = requirements;
    }

    public int getIdOpenVacancy() {
        return idOpenVacancy;
    }

    public void setIdOpenVacancy(int idOpenVacancy) {
        this.idOpenVacancy = idOpenVacancy;
    }

    public int getIdEmployer() {
        return idEmployer;
    }

    public void setIdEmployer(int idEmployer) {
        this.idEmployer = idEmployer;
    }

    public int getIdProfession() {
        return idProfession;
    }

    public void setIdProfession(int idProfession) {
        this.idProfession = idProfession;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getProfessionName() {
        return professionName;
    }

    public void setProfessionName(String professionName) {
        this.professionName = professionName;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public String getVacancyStatus() {
        return vacancyStatus;
    }

    public void setVacancyStatus(String vacancyStatus) {
        this.vacancyStatus = vacancyStatus;
    }

    public BigDecimal getSalaryFrom() {
        return salaryFrom;
    }

    public void setSalaryFrom(BigDecimal salaryFrom) {
        this.salaryFrom = salaryFrom;
    }

    public BigDecimal getSalaryTo() {
        return salaryTo;
    }

    public void setSalaryTo(BigDecimal salaryTo) {
        this.salaryTo = salaryTo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDate closedAt) {
        this.closedAt = closedAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }
}
