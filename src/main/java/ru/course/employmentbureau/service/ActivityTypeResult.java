package ru.course.employmentbureau.service;

public class ActivityTypeResult {
    private final boolean success;
    private final String message;

    public ActivityTypeResult(boolean success, String message) {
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
