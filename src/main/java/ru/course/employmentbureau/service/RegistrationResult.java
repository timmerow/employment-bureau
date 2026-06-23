package ru.course.employmentbureau.service;

import ru.course.employmentbureau.model.User;

public class RegistrationResult {
    private final boolean success;
    private final String message;
    private final User user;

    public RegistrationResult(boolean success, String message, User user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }
}
