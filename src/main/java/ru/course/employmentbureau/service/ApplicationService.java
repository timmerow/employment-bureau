package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ApplicantDao;
import ru.course.employmentbureau.dao.ApplicationDao;
import ru.course.employmentbureau.dao.EmployerDao;
import ru.course.employmentbureau.dao.OpenVacancyDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.Application;
import ru.course.employmentbureau.model.ApplicationTableRow;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.OpenVacancy;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.VacancyTableRow;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplicationService {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String WAITING_STATUS = "Ожидает решения";
    private static final String APPROVED_STATUS = "Подтвержден";
    private static final String REJECTED_STATUS = "Отклонен";
    private static final String OPEN_VACANCY_STATUS = "Открыта";

    private final User currentUser;
    private final ApplicationDao applicationDao;
    private final ApplicantDao applicantDao;
    private final EmployerDao employerDao;
    private final OpenVacancyDao openVacancyDao;
    private final RoleDao roleDao;

    public ApplicationService(User currentUser) {
        this(currentUser, new ApplicationDao(), new ApplicantDao(), new EmployerDao(),
                new OpenVacancyDao(), new RoleDao());
    }

    public ApplicationService(User currentUser, ApplicationDao applicationDao, ApplicantDao applicantDao,
                              EmployerDao employerDao, OpenVacancyDao openVacancyDao, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.applicationDao = applicationDao;
        this.applicantDao = applicantDao;
        this.employerDao = employerDao;
        this.openVacancyDao = openVacancyDao;
        this.roleDao = roleDao;
    }

    public List<ApplicationTableRow> findApplicationsForCurrentUser() {
        String role = getRoleName();

        try {
            if (ADMIN_ROLE.equals(role)) {
                return applicationDao.findAllForView();
            }

            if (EMPLOYER_ROLE.equals(role)) {
                Employer employer = employerDao.findByUserId(currentUser.getIdUser());
                if (employer == null) {
                    return new ArrayList<>();
                }
                return applicationDao.findByEmployerIdForView(employer.getIdEmployer());
            }

            if (APPLICANT_ROLE.equals(role)) {
                Applicant applicant = applicantDao.findByUserId(currentUser.getIdUser());
                if (applicant == null) {
                    return new ArrayList<>();
                }
                return applicationDao.findByApplicantIdForView(applicant.getIdApplicant());
            }
        } catch (SQLException exception) {
            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    public List<VacancyTableRow> findOpenVacanciesForApplicant() {
        if (!APPLICANT_ROLE.equals(getRoleName())) {
            return new ArrayList<>();
        }

        try {
            return openVacancyDao.findOpenForApplicantView();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public ApplicationResult createApplication(VacancyTableRow vacancy) {
        if (!APPLICANT_ROLE.equals(getRoleName())) {
            return new ApplicationResult(false, "Только соискатель может создавать отклики.");
        }

        if (vacancy == null) {
            return new ApplicationResult(false, "Выберите открытую вакансию.");
        }

        try {
            Applicant applicant = applicantDao.findByUserId(currentUser.getIdUser());
            if (applicant == null) {
                return new ApplicationResult(false, "Профиль соискателя не найден.");
            }

            OpenVacancy openVacancy = openVacancyDao.findById(vacancy.getIdOpenVacancy());
            if (openVacancy == null) {
                return new ApplicationResult(false, "Вакансия не найдена.");
            }

            if (!OPEN_VACANCY_STATUS.equals(openVacancy.getVacancyStatus())) {
                return new ApplicationResult(false, "Нельзя откликнуться на закрытую вакансию.");
            }

            if (applicationDao.hasActiveApplication(applicant.getIdApplicant(), openVacancy.getIdOpenVacancy())) {
                return new ApplicationResult(false, "У вас уже есть активный отклик на эту вакансию.");
            }

            Application application = new Application();
            application.setIdApplicant(applicant.getIdApplicant());
            application.setIdOpenVacancy(openVacancy.getIdOpenVacancy());
            application.setApplicationStatus(WAITING_STATUS);
            applicationDao.create(application);
            return new ApplicationResult(true, "Отклик создан.");
        } catch (SQLException exception) {
            return new ApplicationResult(false, "Не удалось создать отклик.");
        }
    }

    public ApplicationResult approveApplication(ApplicationTableRow application) {
        return updateApplicationStatus(application, APPROVED_STATUS);
    }

    public ApplicationResult rejectApplication(ApplicationTableRow application) {
        return updateApplicationStatus(application, REJECTED_STATUS);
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

    private ApplicationResult updateApplicationStatus(ApplicationTableRow selectedApplication, String newStatus) {
        if (!EMPLOYER_ROLE.equals(getRoleName())) {
            return new ApplicationResult(false, "Только работодатель может обрабатывать отклики.");
        }

        if (selectedApplication == null) {
            return new ApplicationResult(false, "Выберите отклик.");
        }

        if (!isAllowedStatus(newStatus)) {
            return new ApplicationResult(false, "Некорректный статус отклика.");
        }

        try {
            Employer employer = employerDao.findByUserId(currentUser.getIdUser());
            if (employer == null) {
                return new ApplicationResult(false, "Организация работодателя не найдена.");
            }

            Application application = applicationDao.findById(selectedApplication.getIdApplication());
            if (application == null) {
                return new ApplicationResult(false, "Отклик не найден.");
            }

            if (!applicationDao.belongsToEmployer(application.getIdApplication(), employer.getIdEmployer())) {
                return new ApplicationResult(false, "Нет доступа к отклику на чужую вакансию.");
            }

            if (!WAITING_STATUS.equals(application.getApplicationStatus())) {
                return new ApplicationResult(false, "Можно обработать только отклик со статусом \"Ожидает решения\".");
            }

            if (applicationDao.updateStatus(application.getIdApplication(), newStatus)) {
                return new ApplicationResult(true, "Статус отклика изменён.");
            }
        } catch (SQLException exception) {
            return new ApplicationResult(false, "Не удалось изменить статус отклика.");
        }

        return new ApplicationResult(false, "Статус отклика не изменён.");
    }

    private boolean isAllowedStatus(String status) {
        return WAITING_STATUS.equals(status) || APPROVED_STATUS.equals(status) || REJECTED_STATUS.equals(status);
    }
}
