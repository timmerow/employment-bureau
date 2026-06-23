package ru.course.employmentbureau.model;

public class ApplicantTableRow {
    private int idApplicant;
    private int idUser;
    private String login;
    private String accountStatus;
    private String lastName;
    private String firstName;
    private String patronymic;
    private String phone;
    private String email;
    private String resume;
    private String qualification;
    private String professions;

    public ApplicantTableRow() {
    }

    public ApplicantTableRow(int idApplicant, int idUser, String login, String accountStatus, String lastName,
                             String firstName, String patronymic, String phone, String email,
                             String resume, String qualification, String professions) {
        this.idApplicant = idApplicant;
        this.idUser = idUser;
        this.login = login;
        this.accountStatus = accountStatus;
        this.lastName = lastName;
        this.firstName = firstName;
        this.patronymic = patronymic;
        this.phone = phone;
        this.email = email;
        this.resume = resume;
        this.qualification = qualification;
        this.professions = professions;
    }

    public int getIdApplicant() {
        return idApplicant;
    }

    public void setIdApplicant(int idApplicant) {
        this.idApplicant = idApplicant;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getPatronymic() {
        return patronymic;
    }

    public void setPatronymic(String patronymic) {
        this.patronymic = patronymic;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getProfessions() {
        return professions;
    }

    public void setProfessions(String professions) {
        this.professions = professions;
    }
}
