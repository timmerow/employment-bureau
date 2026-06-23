package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.dao.RoleDao;
import ru.course.employmentbureau.model.Role;
import ru.course.employmentbureau.model.User;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainController {
    private static final String ADMIN_ROLE = "Администратор";
    private static final String EMPLOYER_ROLE = "Работодатель";
    private static final String APPLICANT_ROLE = "Соискатель";

    private final User currentUser;
    private final RoleDao roleDao;
    private String roleName;

    public MainController(User currentUser) {
        this(currentUser, new RoleDao());
    }

    public MainController(User currentUser, RoleDao roleDao) {
        this.currentUser = currentUser;
        this.roleDao = roleDao;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getLogin() {
        return currentUser.getLogin();
    }

    public String getRoleName() {
        if (roleName == null) {
            roleName = loadRoleName();
        }

        return roleName;
    }

    public List<String> getAvailableSections() {
        String role = getRoleName();
        List<String> sections = new ArrayList<>();

        if (ADMIN_ROLE.equals(role)) {
            sections.add("Пользователи");
            sections.add("Работодатели");
            sections.add("Соискатели");
            sections.add("Профессии");
            sections.add("Виды деятельности");
            sections.add("Вакансии");
            sections.add("Отклики");
            sections.add("Документы трудоустройства");
            sections.add("Отчёты");
        } else if (EMPLOYER_ROLE.equals(role)) {
            sections.add("Сводка");
            sections.add("Моя организация");
            sections.add("Мои вакансии");
            sections.add("Отклики на вакансии");
            sections.add("Документы");
        } else if (APPLICANT_ROLE.equals(role)) {
            sections.add("Сводка");
            sections.add("Мой профиль");
            sections.add("Открытые вакансии");
            sections.add("Мои отклики");
            sections.add("Мои документы");
        }

        return sections;
    }

    public String selectSection(String sectionName) {
        return "Раздел \"" + sectionName + "\" будет реализован позже.";
    }

    public void logout() {
        roleName = null;
    }

    private String loadRoleName() {
        try {
            Role role = roleDao.findById(currentUser.getIdRole());
            if (role != null) {
                return role.getRoleName();
            }
        } catch (SQLException exception) {
            return "Роль не найдена";
        }

        return "Роль не найдена";
    }
}
