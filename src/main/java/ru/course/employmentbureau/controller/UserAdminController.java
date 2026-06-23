package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.UserTableRow;
import ru.course.employmentbureau.service.UserAdminResult;
import ru.course.employmentbureau.service.UserAdminService;

import java.util.List;

public class UserAdminController {
    private final UserAdminService userAdminService;

    public UserAdminController(User currentUser) {
        userAdminService = new UserAdminService(currentUser);
    }

    public List<UserTableRow> findAllUsers() {
        return userAdminService.findAllUsers();
    }

    public UserAdminResult blockUser(UserTableRow user) {
        if (user == null) {
            return new UserAdminResult(false, "Выберите пользователя.");
        }

        return userAdminService.blockUser(user.getIdUser());
    }

    public UserAdminResult unblockUser(UserTableRow user) {
        if (user == null) {
            return new UserAdminResult(false, "Выберите пользователя.");
        }

        return userAdminService.unblockUser(user.getIdUser());
    }
}
