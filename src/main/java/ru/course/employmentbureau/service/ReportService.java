package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ApplicantDao;
import ru.course.employmentbureau.dao.EmployerDao;
import ru.course.employmentbureau.dao.EmploymentDocumentDao;
import ru.course.employmentbureau.dao.OpenVacancyDao;
import ru.course.employmentbureau.dao.ReportDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.model.AdminReportData;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.ApplicantReportData;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.EmployerReportData;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.StatusCountRow;
import ru.course.employmentbureau.model.User;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportService {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String ADMIN_ROLE_OLD = "РђРґРјРёРЅРёСЃС‚СЂР°С‚РѕСЂ";
    private static final String EMPLOYER_ROLE_OLD = "Р Р°Р±РѕС‚РѕРґР°С‚РµР»СЊ";
    private static final String APPLICANT_ROLE_OLD = "РЎРѕРёСЃРєР°С‚РµР»СЊ";
    private static final String OPEN_STATUS = "Открыта";
    private static final String CLOSED_STATUS = "Закрыта";
    private static final String WAITING_STATUS = "Ожидает решения";
    private static final String APPROVED_STATUS = "Подтвержден";
    private static final String REJECTED_STATUS = "Отклонен";

    private final User currentUser;
    private final ReportDao reportDao;
    private final OpenVacancyDao openVacancyDao;
    private final EmploymentDocumentDao employmentDocumentDao;
    private final EmployerDao employerDao;
    private final ApplicantDao applicantDao;
    private final RoleDao roleDao;

    public ReportService(User currentUser) {
        this(currentUser, new ReportDao(), new OpenVacancyDao(), new EmploymentDocumentDao(),
                new EmployerDao(), new ApplicantDao(), new RoleDao());
    }

    public ReportService(User currentUser, ReportDao reportDao, OpenVacancyDao openVacancyDao,
                         EmploymentDocumentDao employmentDocumentDao, EmployerDao employerDao,
                         ApplicantDao applicantDao, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.reportDao = reportDao;
        this.openVacancyDao = openVacancyDao;
        this.employmentDocumentDao = employmentDocumentDao;
        this.employerDao = employerDao;
        this.applicantDao = applicantDao;
        this.roleDao = roleDao;
    }

    public AdminReportData loadAdminReport() {
        AdminReportData data = new AdminReportData();
        if (!isAdmin(getRoleName())) {
            return data;
        }

        try {
            data.setOpenVacancies(openVacancyDao.findOpenForApplicantView());
            data.setEmploymentDocuments(employmentDocumentDao.findAllForView());
            data.setTotalCommissionAmount(zeroIfNull(reportDao.getTotalCommissionAmount()));
            data.setVacancyStatusCounts(buildVacancyStatusCounts());
            data.setApplicationStatusCounts(buildApplicationStatusCountsForAdmin());
        } catch (SQLException exception) {
            return new AdminReportData();
        }

        return data;
    }

    public EmployerReportData loadEmployerReport() {
        EmployerReportData data = new EmployerReportData();
        if (!isEmployer(getRoleName())) {
            return data;
        }

        try {
            Employer employer = employerDao.findByUserId(currentUser.getIdUser());
            if (employer == null) {
                return data;
            }

            int openCount = reportDao.countVacanciesByStatusAndEmployerId(OPEN_STATUS, employer.getIdEmployer());
            int closedCount = reportDao.countVacanciesByStatusAndEmployerId(CLOSED_STATUS, employer.getIdEmployer());
            data.setOpenVacancyCount(openCount);
            data.setClosedVacancyCount(closedCount);
            data.setVacancyCount(openCount + closedCount);
            data.setApplicationCount(reportDao.countApplicationsByEmployerId(employer.getIdEmployer()));
            data.setTotalCommissionAmount(zeroIfNull(
                    reportDao.getTotalCommissionAmountByEmployerId(employer.getIdEmployer())
            ));
        } catch (SQLException exception) {
            return new EmployerReportData();
        }

        return data;
    }

    public ApplicantReportData loadApplicantReport() {
        ApplicantReportData data = new ApplicantReportData();
        if (!isApplicant(getRoleName())) {
            return data;
        }

        try {
            Applicant applicant = applicantDao.findByUserId(currentUser.getIdUser());
            if (applicant == null) {
                return data;
            }

            List<StatusCountRow> applicationStatusCounts = buildApplicationStatusCountsForApplicant(
                    applicant.getIdApplicant()
            );
            data.setApplicationStatusCounts(applicationStatusCounts);
            data.setApplicationCount(sumCounts(applicationStatusCounts));
            data.setDocumentCount(reportDao.countDocumentsByApplicantId(applicant.getIdApplicant()));
        } catch (SQLException exception) {
            return new ApplicantReportData();
        }

        return data;
    }

    public String getRoleName() {
        try {
            Role role = roleDao.findById(currentUser.getIdRole());
            if (role != null) {
                return role.getRoleName();
            }
        } catch (SQLException exception) {
            return "";
        }

        return "";
    }

    private List<StatusCountRow> buildVacancyStatusCounts() throws SQLException {
        List<StatusCountRow> rows = new ArrayList<>();
        rows.add(new StatusCountRow(OPEN_STATUS, reportDao.countVacanciesByStatus(OPEN_STATUS)));
        rows.add(new StatusCountRow(CLOSED_STATUS, reportDao.countVacanciesByStatus(CLOSED_STATUS)));
        return rows;
    }

    private List<StatusCountRow> buildApplicationStatusCountsForAdmin() throws SQLException {
        List<StatusCountRow> rows = new ArrayList<>();
        rows.add(new StatusCountRow(WAITING_STATUS, reportDao.countApplicationsByStatus(WAITING_STATUS)));
        rows.add(new StatusCountRow(APPROVED_STATUS, reportDao.countApplicationsByStatus(APPROVED_STATUS)));
        rows.add(new StatusCountRow(REJECTED_STATUS, reportDao.countApplicationsByStatus(REJECTED_STATUS)));
        return rows;
    }

    private List<StatusCountRow> buildApplicationStatusCountsForApplicant(int idApplicant) throws SQLException {
        List<StatusCountRow> rows = new ArrayList<>();
        rows.add(new StatusCountRow(
                WAITING_STATUS,
                reportDao.countApplicationsByStatusAndApplicantId(WAITING_STATUS, idApplicant)
        ));
        rows.add(new StatusCountRow(
                APPROVED_STATUS,
                reportDao.countApplicationsByStatusAndApplicantId(APPROVED_STATUS, idApplicant)
        ));
        rows.add(new StatusCountRow(
                REJECTED_STATUS,
                reportDao.countApplicationsByStatusAndApplicantId(REJECTED_STATUS, idApplicant)
        ));
        return rows;
    }

    private int sumCounts(List<StatusCountRow> rows) {
        int total = 0;
        for (StatusCountRow row : rows) {
            total += row.getCount();
        }
        return total;
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }

        return value;
    }

    private boolean isAdmin(String role) {
        return ADMIN_ROLE.equals(role) || ADMIN_ROLE_OLD.equals(role);
    }

    private boolean isEmployer(String role) {
        return EMPLOYER_ROLE.equals(role) || EMPLOYER_ROLE_OLD.equals(role);
    }

    private boolean isApplicant(String role) {
        return APPLICANT_ROLE.equals(role) || APPLICANT_ROLE_OLD.equals(role);
    }
}
