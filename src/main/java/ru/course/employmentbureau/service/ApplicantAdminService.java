package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ApplicantDao;
import ru.course.employmentbureau.dao.ProfessionDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.dao.UserDao;
import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.ApplicantTableRow;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ApplicantAdminService {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String APPLICANT_ROLE = "Соискатель";
    private static final String ACTIVE_STATUS = "Активна";
    private static final String BLOCKED_STATUS = "Заблокирована";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\- ()]{6,20}$");

    private final User currentUser;
    private final ApplicantDao applicantDao;
    private final UserDao userDao;
    private final RoleDao roleDao;
    private final ProfessionDao professionDao;
    private final PasswordUtil passwordUtil;

    public ApplicantAdminService(User currentUser) {
        this(currentUser, new ApplicantDao(), new UserDao(), new RoleDao(), new ProfessionDao(), new PasswordUtil());
    }

    public ApplicantAdminService(User currentUser, ApplicantDao applicantDao, UserDao userDao, RoleDao roleDao,
                                 ProfessionDao professionDao, PasswordUtil passwordUtil) {
        this.currentUser = currentUser;
        this.applicantDao = applicantDao;
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.professionDao = professionDao;
        this.passwordUtil = passwordUtil;
    }

    public List<ApplicantTableRow> findAllApplicants() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return applicantDao.findAllForAdminView();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public List<Profession> findAllProfessions() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return professionDao.findAll();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public List<Profession> findApplicantProfessions(int idApplicant) {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return applicantDao.findProfessionsByApplicantId(idApplicant);
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public ApplicantAdminResult create(String login, String password, Applicant applicant, List<Integer> professionIds) {
        String cleanLogin = clean(login);
        String cleanPassword = password == null ? "" : password;
        ApplicantAdminResult validationResult = validateAccessAndUserData(cleanLogin, cleanPassword);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        validationResult = validateApplicant(applicant);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (userDao.existsByLogin(cleanLogin)) {
                return new ApplicantAdminResult(false, "Пользователь с таким логином уже существует.");
            }

            if (applicantDao.existsByEmail(applicant.getEmail())) {
                return new ApplicantAdminResult(false, "Соискатель с таким email уже существует.");
            }

            if (applicantDao.existsByPhone(applicant.getPhone())) {
                return new ApplicantAdminResult(false, "Соискатель с таким телефоном уже существует.");
            }

            return createUserAndApplicant(cleanLogin, cleanPassword, applicant, professionIds);
        } catch (SQLException | IllegalStateException exception) {
            return new ApplicantAdminResult(false, "Не удалось добавить соискателя.");
        }
    }

    public ApplicantAdminResult update(ApplicantTableRow selectedApplicant, Applicant applicant,
                                       List<Integer> professionIds) {
        if (!isAdmin()) {
            return new ApplicantAdminResult(false, "Нет доступа к разделу соискателей.");
        }

        if (selectedApplicant == null) {
            return new ApplicantAdminResult(false, "Выберите соискателя.");
        }

        ApplicantAdminResult validationResult = validateApplicant(applicant);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (applicantDao.existsByEmailExceptId(applicant.getEmail(), selectedApplicant.getIdApplicant())) {
                return new ApplicantAdminResult(false, "Соискатель с таким email уже существует.");
            }

            if (applicantDao.existsByPhoneExceptId(applicant.getPhone(), selectedApplicant.getIdApplicant())) {
                return new ApplicantAdminResult(false, "Соискатель с таким телефоном уже существует.");
            }

            applicant.setIdApplicant(selectedApplicant.getIdApplicant());
            applicant.setIdUser(selectedApplicant.getIdUser());
            return updateApplicantAndProfessions(applicant, professionIds);
        } catch (SQLException exception) {
            return new ApplicantAdminResult(false, "Не удалось изменить данные соискателя.");
        }
    }

    public ApplicantAdminResult delete(ApplicantTableRow applicant) {
        if (!isAdmin()) {
            return new ApplicantAdminResult(false, "Нет доступа к разделу соискателей.");
        }

        if (applicant == null) {
            return new ApplicantAdminResult(false, "Выберите соискателя.");
        }

        try {
            if (applicantDao.hasApplications(applicant.getIdApplicant())) {
                return new ApplicantAdminResult(false, "У соискателя есть отклики, удаление запрещено.");
            }

            return deleteApplicantAndBlockUser(applicant);
        } catch (SQLException exception) {
            return new ApplicantAdminResult(false, "Не удалось удалить соискателя.");
        }
    }

    private ApplicantAdminResult createUserAndApplicant(String login, String password, Applicant applicant,
                                                       List<Integer> professionIds) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            Role role = roleDao.findByName(APPLICANT_ROLE);

            if (role == null) {
                connection.rollback();
                return new ApplicantAdminResult(false, "Роль соискателя не найдена в базе данных.");
            }

            User user = new User();
            user.setIdRole(role.getIdRole());
            user.setLogin(login);
            user.setAccountStatus(ACTIVE_STATUS);
            user.setPasswordHash(passwordUtil.hashPassword(password));

            int idUser = userDao.create(user);
            applicant.setIdUser(idUser);
            int idApplicant = applicantDao.create(applicant);
            applicantDao.replaceApplicantProfessions(idApplicant, safeProfessionIds(professionIds), connection);
            connection.commit();

            return new ApplicantAdminResult(true, "Соискатель добавлен.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private ApplicantAdminResult updateApplicantAndProfessions(Applicant applicant, List<Integer> professionIds)
            throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            boolean updated = applicantDao.update(applicant);
            applicantDao.replaceApplicantProfessions(
                    applicant.getIdApplicant(), safeProfessionIds(professionIds), connection
            );

            if (updated) {
                connection.commit();
                return new ApplicantAdminResult(true, "Данные соискателя изменены.");
            }

            connection.rollback();
            return new ApplicantAdminResult(false, "Данные соискателя не изменены.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private ApplicantAdminResult deleteApplicantAndBlockUser(ApplicantTableRow applicant) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            applicantDao.replaceApplicantProfessions(applicant.getIdApplicant(), new ArrayList<>(), connection);
            boolean applicantDeleted = applicantDao.delete(applicant.getIdApplicant());
            boolean userBlocked = userDao.updateStatus(applicant.getIdUser(), BLOCKED_STATUS);

            if (applicantDeleted && userBlocked) {
                connection.commit();
                return new ApplicantAdminResult(true, "Соискатель удалён, учётная запись заблокирована.");
            }

            connection.rollback();
            return new ApplicantAdminResult(false, "Соискатель не удалён.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private ApplicantAdminResult validateAccessAndUserData(String login, String password) {
        if (!isAdmin()) {
            return new ApplicantAdminResult(false, "Нет доступа к разделу соискателей.");
        }

        if (login.isEmpty()) {
            return new ApplicantAdminResult(false, "Введите логин.");
        }

        if (password.isEmpty()) {
            return new ApplicantAdminResult(false, "Введите пароль.");
        }

        if (!passwordUtil.isStrongPassword(password)) {
            return new ApplicantAdminResult(false, "Пароль должен быть не короче 8 символов и содержать цифру, заглавную букву и специальный символ.");
        }

        return new ApplicantAdminResult(true, "");
    }

    private ApplicantAdminResult validateApplicant(Applicant applicant) {
        if (applicant == null || isBlank(applicant.getFirstName()) || isBlank(applicant.getLastName())
                || isBlank(applicant.getPhone()) || isBlank(applicant.getEmail())
                || isBlank(applicant.getQualification())) {
            return new ApplicantAdminResult(false, "Заполните обязательные поля соискателя.");
        }

        trimApplicant(applicant);

        if (!EMAIL_PATTERN.matcher(applicant.getEmail()).matches()) {
            return new ApplicantAdminResult(false, "Введите корректный email.");
        }

        if (!PHONE_PATTERN.matcher(applicant.getPhone()).matches()) {
            return new ApplicantAdminResult(false, "Введите корректный телефон.");
        }

        return new ApplicantAdminResult(true, "");
    }

    private boolean isAdmin() {
        try {
            Role role = roleDao.findById(currentUser.getIdRole());
            return role != null && ADMIN_ROLE.equals(role.getRoleName());
        } catch (SQLException exception) {
            return false;
        }
    }

    private void trimApplicant(Applicant applicant) {
        applicant.setFirstName(clean(applicant.getFirstName()));
        applicant.setLastName(clean(applicant.getLastName()));
        applicant.setPatronymic(clean(applicant.getPatronymic()));
        applicant.setPhone(clean(applicant.getPhone()));
        applicant.setEmail(clean(applicant.getEmail()));
        applicant.setResume(clean(applicant.getResume()));
        applicant.setQualification(clean(applicant.getQualification()));
    }

    private List<Integer> safeProfessionIds(List<Integer> professionIds) {
        if (professionIds == null) {
            return new ArrayList<>();
        }

        return professionIds;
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
