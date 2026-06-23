package ru.course.employmentbureau.service;

public class ProfessionResult {
    private final boolean success;
    private final String message;

    public ProfessionResult(boolean success, String message) {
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
