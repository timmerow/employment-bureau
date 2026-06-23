package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ApplicantDao;
import ru.course.employmentbureau.dao.EmployerDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.dao.UserDao;
import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class RegistrationService {
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String ACTIVE_STATUS = "Активна";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\- ()]{6,20}$");

    private final UserDao userDao;
    private final RoleDao roleDao;
    private final ApplicantDao applicantDao;
    private final EmployerDao employerDao;
    private final PasswordUtil passwordUtil;

    public RegistrationService() {
        this(new UserDao(), new RoleDao(), new ApplicantDao(), new EmployerDao(), new PasswordUtil());
    }

    public RegistrationService(UserDao userDao, RoleDao roleDao, ApplicantDao applicantDao,
                               EmployerDao employerDao, PasswordUtil passwordUtil) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.applicantDao = applicantDao;
        this.employerDao = employerDao;
        this.passwordUtil = passwordUtil;
    }

    public RegistrationResult registerApplicant(String login, String password, String repeatPassword,
                                                Applicant applicant) {
        RegistrationResult validationResult = validateUserData(login, password, repeatPassword);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        validationResult = validateApplicant(applicant);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (userDao.existsByLogin(login.trim())) {
                return new RegistrationResult(false, "Пользователь с таким логином уже существует.", null);
            }

            if (applicantDao.existsByEmail(applicant.getEmail().trim())) {
                return new RegistrationResult(false, "Соискатель с таким email уже существует.", null);
            }

            if (applicantDao.existsByPhone(applicant.getPhone().trim())) {
                return new RegistrationResult(false, "Соискатель с таким телефоном уже существует.", null);
            }

            return createApplicant(login.trim(), password, applicant);
        } catch (SQLException | IllegalStateException exception) {
            return new RegistrationResult(false, "Ошибка регистрации: не удалось обратиться к базе данных.", null);
        }
    }

    public RegistrationResult registerEmployer(String login, String password, String repeatPassword,
                                               Employer employer) {
        RegistrationResult validationResult = validateUserData(login, password, repeatPassword);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        validationResult = validateEmployer(employer);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (userDao.existsByLogin(login.trim())) {
                return new RegistrationResult(false, "Пользователь с таким логином уже существует.", null);
            }

            if (employerDao.existsByOrganizationName(employer.getOrganizationName().trim())) {
                return new RegistrationResult(false, "Работодатель с таким названием уже существует.", null);
            }

            return createEmployer(login.trim(), password, employer);
        } catch (SQLException | IllegalStateException exception) {
            return new RegistrationResult(false, "Ошибка регистрации: не удалось обратиться к базе данных.", null);
        }
    }

    private RegistrationResult createApplicant(String login, String password, Applicant applicant) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            Role role = roleDao.findByName(APPLICANT_ROLE);

            if (role == null) {
                connection.rollback();
                return new RegistrationResult(false, "Роль соискателя не найдена в базе данных.", null);
            }

            User user = buildUser(login, password, role);
            int idUser = userDao.create(user);
            user.setIdUser(idUser);
            applicant.setIdUser(idUser);
            applicantDao.create(applicant);
            connection.commit();

            return new RegistrationResult(true, "Регистрация выполнена.", user);
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private RegistrationResult createEmployer(String login, String password, Employer employer) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            Role role = roleDao.findByName(EMPLOYER_ROLE);

            if (role == null) {
                connection.rollback();
                return new RegistrationResult(false, "Роль работодателя не найдена в базе данных.", null);
            }

            User user = buildUser(login, password, role);
            int idUser = userDao.create(user);
            user.setIdUser(idUser);
            employer.setIdUser(idUser);
            employerDao.create(employer);
            connection.commit();

            return new RegistrationResult(true, "Регистрация выполнена.", user);
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private User buildUser(String login, String password, Role role) {
        User user = new User();
        user.setIdRole(role.getIdRole());
        user.setLogin(login);
        user.setAccountStatus(ACTIVE_STATUS);
        user.setPasswordHash(passwordUtil.hashPassword(password));
        return user;
    }

    private RegistrationResult validateUserData(String login, String password, String repeatPassword) {
        if (isBlank(login)) {
            return new RegistrationResult(false, "Введите логин.", null);
        }

        if (isBlank(password)) {
            return new RegistrationResult(false, "Введите пароль.", null);
        }

        if (!password.equals(repeatPassword)) {
            return new RegistrationResult(false, "Пароли не совпадают.", null);
        }

        if (!passwordUtil.isStrongPassword(password)) {
            return new RegistrationResult(false, "Пароль должен быть не короче 8 символов и содержать цифру, заглавную букву и специальный символ.", null);
        }

        return new RegistrationResult(true, "", null);
    }

    private RegistrationResult validateApplicant(Applicant applicant) {
        if (isBlank(applicant.getFirstName()) || isBlank(applicant.getLastName())
                || isBlank(applicant.getPhone()) || isBlank(applicant.getEmail())
                || isBlank(applicant.getQualification())) {
            return new RegistrationResult(false, "Заполните обязательные поля соискателя.", null);
        }

        if (!EMAIL_PATTERN.matcher(applicant.getEmail().trim()).matches()) {
            return new RegistrationResult(false, "Введите корректный email.", null);
        }

        if (!PHONE_PATTERN.matcher(applicant.getPhone().trim()).matches()) {
            return new RegistrationResult(false, "Введите корректный телефон.", null);
        }

        trimApplicant(applicant);
        return new RegistrationResult(true, "", null);
    }

    private RegistrationResult validateEmployer(Employer employer) {
        if (employer.getIdActivityType() <= 0 || isBlank(employer.getOrganizationName())
                || isBlank(employer.getAddress()) || isBlank(employer.getPhone())
                || isBlank(employer.getContactPerson())) {
            return new RegistrationResult(false, "Заполните обязательные поля работодателя.", null);
        }

        if (!PHONE_PATTERN.matcher(employer.getPhone().trim()).matches()) {
            return new RegistrationResult(false, "Введите корректный телефон.", null);
        }

        trimEmployer(employer);
        return new RegistrationResult(true, "", null);
    }

    private void trimApplicant(Applicant applicant) {
        applicant.setFirstName(trim(applicant.getFirstName()));
        applicant.setLastName(trim(applicant.getLastName()));
        applicant.setPatronymic(trim(applicant.getPatronymic()));
        applicant.setPhone(trim(applicant.getPhone()));
        applicant.setEmail(trim(applicant.getEmail()));
        applicant.setResume(trim(applicant.getResume()));
        applicant.setQualification(trim(applicant.getQualification()));
    }

    private void trimEmployer(Employer employer) {
        employer.setOrganizationName(trim(employer.getOrganizationName()));
        employer.setAddress(trim(employer.getAddress()));
        employer.setPhone(trim(employer.getPhone()));
        employer.setContactPerson(trim(employer.getContactPerson()));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trim(String value) {
        if (value == null) {
            return null;
        }

        return value.trim();
    }
}
