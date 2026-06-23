package ru.course.employmentbureau.model;

public class Application {
    private int idApplication;
    private int idApplicant;
    private int idOpenVacancy;
    private String applicationStatus;

    public Application() {
    }

    public Application(int idApplication, int idApplicant, int idOpenVacancy, String applicationStatus) {
        this.idApplication = idApplication;
        this.idApplicant = idApplicant;
        this.idOpenVacancy = idOpenVacancy;
        this.applicationStatus = applicationStatus;
    }

    public int getIdApplication() {
        return idApplication;
    }

    public void setIdApplication(int idApplication) {
        this.idApplication = idApplication;
    }

    public int getIdApplicant() {
        return idApplicant;
    }

    public void setIdApplicant(int idApplicant) {
        this.idApplicant = idApplicant;
    }

    public int getIdOpenVacancy() {
        return idOpenVacancy;
    }

    public void setIdOpenVacancy(int idOpenVacancy) {
        this.idOpenVacancy = idOpenVacancy;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }
}
