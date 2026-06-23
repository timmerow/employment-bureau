package ru.course.employmentbureau.service;

public class UserAdminResult {
    private final boolean success;
    private final String message;

    public UserAdminResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
