package service;

import dao.ActivityTypeDao;
import dao.EmployerDao;
import dao.OpenVacancyDao;
import dao.ProfessionDao;
import dao.RoleDao;
import model.ActivityType;
import model.Employer;
import model.EmployerTableRow;
import model.OpenVacancy;
import model.Profession;
import model.Role;
import model.User;
import model.VacancyTableRow;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VacancyService {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String OPEN_STATUS = "Открыта";
    private static final String CLOSED_STATUS = "Закрыта";

    private final User currentUser;
    private final OpenVacancyDao openVacancyDao;
    private final EmployerDao employerDao;
    private final ProfessionDao professionDao;
    private final ActivityTypeDao activityTypeDao;
    private final RoleDao roleDao;

    public VacancyService(User currentUser) {
        this(currentUser, new OpenVacancyDao(), new EmployerDao(), new ProfessionDao(), new ActivityTypeDao(),
                new RoleDao());
    }

    public VacancyService(User currentUser, OpenVacancyDao openVacancyDao, EmployerDao employerDao,
                          ProfessionDao professionDao, ActivityTypeDao activityTypeDao, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.openVacancyDao = openVacancyDao;
        this.employerDao = employerDao;
        this.professionDao = professionDao;
        this.activityTypeDao = activityTypeDao;
        this.roleDao = roleDao;
    }

    public List<VacancyTableRow> findVacanciesForCurrentUser() {
        return findVacanciesForCurrentUser(0);
    }

    public List<VacancyTableRow> findVacanciesForCurrentUser(int idActivityType) {
        String role = getRoleName();

        try {
            if (ADMIN_ROLE.equals(role)) {
                return openVacancyDao.findAllForView();
            }

            if (EMPLOYER_ROLE.equals(role)) {
                Employer employer = employerDao.findByUserId(currentUser.getIdUser());
                if (employer == null) {
                    return new ArrayList<>();
                }
                return openVacancyDao.findByEmployerIdForView(employer.getIdEmployer());
            }

            if (APPLICANT_ROLE.equals(role)) {
                if (idActivityType > 0) {
                    return openVacancyDao.findOpenForApplicantViewByActivityType(idActivityType);
                }
                return openVacancyDao.findOpenForApplicantView();
            }
        } catch (SQLException exception) {
            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    public List<ActivityType> findAllActivityTypes() {
        try {
            return activityTypeDao.findAll();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public List<Profession> findAllProfessions() {
        try {
            return professionDao.findAll();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public List<EmployerTableRow> findAllEmployers() {
        if (!ADMIN_ROLE.equals(getRoleName())) {
            return new ArrayList<>();
        }

        try {
            return employerDao.findAllForAdminView();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public VacancyResult create(OpenVacancy vacancy) {
        String role = getRoleName();
        if (APPLICANT_ROLE.equals(role)) {
            return new VacancyResult(false, "Соискатель не может добавлять вакансии.");
        }

        VacancyResult accessResult = fillEmployerForCreate(vacancy, role);
        if (!accessResult.isSuccess()) {
            return accessResult;
        }

        vacancy.setVacancyStatus(OPEN_STATUS);
        vacancy.setClosedAt(null);

        VacancyResult validationResult = validateVacancy(vacancy);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            openVacancyDao.create(vacancy);
            return new VacancyResult(true, "Вакансия добавлена.");
        } catch (SQLException exception) {
            return new VacancyResult(false, "Не удалось добавить вакансию.");
        }
    }

    public VacancyResult update(VacancyTableRow selectedVacancy, OpenVacancy vacancy) {
        String role = getRoleName();
        if (APPLICANT_ROLE.equals(role)) {
            return new VacancyResult(false, "Соискатель не может изменять вакансии.");
        }

        if (selectedVacancy == null) {
            return new VacancyResult(false, "Выберите вакансию.");
        }

        try {
            OpenVacancy savedVacancy = openVacancyDao.findById(selectedVacancy.getIdOpenVacancy());
            if (savedVacancy == null) {
                return new VacancyResult(false, "Вакансия не найдена.");
            }

            VacancyResult accessResult = checkUpdateAccess(savedVacancy, vacancy, role);
            if (!accessResult.isSuccess()) {
                return accessResult;
            }

            vacancy.setIdOpenVacancy(savedVacancy.getIdOpenVacancy());
            vacancy.setVacancyStatus(savedVacancy.getVacancyStatus());
            vacancy.setClosedAt(savedVacancy.getClosedAt());
            vacancy.setCreatedAt(savedVacancy.getCreatedAt());

            VacancyResult validationResult = validateVacancy(vacancy);
            if (!validationResult.isSuccess()) {
                return validationResult;
            }

            if (openVacancyDao.update(vacancy)) {
                return new VacancyResult(true, "Вакансия изменена.");
            }
        } catch (SQLException exception) {
            return new VacancyResult(false, "Не удалось изменить вакансию.");
        }

        return new VacancyResult(false, "Вакансия не изменена.");
    }

    public VacancyResult closeVacancy(VacancyTableRow vacancy) {
        String role = getRoleName();
        if (APPLICANT_ROLE.equals(role)) {
            return new VacancyResult(false, "Соискатель не может закрывать вакансии.");
        }

        if (vacancy == null) {
            return new VacancyResult(false, "Выберите вакансию.");
        }

        try {
            if (EMPLOYER_ROLE.equals(role) && !canEmployerUseVacancy(vacancy.getIdOpenVacancy())) {
                return new VacancyResult(false, "Нет доступа к чужой вакансии.");
            }

            if (CLOSED_STATUS.equals(vacancy.getVacancyStatus())) {
                return new VacancyResult(false, "Вакансия уже закрыта.");
            }

            if (openVacancyDao.closeVacancy(vacancy.getIdOpenVacancy())) {
                return new VacancyResult(true, "Вакансия закрыта.");
            }
        } catch (SQLException exception) {
            return new VacancyResult(false, "Не удалось закрыть вакансию.");
        }

        return new VacancyResult(false, "Вакансия не закрыта.");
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

    private VacancyResult fillEmployerForCreate(OpenVacancy vacancy, String role) {
        try {
            if (EMPLOYER_ROLE.equals(role)) {
                Employer employer = employerDao.findByUserId(currentUser.getIdUser());
                if (employer == null) {
                    return new VacancyResult(false, "Организация работодателя не найдена.");
                }
                vacancy.setIdEmployer(employer.getIdEmployer());
            } else if (ADMIN_ROLE.equals(role) && vacancy.getIdEmployer() <= 0) {
                return new VacancyResult(false, "Выберите работодателя.");
            } else if (!ADMIN_ROLE.equals(role)) {
                return new VacancyResult(false, "Нет доступа к разделу вакансий.");
            }
        } catch (SQLException exception) {
            return new VacancyResult(false, "Не удалось проверить работодателя.");
        }

        return new VacancyResult(true, "");
    }

    private VacancyResult checkUpdateAccess(OpenVacancy savedVacancy, OpenVacancy vacancy, String role)
            throws SQLException {
        if (ADMIN_ROLE.equals(role)) {
            if (vacancy.getIdEmployer() <= 0) {
                return new VacancyResult(false, "Выберите работодателя.");
            }
            return new VacancyResult(true, "");
        }

        if (EMPLOYER_ROLE.equals(role)) {
            Employer employer = employerDao.findByUserId(currentUser.getIdUser());
            if (employer == null || savedVacancy.getIdEmployer() != employer.getIdEmployer()
                    || !openVacancyDao.belongsToEmployer(savedVacancy.getIdOpenVacancy(), employer.getIdEmployer())) {
                return new VacancyResult(false, "Нет доступа к чужой вакансии.");
            }
            vacancy.setIdEmployer(employer.getIdEmployer());
            return new VacancyResult(true, "");
        }

        return new VacancyResult(false, "Нет доступа к разделу вакансий.");
    }

    private boolean canEmployerUseVacancy(int idOpenVacancy) throws SQLException {
        Employer employer = employerDao.findByUserId(currentUser.getIdUser());
        return employer != null && openVacancyDao.belongsToEmployer(idOpenVacancy, employer.getIdEmployer());
    }

    private VacancyResult validateVacancy(OpenVacancy vacancy) {
        if (vacancy.getIdEmployer() <= 0) {
            return new VacancyResult(false, "Выберите работодателя.");
        }

        if (vacancy.getIdProfession() <= 0) {
            return new VacancyResult(false, "Выберите профессию.");
        }

        vacancy.setPositionTitle(clean(vacancy.getPositionTitle()));
        vacancy.setDescription(emptyToNull(vacancy.getDescription()));
        vacancy.setRequirements(emptyToNull(vacancy.getRequirements()));

        if (vacancy.getPositionTitle().isEmpty()) {
            return new VacancyResult(false, "Введите должность.");
        }

        if (!OPEN_STATUS.equals(vacancy.getVacancyStatus()) && !CLOSED_STATUS.equals(vacancy.getVacancyStatus())) {
            return new VacancyResult(false, "Некорректный статус вакансии.");
        }

        if (isNegative(vacancy.getSalaryFrom()) || isNegative(vacancy.getSalaryTo())) {
            return new VacancyResult(false, "Зарплата не может быть отрицательной.");
        }

        if (vacancy.getSalaryFrom() != null && vacancy.getSalaryTo() != null
                && vacancy.getSalaryFrom().compareTo(vacancy.getSalaryTo()) > 0) {
            return new VacancyResult(false, "Зарплата от не может быть больше зарплаты до.");
        }

        return new VacancyResult(true, "");
    }

    private boolean isNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }

    private String emptyToNull(String value) {
        String cleanValue = clean(value);
        if (cleanValue.isEmpty()) {
            return null;
        }

        return cleanValue;
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }

        return value.trim();
    }
}
