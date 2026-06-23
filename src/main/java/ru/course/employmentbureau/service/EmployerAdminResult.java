package ru.course.employmentbureau.service;

public class EmployerAdminResult {
    private boolean success;
    private String message;

    public EmployerAdminResult() {
    }

    public EmployerAdminResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
