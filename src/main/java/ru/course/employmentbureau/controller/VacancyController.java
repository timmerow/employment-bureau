package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.EmployerTableRow;
import ru.course.employmentbureau.model.OpenVacancy;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.VacancyTableRow;
import ru.course.employmentbureau.service.VacancyResult;
import ru.course.employmentbureau.service.VacancyService;

import java.math.BigDecimal;
import java.util.List;

public class VacancyController {
    private final VacancyService vacancyService;

    public VacancyController(User currentUser) {
        vacancyService = new VacancyService(currentUser);
    }

    public List<VacancyTableRow> findVacanciesForCurrentUser() {
        return vacancyService.findVacanciesForCurrentUser();
    }

    public List<Profession> findAllProfessions() {
        return vacancyService.findAllProfessions();
    }

    public List<EmployerTableRow> findAllEmployers() {
        return vacancyService.findAllEmployers();
    }

    public String getRoleName() {
        return vacancyService.getRoleName();
    }

    public VacancyResult create(EmployerTableRow employer, Profession profession, String positionTitle,
                                String description, String requirements, String salaryFrom, String salaryTo) {
        VacancyBuildResult buildResult = buildVacancy(employer, profession, positionTitle, description, requirements,
                salaryFrom, salaryTo);
        VacancyResult salaryResult = buildResult.getResult();
        if (!salaryResult.isSuccess()) {
            return salaryResult;
        }

        return vacancyService.create(buildResult.getVacancy());
    }

    public VacancyResult update(VacancyTableRow selectedVacancy, EmployerTableRow employer, Profession profession,
                                String positionTitle, String description, String requirements,
                                String salaryFrom, String salaryTo) {
        VacancyBuildResult buildResult = buildVacancy(employer, profession, positionTitle, description, requirements,
                salaryFrom, salaryTo);
        VacancyResult salaryResult = buildResult.getResult();
        if (!salaryResult.isSuccess()) {
            return salaryResult;
        }

        return vacancyService.update(selectedVacancy, buildResult.getVacancy());
    }

    public VacancyResult closeVacancy(VacancyTableRow vacancy) {
        return vacancyService.closeVacancy(vacancy);
    }

    private VacancyBuildResult buildVacancy(EmployerTableRow employer, Profession profession, String positionTitle,
                                            String description, String requirements, String salaryFrom,
                                            String salaryTo) {
        BigDecimal parsedSalaryFrom = parseSalary(salaryFrom);
        if (parsedSalaryFrom == null && !isBlank(salaryFrom)) {
            return new VacancyBuildResult(new VacancyResult(false, "Введите корректную зарплату от."), null);
        }

        BigDecimal parsedSalaryTo = parseSalary(salaryTo);
        if (parsedSalaryTo == null && !isBlank(salaryTo)) {
            return new VacancyBuildResult(new VacancyResult(false, "Введите корректную зарплату до."), null);
        }

        OpenVacancy vacancy = new OpenVacancy();
        if (employer != null) {
            vacancy.setIdEmployer(employer.getIdEmployer());
        }
        if (profession != null) {
            vacancy.setIdProfession(profession.getIdProfession());
        }
        vacancy.setPositionTitle(positionTitle);
        vacancy.setDescription(description);
        vacancy.setRequirements(requirements);
        vacancy.setSalaryFrom(parsedSalaryFrom);
        vacancy.setSalaryTo(parsedSalaryTo);

        return new VacancyBuildResult(new VacancyResult(true, ""), vacancy);
    }

    private BigDecimal parseSalary(String value) {
        if (isBlank(value)) {
            return null;
        }

        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static class VacancyBuildResult {
        private final VacancyResult result;
        private final OpenVacancy vacancy;

        private VacancyBuildResult(VacancyResult result, OpenVacancy vacancy) {
            this.result = result;
            this.vacancy = vacancy;
        }

        public VacancyResult getResult() {
            return result;
        }

        public OpenVacancy getVacancy() {
            return vacancy;
        }
    }
}
