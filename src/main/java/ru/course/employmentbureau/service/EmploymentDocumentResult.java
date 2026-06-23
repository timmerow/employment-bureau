package ru.course.employmentbureau.service;

public class EmploymentDocumentResult {
    private final boolean success;
    private final String message;

    public EmploymentDocumentResult(boolean success, String message) {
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
