package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ActivityTypeDao;
import ru.course.employmentbureau.dao.ApplicantDao;
import ru.course.employmentbureau.dao.EmployerDao;
import ru.course.employmentbureau.dao.ProfessionDao;
import ru.course.employmentbureau.dao.UserDao;
import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ProfileService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\- ()]{6,20}$");

    private final User currentUser;
    private final UserDao userDao;
    private final ApplicantDao applicantDao;
    private final EmployerDao employerDao;
    private final ActivityTypeDao activityTypeDao;
    private final ProfessionDao professionDao;
    private final PasswordUtil passwordUtil;

    public ProfileService(User currentUser) {
        this(currentUser, new UserDao(), new ApplicantDao(), new EmployerDao(), new ActivityTypeDao(),
                new ProfessionDao(), new PasswordUtil());
    }

    public ProfileService(User currentUser, UserDao userDao, ApplicantDao applicantDao, EmployerDao employerDao,
                          ActivityTypeDao activityTypeDao, ProfessionDao professionDao, PasswordUtil passwordUtil) {
        this.currentUser = currentUser;
        this.userDao = userDao;
        this.applicantDao = applicantDao;
        this.employerDao = employerDao;
        this.activityTypeDao = activityTypeDao;
        this.professionDao = professionDao;
        this.passwordUtil = passwordUtil;
    }

    public User loadCurrentUser() {
        try {
            User user = userDao.findById(currentUser.getIdUser());
            if (user != null) {
                currentUser.setLogin(user.getLogin());
                currentUser.setPasswordHash(user.getPasswordHash());
                currentUser.setAccountStatus(user.getAccountStatus());
            }
        } catch (SQLException exception) {
            return currentUser;
        }

        return currentUser;
    }

    public Applicant loadApplicantProfile() {
        try {
            return applicantDao.findByUserId(currentUser.getIdUser());
        } catch (SQLException exception) {
            return null;
        }
    }

    public Employer loadEmployerProfile() {
        try {
            return employerDao.findByUserId(currentUser.getIdUser());
        } catch (SQLException exception) {
            return null;
        }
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

    public List<Profession> findApplicantProfessions(int idApplicant) {
        Applicant savedApplicant = loadApplicantProfile();
        if (savedApplicant == null || savedApplicant.getIdApplicant() != idApplicant
                || savedApplicant.getIdUser() != currentUser.getIdUser()) {
            return new ArrayList<>();
        }

        try {
            return applicantDao.findProfessionsByApplicantId(idApplicant);
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public ProfileResult updateAccount(String login, String newPassword, String repeatPassword) {
        if (isBlank(login)) {
            return new ProfileResult(false, "Введите логин.");
        }

        String cleanLogin = login.trim();
        boolean passwordFilled = !isBlank(newPassword);

        if (passwordFilled && !newPassword.equals(repeatPassword)) {
            return new ProfileResult(false, "Пароли не совпадают.");
        }

        if (passwordFilled && !passwordUtil.isStrongPassword(newPassword)) {
            return new ProfileResult(false, "Пароль должен быть не короче 8 символов и содержать цифру, заглавную букву и специальный символ.");
        }

        try {
            if (userDao.existsByLoginExceptId(cleanLogin, currentUser.getIdUser())) {
                return new ProfileResult(false, "Пользователь с таким логином уже существует.");
            }

            return saveAccount(cleanLogin, newPassword, passwordFilled);
        } catch (SQLException | IllegalStateException exception) {
            return new ProfileResult(false, "Не удалось сохранить данные аккаунта.");
        }
    }

    public ProfileResult updateApplicantProfile(Applicant applicant, List<Integer> professionIds) {
        Applicant savedApplicant = loadApplicantProfile();
        if (savedApplicant == null || savedApplicant.getIdApplicant() != applicant.getIdApplicant()
                || savedApplicant.getIdUser() != currentUser.getIdUser()) {
            return new ProfileResult(false, "Нет доступа к профилю соискателя.");
        }

        ProfileResult validationResult = validateApplicant(applicant);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (applicantDao.existsByEmailExceptId(applicant.getEmail(), applicant.getIdApplicant())) {
                return new ProfileResult(false, "Соискатель с таким email уже существует.");
            }

            if (applicantDao.existsByPhoneExceptId(applicant.getPhone(), applicant.getIdApplicant())) {
                return new ProfileResult(false, "Соискатель с таким телефоном уже существует.");
            }

            return saveApplicantProfile(applicant, professionIds);
        } catch (SQLException exception) {
            return new ProfileResult(false, "Не удалось сохранить профиль соискателя.");
        }
    }

    public ProfileResult updateEmployerProfile(Employer employer) {
        Employer savedEmployer = loadEmployerProfile();
        if (savedEmployer == null || savedEmployer.getIdEmployer() != employer.getIdEmployer()
                || savedEmployer.getIdUser() != currentUser.getIdUser()) {
            return new ProfileResult(false, "Нет доступа к данным организации.");
        }

        ProfileResult validationResult = validateEmployer(employer);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (employerDao.existsByOrganizationNameExceptId(employer.getOrganizationName(), employer.getIdEmployer())) {
                return new ProfileResult(false, "Работодатель с таким названием уже существует.");
            }

            if (employerDao.update(employer)) {
                return new ProfileResult(true, "Организация сохранена.");
            }
        } catch (SQLException exception) {
            return new ProfileResult(false, "Не удалось сохранить организацию.");
        }

        return new ProfileResult(false, "Организация не сохранена.");
    }

    private ProfileResult saveAccount(String login, String newPassword, boolean passwordFilled) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            userDao.updateLogin(currentUser.getIdUser(), login);
            String passwordHash = null;

            if (passwordFilled) {
                passwordHash = passwordUtil.hashPassword(newPassword);
                userDao.updatePassword(currentUser.getIdUser(), passwordHash);
            }

            connection.commit();
            currentUser.setLogin(login);
            if (passwordHash != null) {
                currentUser.setPasswordHash(passwordHash);
            }
            return new ProfileResult(true, "Данные аккаунта сохранены.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private ProfileResult saveApplicantProfile(Applicant applicant, List<Integer> professionIds) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            boolean updated = applicantDao.update(applicant);
            applicantDao.replaceApplicantProfessions(applicant.getIdApplicant(), safeProfessionIds(professionIds), connection);

            if (updated) {
                connection.commit();
                return new ProfileResult(true, "Профиль сохранён.");
            }

            connection.rollback();
            return new ProfileResult(false, "Профиль соискателя не сохранён.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private ProfileResult validateApplicant(Applicant applicant) {
        if (isBlank(applicant.getFirstName()) || isBlank(applicant.getLastName())
                || isBlank(applicant.getPhone()) || isBlank(applicant.getEmail())
                || isBlank(applicant.getQualification())) {
            return new ProfileResult(false, "Заполните обязательные поля соискателя.");
        }

        trimApplicant(applicant);

        if (!EMAIL_PATTERN.matcher(applicant.getEmail()).matches()) {
            return new ProfileResult(false, "Введите корректный email.");
        }

        if (!PHONE_PATTERN.matcher(applicant.getPhone()).matches()) {
            return new ProfileResult(false, "Введите корректный телефон.");
        }

        return new ProfileResult(true, "");
    }

    private ProfileResult validateEmployer(Employer employer) {
        if (employer.getIdActivityType() <= 0 || isBlank(employer.getOrganizationName())
                || isBlank(employer.getAddress()) || isBlank(employer.getPhone())
                || isBlank(employer.getContactPerson())) {
            return new ProfileResult(false, "Заполните обязательные поля работодателя.");
        }

        trimEmployer(employer);

        if (!PHONE_PATTERN.matcher(employer.getPhone()).matches()) {
            return new ProfileResult(false, "Введите корректный телефон.");
        }

        return new ProfileResult(true, "");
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

    private List<Integer> safeProfessionIds(List<Integer> professionIds) {
        if (professionIds == null) {
            return new ArrayList<>();
        }

        return professionIds;
    }
}
