package ru.course.employmentbureau.model;

public class EmployerTableRow {
    private int idEmployer;
    private int idUser;
    private String login;
    private String accountStatus;
    private String activityName;
    private String organizationName;
    private String address;
    private String phone;
    private String contactPerson;

    public EmployerTableRow() {
    }

    public EmployerTableRow(int idEmployer, int idUser, String login, String accountStatus, String activityName,
                            String organizationName, String address, String phone, String contactPerson) {
        this.idEmployer = idEmployer;
        this.idUser = idUser;
        this.login = login;
        this.accountStatus = accountStatus;
        this.activityName = activityName;
        this.organizationName = organizationName;
        this.address = address;
        this.phone = phone;
        this.contactPerson = contactPerson;
    }

    public int getIdEmployer() {
        return idEmployer;
    }

    public void setIdEmployer(int idEmployer) {
        this.idEmployer = idEmployer;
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

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }
}
