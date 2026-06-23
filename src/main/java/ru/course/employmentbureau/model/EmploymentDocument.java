package ru.course.employmentbureau.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EmploymentDocument {
    private int idEmploymentDocument;
    private int idApplication;
    private LocalDate registrationDate;
    private BigDecimal commissionAmount;
    private String positionTitle;

    public EmploymentDocument() {
    }

    public EmploymentDocument(int idEmploymentDocument, int idApplication, LocalDate registrationDate,
                              BigDecimal commissionAmount, String positionTitle) {
        this.idEmploymentDocument = idEmploymentDocument;
        this.idApplication = idApplication;
        this.registrationDate = registrationDate;
        this.commissionAmount = commissionAmount;
        this.positionTitle = positionTitle;
    }

    public int getIdEmploymentDocument() {
        return idEmploymentDocument;
    }

    public void setIdEmploymentDocument(int idEmploymentDocument) {
        this.idEmploymentDocument = idEmploymentDocument;
    }

    public int getIdApplication() {
        return idApplication;
    }

    public void setIdApplication(int idApplication) {
        this.idApplication = idApplication;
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
}
