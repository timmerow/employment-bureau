package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ApplicantDao;
import ru.course.employmentbureau.dao.ApplicationDao;
import ru.course.employmentbureau.dao.EmployerDao;
import ru.course.employmentbureau.dao.EmploymentDocumentDao;
import ru.course.employmentbureau.dao.OpenVacancyDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.Application;
import ru.course.employmentbureau.model.ConfirmedApplicationRow;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.EmploymentDocument;
import ru.course.employmentbureau.model.EmploymentDocumentTableRow;
import ru.course.employmentbureau.model.OpenVacancy;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmploymentDocumentService {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String ADMIN_ROLE_OLD = "РђРґРјРёРЅРёСЃС‚СЂР°С‚РѕСЂ";
    private static final String EMPLOYER_ROLE_OLD = "Р Р°Р±РѕС‚РѕРґР°С‚РµР»СЊ";
    private static final String APPLICANT_ROLE_OLD = "РЎРѕРёСЃРєР°С‚РµР»СЊ";
    private static final String APPROVED_STATUS = "Подтвержден";
    private static final String APPROVED_STATUS_OLD = "РџРѕРґС‚РІРµСЂР¶РґРµРЅ";

    private final User currentUser;
    private final EmploymentDocumentDao employmentDocumentDao;
    private final ApplicationDao applicationDao;
    private final ApplicantDao applicantDao;
    private final EmployerDao employerDao;
    private final OpenVacancyDao openVacancyDao;
    private final RoleDao roleDao;

    public EmploymentDocumentService(User currentUser) {
        this(currentUser, new EmploymentDocumentDao(), new ApplicationDao(), new ApplicantDao(),
                new EmployerDao(), new OpenVacancyDao(), new RoleDao());
    }

    public EmploymentDocumentService(User currentUser, EmploymentDocumentDao employmentDocumentDao,
                                     ApplicationDao applicationDao, ApplicantDao applicantDao,
                                     EmployerDao employerDao, OpenVacancyDao openVacancyDao, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.employmentDocumentDao = employmentDocumentDao;
        this.applicationDao = applicationDao;
        this.applicantDao = applicantDao;
        this.employerDao = employerDao;
        this.openVacancyDao = openVacancyDao;
        this.roleDao = roleDao;
    }

    public List<EmploymentDocumentTableRow> findDocumentsForCurrentUser() {
        String role = getRoleName();

        try {
            if (isAdmin(role)) {
                return employmentDocumentDao.findAllForView();
            }

            if (isEmployer(role)) {
                Employer employer = employerDao.findByUserId(currentUser.getIdUser());
                if (employer == null) {
                    return new ArrayList<>();
                }
                return employmentDocumentDao.findByEmployerIdForView(employer.getIdEmployer());
            }

            if (isApplicant(role)) {
                Applicant applicant = applicantDao.findByUserId(currentUser.getIdUser());
                if (applicant == null) {
                    return new ArrayList<>();
                }
                return employmentDocumentDao.findByApplicantIdForView(applicant.getIdApplicant());
            }
        } catch (SQLException exception) {
            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    public List<ConfirmedApplicationRow> findConfirmedApplicationsWithoutDocument() {
        if (!isAdmin(getRoleName())) {
            return new ArrayList<>();
        }

        try {
            return applicationDao.findConfirmedWithoutDocumentForAdminView();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public EmploymentDocumentResult createDocument(ConfirmedApplicationRow confirmedApplication,
                                                   String positionTitle, String commissionText) {
        if (!isAdmin(getRoleName())) {
            return new EmploymentDocumentResult(false, "Создавать документы может только администратор.");
        }

        if (confirmedApplication == null) {
            return new EmploymentDocumentResult(false, "Выберите подтверждённый отклик.");
        }

        String cleanPositionTitle = trim(positionTitle);
        if (cleanPositionTitle.isEmpty()) {
            return new EmploymentDocumentResult(false, "Укажите должность.");
        }

        BigDecimal commissionAmount = parseCommission(commissionText);
        if (commissionAmount == null || commissionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return new EmploymentDocumentResult(false, "Комиссионные должны быть больше нуля.");
        }

        try {
            Application application = applicationDao.findById(confirmedApplication.getIdApplication());
            if (application == null) {
                return new EmploymentDocumentResult(false, "Отклик не найден.");
            }

            if (!isApprovedStatus(application.getApplicationStatus())) {
                return new EmploymentDocumentResult(false, "Документ можно создать только по подтверждённому отклику.");
            }

            if (employmentDocumentDao.existsByApplicationId(application.getIdApplication())) {
                return new EmploymentDocumentResult(false, "По этому отклику уже создан документ.");
            }

            OpenVacancy vacancy = openVacancyDao.findById(application.getIdOpenVacancy());
            if (vacancy == null) {
                return new EmploymentDocumentResult(false, "Вакансия по отклику не найдена.");
            }

            return createDocumentInTransaction(application, cleanPositionTitle, commissionAmount);
        } catch (SQLException exception) {
            return new EmploymentDocumentResult(false, "Не удалось создать документ трудоустройства.");
        }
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

    private EmploymentDocumentResult createDocumentInTransaction(Application application, String positionTitle,
                                                                 BigDecimal commissionAmount) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);

            Application actualApplication = applicationDao.findById(application.getIdApplication());
            if (actualApplication == null || !isApprovedStatus(actualApplication.getApplicationStatus())) {
                connection.rollback();
                return new EmploymentDocumentResult(false, "Отклик больше не подходит для создания документа.");
            }

            if (employmentDocumentDao.existsByApplicationId(actualApplication.getIdApplication())) {
                connection.rollback();
                return new EmploymentDocumentResult(false, "По этому отклику уже создан документ.");
            }

            EmploymentDocument document = new EmploymentDocument();
            document.setIdApplication(actualApplication.getIdApplication());
            document.setRegistrationDate(LocalDate.now());
            document.setCommissionAmount(commissionAmount);
            document.setPositionTitle(positionTitle);

            int documentId = employmentDocumentDao.create(document, connection);
            boolean vacancyClosed = openVacancyDao.closeVacancy(actualApplication.getIdOpenVacancy(), connection);
            boolean pendingRejected = applicationDao.rejectPendingByVacancyExceptApplication(
                    actualApplication.getIdOpenVacancy(),
                    actualApplication.getIdApplication(),
                    connection
            );

            if (documentId > 0 && vacancyClosed && pendingRejected) {
                connection.commit();
                return new EmploymentDocumentResult(true, "Документ трудоустройства создан.");
            }

            connection.rollback();
            return new EmploymentDocumentResult(false, "Документ не создан.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private BigDecimal parseCommission(String commissionText) {
        String value = trim(commissionText).replace(',', '.');
        if (value.isEmpty()) {
            return null;
        }

        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return null;
        }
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

    private boolean isApprovedStatus(String status) {
        return APPROVED_STATUS.equals(status) || APPROVED_STATUS_OLD.equals(status);
    }

    private String trim(String value) {
        if (value == null) {
            return "";
        }

        return value.trim();
    }
}
