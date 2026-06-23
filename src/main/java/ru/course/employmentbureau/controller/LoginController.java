package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.service.AuthResult;
import ru.course.employmentbureau.service.AuthService;

import java.sql.SQLException;

public class LoginController {
    private final AuthService authService;
    private final RoleDao roleDao;

    public LoginController() {
        this(new AuthService(), new RoleDao());
    }

    public LoginController(AuthService authService, RoleDao roleDao) {
        this.authService = authService;
        this.roleDao = roleDao;
    }

    public AuthResult login(String login, String password) {
        AuthResult result = authService.login(login, password);

        if (!result.isSuccess()) {
            return result;
        }

        try {
            Role role = roleDao.findById(result.getUser().getIdRole());
            String roleName = role == null ? "не найдена" : role.getRoleName();
            return new AuthResult(true, "Вход выполнен. Роль пользователя: " + roleName, result.getUser());
        } catch (SQLException exception) {
            return new AuthResult(false, "Вход выполнен, но не удалось получить роль пользователя.", null);
        }
    }
}
