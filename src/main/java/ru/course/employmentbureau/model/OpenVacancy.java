package ru.course.employmentbureau.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class OpenVacancy {
    private int idOpenVacancy;
    private int idEmployer;
    private int idProfession;
    private String vacancyStatus;
    private String description;
    private BigDecimal salaryFrom;
    private BigDecimal salaryTo;
    private LocalDate closedAt;
    private LocalDateTime createdAt;
    private String requirements;
    private String positionTitle;

    public OpenVacancy() {
    }

    public OpenVacancy(int idOpenVacancy, int idEmployer, int idProfession, String vacancyStatus,
                       String description, BigDecimal salaryFrom, BigDecimal salaryTo, LocalDate closedAt,
                       LocalDateTime createdAt, String requirements, String positionTitle) {
        this.idOpenVacancy = idOpenVacancy;
        this.idEmployer = idEmployer;
        this.idProfession = idProfession;
        this.vacancyStatus = vacancyStatus;
        this.description = description;
        this.salaryFrom = salaryFrom;
        this.salaryTo = salaryTo;
        this.closedAt = closedAt;
        this.createdAt = createdAt;
        this.requirements = requirements;
        this.positionTitle = positionTitle;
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

    public String getVacancyStatus() {
        return vacancyStatus;
    }

    public void setVacancyStatus(String vacancyStatus) {
        this.vacancyStatus = vacancyStatus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public LocalDate getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDate closedAt) {
        this.closedAt = closedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }
}
