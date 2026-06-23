package ru.course.employmentbureau.model;

public class ConfirmedApplicationRow {
    private int idApplication;
    private int idOpenVacancy;
    private String organizationName;
    private String applicantFullName;
    private String positionTitle;
    private String professionName;

    public ConfirmedApplicationRow() {
    }

    public ConfirmedApplicationRow(int idApplication, int idOpenVacancy, String organizationName,
                                   String applicantFullName, String positionTitle, String professionName) {
        this.idApplication = idApplication;
        this.idOpenVacancy = idOpenVacancy;
        this.organizationName = organizationName;
        this.applicantFullName = applicantFullName;
        this.positionTitle = positionTitle;
        this.professionName = professionName;
    }

    public int getIdApplication() {
        return idApplication;
    }

    public void setIdApplication(int idApplication) {
        this.idApplication = idApplication;
    }

    public int getIdOpenVacancy() {
        return idOpenVacancy;
    }

    public void setIdOpenVacancy(int idOpenVacancy) {
        this.idOpenVacancy = idOpenVacancy;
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

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public String getProfessionName() {
        return professionName;
    }

    public void setProfessionName(String professionName) {
        this.professionName = professionName;
    }
}
