package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ActivityTypeDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ActivityTypeService {
    private static final String ADMIN_ROLE = "Администратор";

    private final User currentUser;
    private final ActivityTypeDao activityTypeDao;
    private final RoleDao roleDao;

    public ActivityTypeService(User currentUser) {
        this(currentUser, new ActivityTypeDao(), new RoleDao());
    }

    public ActivityTypeService(User currentUser, ActivityTypeDao activityTypeDao, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.activityTypeDao = activityTypeDao;
        this.roleDao = roleDao;
    }

    public List<ActivityType> findAll() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return activityTypeDao.findAll();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public ActivityTypeResult create(String activityName) {
        String cleanName = cleanName(activityName);
        ActivityTypeResult validationResult = validateAccessAndName(cleanName);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (activityTypeDao.existsByName(cleanName)) {
                return new ActivityTypeResult(false, "Вид деятельности с таким названием уже существует.");
            }

            activityTypeDao.create(new ActivityType(0, cleanName));
            return new ActivityTypeResult(true, "Вид деятельности добавлен.");
        } catch (SQLException exception) {
            return new ActivityTypeResult(false, "Не удалось добавить вид деятельности.");
        }
    }

    public ActivityTypeResult update(ActivityType activityType, String activityName) {
        if (activityType == null) {
            return new ActivityTypeResult(false, "Выберите вид деятельности.");
        }

        String cleanName = cleanName(activityName);
        ActivityTypeResult validationResult = validateAccessAndName(cleanName);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (activityTypeDao.existsByNameExceptId(cleanName, activityType.getIdActivityType())) {
                return new ActivityTypeResult(false, "Вид деятельности с таким названием уже существует.");
            }

            activityType.setActivityName(cleanName);
            if (activityTypeDao.update(activityType)) {
                return new ActivityTypeResult(true, "Вид деятельности изменён.");
            }
        } catch (SQLException exception) {
            return new ActivityTypeResult(false, "Не удалось изменить вид деятельности.");
        }

        return new ActivityTypeResult(false, "Вид деятельности не изменён.");
    }

    public ActivityTypeResult delete(ActivityType activityType) {
        if (!isAdmin()) {
            return new ActivityTypeResult(false, "Нет доступа к справочнику видов деятельности.");
        }

        if (activityType == null) {
            return new ActivityTypeResult(false, "Выберите вид деятельности.");
        }

        try {
            if (activityTypeDao.isUsed(activityType.getIdActivityType())) {
                return new ActivityTypeResult(false, "Вид деятельности используется и не может быть удалён.");
            }

            if (activityTypeDao.delete(activityType.getIdActivityType())) {
                return new ActivityTypeResult(true, "Вид деятельности удалён.");
            }
        } catch (SQLException exception) {
            return new ActivityTypeResult(false, "Не удалось удалить вид деятельности.");
        }

        return new ActivityTypeResult(false, "Вид деятельности не удалён.");
    }

    private ActivityTypeResult validateAccessAndName(String activityName) {
        if (!isAdmin()) {
            return new ActivityTypeResult(false, "Нет доступа к справочнику видов деятельности.");
        }

        if (activityName.isEmpty()) {
            return new ActivityTypeResult(false, "Введите название вида деятельности.");
        }

        return new ActivityTypeResult(true, "");
    }

    private boolean isAdmin() {
        try {
            Role role = roleDao.findById(currentUser.getIdRole());
            return role != null && ADMIN_ROLE.equals(role.getRoleName());
        } catch (SQLException exception) {
            return false;
        }
    }

    private String cleanName(String value) {
        if (value == null) {
            return "";
        }

        return value.trim();
    }
}
