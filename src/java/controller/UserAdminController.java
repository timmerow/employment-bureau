package controller;

import model.User;
import model.UserTableRow;
import service.UserAdminResult;
import service.UserAdminService;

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
