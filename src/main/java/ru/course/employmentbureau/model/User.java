package ru.course.employmentbureau.model;

import java.time.LocalDateTime;

public class User {
    private int idUser;
    private int idRole;
    private String login;
    private LocalDateTime createdAt;
    private String accountStatus;
    private LocalDateTime updatedAt;
    private String passwordHash;

    public User() {
    }

    public User(int idUser, int idRole, String login, LocalDateTime createdAt, String accountStatus,
                LocalDateTime updatedAt, String passwordHash) {
        this.idUser = idUser;
        this.idRole = idRole;
        this.login = login;
        this.createdAt = createdAt;
        this.accountStatus = accountStatus;
        this.updatedAt = updatedAt;
        this.passwordHash = passwordHash;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public int getIdRole() {
        return idRole;
    }

    public void setIdRole(int idRole) {
        this.idRole = idRole;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
