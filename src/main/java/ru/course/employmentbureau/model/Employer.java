package ru.course.employmentbureau.model;

public class Employer {
    private int idEmployer;
    private int idUser;
    private int idActivityType;
    private String organizationName;
    private String address;
    private String phone;
    private String contactPerson;

    public Employer() {
    }

    public Employer(int idEmployer, int idUser, int idActivityType, String organizationName, String address,
                    String phone, String contactPerson) {
        this.idEmployer = idEmployer;
        this.idUser = idUser;
        this.idActivityType = idActivityType;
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

    public int getIdActivityType() {
        return idActivityType;
    }

    public void setIdActivityType(int idActivityType) {
        this.idActivityType = idActivityType;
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
