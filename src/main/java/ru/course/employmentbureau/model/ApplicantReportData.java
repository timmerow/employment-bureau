package ru.course.employmentbureau.model;

import java.util.ArrayList;
import java.util.List;

public class ApplicantReportData {
    private int applicationCount;
    private List<StatusCountRow> applicationStatusCounts = new ArrayList<>();
    private int documentCount;

    public ApplicantReportData() {
    }

    public int getApplicationCount() {
        return applicationCount;
    }

    public void setApplicationCount(int applicationCount) {
        this.applicationCount = applicationCount;
    }

    public List<StatusCountRow> getApplicationStatusCounts() {
        return applicationStatusCounts;
    }

    public void setApplicationStatusCounts(List<StatusCountRow> applicationStatusCounts) {
        this.applicationStatusCounts = applicationStatusCounts;
    }

    public int getDocumentCount() {
        return documentCount;
    }

    public void setDocumentCount(int documentCount) {
        this.documentCount = documentCount;
    }
}
