package ru.course.employmentbureau.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EmploymentDocumentTableRow {
    private int idEmploymentDocument;
    private LocalDate registrationDate;
    private BigDecimal commissionAmount;
    private String positionTitle;
    private int idApplication;
    private String organizationName;
    private String applicantFullName;
    private String professionName;
    private int idOpenVacancy;

    public EmploymentDocumentTableRow() {
    }

    public EmploymentDocumentTableRow(int idEmploymentDocument, LocalDate registrationDate,
                                      BigDecimal commissionAmount, String positionTitle, int idApplication,
                                      String organizationName, String applicantFullName, String professionName,
                                      int idOpenVacancy) {
        this.idEmploymentDocument = idEmploymentDocument;
        this.registrationDate = registrationDate;
        this.commissionAmount = commissionAmount;
        this.positionTitle = positionTitle;
        this.idApplication = idApplication;
        this.organizationName = organizationName;
        this.applicantFullName = applicantFullName;
        this.professionName = professionName;
        this.idOpenVacancy = idOpenVacancy;
    }

    public int getIdEmploymentDocument() {
        return idEmploymentDocument;
    }

    public void setIdEmploymentDocument(int idEmploymentDocument) {
        this.idEmploymentDocument = idEmploymentDocument;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount) {
        this.commissionAmount = commissionAmount;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public int getIdApplication() {
        return idApplication;
    }

    public void setIdApplication(int idApplication) {
        this.idApplication = idApplication;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getApplicantFullName() {
        return applicantFullName;
    }

    public void setApplicantFullName(String applicantFullName) {
        this.applicantFullName = applicantFullName;
    }

    public String getProfessionName() {
        return professionName;
    }

    public void setProfessionName(String professionName) {
        this.professionName = professionName;
    }

    public int getIdOpenVacancy() {
        return idOpenVacancy;
    }

    public void setIdOpenVacancy(int idOpenVacancy) {
        this.idOpenVacancy = idOpenVacancy;
    }
}
