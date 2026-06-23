package ru.course.employmentbureau.model;

public class Profession {
    private int idProfession;
    private String professionName;

    public Profession() {
    }

    public Profession(int idProfession, String professionName) {
        this.idProfession = idProfession;
        this.professionName = professionName;
    }

    public int getIdProfession() {
        return idProfession;
    }

    public void setIdProfession(int idProfession) {
        this.idProfession = idProfession;
    }

    public String getProfessionName() {
        return professionName;
    }

    public void setProfessionName(String professionName) {
        this.professionName = professionName;
    }
}
