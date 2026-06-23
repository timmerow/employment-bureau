package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.UserDao;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {
    private static final String ACTIVE_STATUS = "Активна";
    private static final String BLOCKED_STATUS = "Заблокирована";

    private final UserDao userDao;
    private final PasswordUtil passwordUtil;

    public AuthService() {
        this(new UserDao(), new PasswordUtil());
    }

    public AuthService(UserDao userDao, PasswordUtil passwordUtil) {
        this.userDao = userDao;
        this.passwordUtil = passwordUtil;
    }

    public AuthResult login(String login, String password) {
        if (isBlank(login) || isBlank(password)) {
            return new AuthResult(false, "Введите логин и пароль.", null);
        }

        try {
            User user = userDao.findByLogin(login.trim());

            if (user == null) {
                return new AuthResult(false, "Пользователь с таким логином не найден.", null);
            }

            if (!passwordUtil.checkPassword(password, user.getPasswordHash())) {
                return new AuthResult(false, "Неверный пароль.", null);
            }

            if (BLOCKED_STATUS.equals(user.getAccountStatus())) {
                return new AuthResult(false, "Учётная запись заблокирована.", null);
            }

            if (!ACTIVE_STATUS.equals(user.getAccountStatus())) {
                return new AuthResult(false, "Вход запрещён: неизвестный статус учётной записи.", null);
            }

            return new AuthResult(true, "Вход выполнен.", user);
        } catch (SQLException | IllegalStateException exception) {
            return new AuthResult(false, "Ошибка входа: не удалось обратиться к базе данных.", null);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
