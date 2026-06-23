package ru.course.employmentbureau.model;

public class ApplicationTableRow {
    private int idApplication;
    private String applicationStatus;
    private int idOpenVacancy;
    private String organizationName;
    private String positionTitle;
    private String professionName;
    private int idApplicant;
    private String applicantFullName;
    private String qualification;
    private String email;
    private String phone;

    public ApplicationTableRow() {
    }

    public ApplicationTableRow(int idApplication, String applicationStatus, int idOpenVacancy,
                               String organizationName, String positionTitle, String professionName,
                               int idApplicant, String applicantFullName, String qualification,
                               String email, String phone) {
        this.idApplication = idApplication;
        this.applicationStatus = applicationStatus;
        this.idOpenVacancy = idOpenVacancy;
        this.organizationName = organizationName;
        this.positionTitle = positionTitle;
        this.professionName = professionName;
        this.idApplicant = idApplicant;
        this.applicantFullName = applicantFullName;
        this.qualification = qualification;
        this.email = email;
        this.phone = phone;
    }

    public int getIdApplication() {
        return idApplication;
    }

    public void setIdApplication(int idApplication) {
        this.idApplication = idApplication;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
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

    public int getIdApplicant() {
        return idApplicant;
    }

    public void setIdApplicant(int idApplicant) {
        this.idApplicant = idApplicant;
    }

    public String getApplicantFullName() {
        return applicantFullName;
    }

    public void setApplicantFullName(String applicantFullName) {
        this.applicantFullName = applicantFullName;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
