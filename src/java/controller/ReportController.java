package controller;

import model.AdminReportData;
import model.ApplicantReportData;
import model.EmployerReportData;
import model.User;
import service.ReportService;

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
