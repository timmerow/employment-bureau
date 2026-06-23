package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.dao.UserDao;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.UserTableRow;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserAdminService {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String ACTIVE_STATUS = "Активна";
    private static final String BLOCKED_STATUS = "Заблокирована";

    private final User currentUser;
    private final UserDao userDao;
    private final RoleDao roleDao;

    public UserAdminService(User currentUser) {
        this(currentUser, new UserDao(), new RoleDao());
    }

    public UserAdminService(User currentUser, UserDao userDao, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.userDao = userDao;
        this.roleDao = roleDao;
    }

    public List<UserTableRow> findAllUsers() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return userDao.findAllForAdminView();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public UserAdminResult blockUser(int idUser) {
        return updateStatus(idUser, BLOCKED_STATUS);
    }

    public UserAdminResult unblockUser(int idUser) {
        return updateStatus(idUser, ACTIVE_STATUS);
    }

    private UserAdminResult updateStatus(int idUser, String status) {
        if (!isAdmin()) {
            return new UserAdminResult(false, "Нет доступа к разделу пользователей.");
        }

        if (idUser == currentUser.getIdUser() && BLOCKED_STATUS.equals(status)) {
            return new UserAdminResult(false, "Администратор не может заблокировать самого себя.");
        }

        try {
            User user = userDao.findById(idUser);
            if (user == null) {
                return new UserAdminResult(false, "Пользователь не найден.");
            }

            if (userDao.updateStatus(idUser, status)) {
                return new UserAdminResult(true, "Статус пользователя изменён.");
            }
        } catch (SQLException exception) {
            return new UserAdminResult(false, "Не удалось изменить статус пользователя.");
        }

        return new UserAdminResult(false, "Статус пользователя не изменён.");
    }

    private boolean isAdmin() {
        try {
            Role role = roleDao.findById(currentUser.getIdRole());
            return role != null && ADMIN_ROLE.equals(role.getRoleName());
        } catch (SQLException exception) {
            return false;
        }
    }
}
