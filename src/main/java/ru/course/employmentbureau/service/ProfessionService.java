package ru.course.employmentbureau.service;

import ru.course.employmentbureau.dao.ProfessionDao;
import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProfessionService {
    private static final String ADMIN_ROLE = "Администратор";

    private final User currentUser;
    private final ProfessionDao professionDao;
    private final RoleDao roleDao;

    public ProfessionService(User currentUser) {
        this(currentUser, new ProfessionDao(), new RoleDao());
    }

    public ProfessionService(User currentUser, ProfessionDao professionDao, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.professionDao = professionDao;
        this.roleDao = roleDao;
    }

    public List<Profession> findAll() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }

        try {
            return professionDao.findAll();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }

    public ProfessionResult create(String professionName) {
        String cleanName = cleanName(professionName);
        ProfessionResult validationResult = validateAccessAndName(cleanName);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (professionDao.existsByName(cleanName)) {
                return new ProfessionResult(false, "Профессия с таким названием уже существует.");
            }

            professionDao.create(new Profession(0, cleanName));
            return new ProfessionResult(true, "Профессия добавлена.");
        } catch (SQLException exception) {
            return new ProfessionResult(false, "Не удалось добавить профессию.");
        }
    }

    public ProfessionResult update(Profession profession, String professionName) {
        if (profession == null) {
            return new ProfessionResult(false, "Выберите профессию.");
        }

        String cleanName = cleanName(professionName);
        ProfessionResult validationResult = validateAccessAndName(cleanName);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        try {
            if (professionDao.existsByNameExceptId(cleanName, profession.getIdProfession())) {
                return new ProfessionResult(false, "Профессия с таким названием уже существует.");
            }

            profession.setProfessionName(cleanName);
            if (professionDao.update(profession)) {
                return new ProfessionResult(true, "Профессия изменена.");
            }
        } catch (SQLException exception) {
            return new ProfessionResult(false, "Не удалось изменить профессию.");
        }

        return new ProfessionResult(false, "Профессия не изменена.");
    }

    public ProfessionResult delete(Profession profession) {
        if (!isAdmin()) {
            return new ProfessionResult(false, "Нет доступа к справочнику профессий.");
        }

        if (profession == null) {
            return new ProfessionResult(false, "Выберите профессию.");
        }

        try {
            if (professionDao.isUsed(profession.getIdProfession())) {
                return new ProfessionResult(false, "Профессия используется и не может быть удалена.");
            }

            if (professionDao.delete(profession.getIdProfession())) {
                return new ProfessionResult(true, "Профессия удалена.");
            }
        } catch (SQLException exception) {
            return new ProfessionResult(false, "Не удалось удалить профессию.");
        }

        return new ProfessionResult(false, "Профессия не удалена.");
    }

    private ProfessionResult validateAccessAndName(String professionName) {
        if (!isAdmin()) {
            return new ProfessionResult(false, "Нет доступа к справочнику профессий.");
        }

        if (professionName.isEmpty()) {
            return new ProfessionResult(false, "Введите название профессии.");
        }

        return new ProfessionResult(true, "");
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
