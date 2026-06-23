package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.AdminReportData;
import ru.course.employmentbureau.model.ApplicantReportData;
import ru.course.employmentbureau.model.EmployerReportData;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ReportService;

public class ReportController {
    private final ReportService reportService;

    public ReportController(User currentUser) {
        reportService = new ReportService(currentUser);
    }

    public AdminReportData loadAdminReport() {
        return reportService.loadAdminReport();
    }

    public EmployerReportData loadEmployerReport() {
        return reportService.loadEmployerReport();
    }

    public ApplicantReportData loadApplicantReport() {
        return reportService.loadApplicantReport();
    }

    public String getRoleName() {
        return reportService.getRoleName();
    }
}
