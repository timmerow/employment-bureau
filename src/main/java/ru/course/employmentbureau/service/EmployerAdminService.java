package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ActivityTypeDao;
import ru.course.employmentbureau.dao.EmployerDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.dao.UserDao;
import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.EmployerTableRow;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class EmployerAdminService {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String ACTIVE_STATUS = "Активна";
    private static final String BLOCKED_STATUS = "Заблокирована";
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\- ()]{6,20}$");

    private final User currentUser;
    private final EmployerDao employerDao;
    private final UserDao userDao;
    private final RoleDao roleDao;
    private final ActivityTypeDao activityTypeDao;
    private final PasswordUtil passwordUtil;

    public EmployerAdminService(User currentUser) {
        this(currentUser, new EmployerDao(), new UserDao(), new RoleDao(), new ActivityTypeDao(), new PasswordUtil());
    }

    public EmployerAdminService(User currentUser, EmployerDao employerDao, UserDao userDao, RoleDao roleDao,
                                ActivityTypeDao activityTypeDao, PasswordUtil passwordUtil) {
        this.currentUser = currentUser;
        this.employerDao = employerDao;
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.activityTypeDao = activityTypeDao;
        this.passwordUtil = passwordUtil;
    }

    public List<EmployerTableRow> findAllEmployers() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return employerDao.findAllForAdminView();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public List<ActivityType> findAllActivityTypes() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return activityTypeDao.findAll();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public EmployerAdminResult create(String login, String password, Employer employer) {
        String cleanLogin = clean(login);
        String cleanPassword = password == null ? "" : password;
        EmployerAdminResult validationResult = validateAccessAndUserData(cleanLogin, cleanPassword);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        validationResult = validateEmployer(employer);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (userDao.existsByLogin(cleanLogin)) {
                return new EmployerAdminResult(false, "Пользователь с таким логином уже существует.");
            }

            if (employerDao.existsByOrganizationName(employer.getOrganizationName())) {
                return new EmployerAdminResult(false, "Работодатель с таким названием уже существует.");
            }

            return createUserAndEmployer(cleanLogin, cleanPassword, employer);
        } catch (SQLException | IllegalStateException exception) {
            return new EmployerAdminResult(false, "Не удалось добавить работодателя.");
        }
    }

    public EmployerAdminResult update(EmployerTableRow selectedEmployer, Employer employer) {
        if (!isAdmin()) {
            return new EmployerAdminResult(false, "Нет доступа к разделу работодателей.");
        }

        if (selectedEmployer == null) {
            return new EmployerAdminResult(false, "Выберите работодателя.");
        }

        EmployerAdminResult validationResult = validateEmployer(employer);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (employerDao.existsByOrganizationNameExceptId(
                    employer.getOrganizationName(), selectedEmployer.getIdEmployer())) {
                return new EmployerAdminResult(false, "Работодатель с таким названием уже существует.");
            }

            employer.setIdEmployer(selectedEmployer.getIdEmployer());
            employer.setIdUser(selectedEmployer.getIdUser());
            if (employerDao.update(employer)) {
                return new EmployerAdminResult(true, "Данные работодателя изменены.");
            }
        } catch (SQLException exception) {
            return new EmployerAdminResult(false, "Не удалось изменить данные работодателя.");
        }

        return new EmployerAdminResult(false, "Данные работодателя не изменены.");
    }

    public EmployerAdminResult delete(EmployerTableRow employer) {
        if (!isAdmin()) {
            return new EmployerAdminResult(false, "Нет доступа к разделу работодателей.");
        }

        if (employer == null) {
            return new EmployerAdminResult(false, "Выберите работодателя.");
        }

        try {
            if (employerDao.hasVacancies(employer.getIdEmployer())) {
                return new EmployerAdminResult(false, "У работодателя есть вакансии, удаление запрещено.");
            }

            return deleteEmployerAndBlockUser(employer);
        } catch (SQLException exception) {
            return new EmployerAdminResult(false, "Не удалось удалить работодателя.");
        }
    }

    private EmployerAdminResult createUserAndEmployer(String login, String password, Employer employer)
            throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            Role role = roleDao.findByName(EMPLOYER_ROLE);

            if (role == null) {
                connection.rollback();
                return new EmployerAdminResult(false, "Роль работодателя не найдена в базе данных.");
            }

            User user = new User();
            user.setIdRole(role.getIdRole());
            user.setLogin(login);
            user.setAccountStatus(ACTIVE_STATUS);
            user.setPasswordHash(passwordUtil.hashPassword(password));

            int idUser = userDao.create(user);
            employer.setIdUser(idUser);
            employerDao.create(employer);
            connection.commit();

            return new EmployerAdminResult(true, "Работодатель добавлен.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private EmployerAdminResult deleteEmployerAndBlockUser(EmployerTableRow employer) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            boolean employerDeleted = employerDao.delete(employer.getIdEmployer());
            boolean userBlocked = userDao.updateStatus(employer.getIdUser(), BLOCKED_STATUS);

            if (employerDeleted && userBlocked) {
                connection.commit();
                return new EmployerAdminResult(true, "Работодатель удалён, учётная запись заблокирована.");
            }

            connection.rollback();
            return new EmployerAdminResult(false, "Работодатель не удалён.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private EmployerAdminResult validateAccessAndUserData(String login, String password) {
        if (!isAdmin()) {
            return new EmployerAdminResult(false, "Нет доступа к разделу работодателей.");
        }

        if (login.isEmpty()) {
            return new EmployerAdminResult(false, "Введите логин.");
        }

        if (password.isEmpty()) {
            return new EmployerAdminResult(false, "Введите пароль.");
        }

        if (!passwordUtil.isStrongPassword(password)) {
            return new EmployerAdminResult(false, "Пароль должен быть не короче 8 символов и содержать цифру, заглавную букву и специальный символ.");
        }

        return new EmployerAdminResult(true, "");
    }

    private EmployerAdminResult validateEmployer(Employer employer) {
        if (employer == null || employer.getIdActivityType() <= 0 || isBlank(employer.getOrganizationName())
                || isBlank(employer.getAddress()) || isBlank(employer.getPhone())
                || isBlank(employer.getContactPerson())) {
            return new EmployerAdminResult(false, "Заполните обязательные поля работодателя.");
        }

        employer.setOrganizationName(clean(employer.getOrganizationName()));
        employer.setAddress(clean(employer.getAddress()));
        employer.setPhone(clean(employer.getPhone()));
        employer.setContactPerson(clean(employer.getContactPerson()));

        if (!PHONE_PATTERN.matcher(employer.getPhone()).matches()) {
            return new EmployerAdminResult(false, "Введите корректный телефон.");
        }

        return new EmployerAdminResult(true, "");
    }

    private boolean isAdmin() {
        try {
            Role role = roleDao.findById(currentUser.getIdRole());
            return role != null && ADMIN_ROLE.equals(role.getRoleName());
        } catch (SQLException exception) {
            return false;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }

        return value.trim();
    }
}
