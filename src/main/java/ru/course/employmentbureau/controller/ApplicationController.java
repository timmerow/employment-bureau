package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.ApplicationTableRow;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.VacancyTableRow;
import ru.course.employmentbureau.service.ApplicationResult;
import ru.course.employmentbureau.service.ApplicationService;

import java.util.List;

public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(User currentUser) {
        applicationService = new ApplicationService(currentUser);
    }

    public List<ApplicationTableRow> findApplicationsForCurrentUser() {
        return applicationService.findApplicationsForCurrentUser();
    }

    public List<VacancyTableRow> findOpenVacanciesForApplicant() {
        return applicationService.findOpenVacanciesForApplicant();
    }

    public ApplicationResult createApplication(VacancyTableRow vacancy) {
        return applicationService.createApplication(vacancy);
    }

    public ApplicationResult approveApplication(ApplicationTableRow application) {
        return applicationService.approveApplication(application);
    }

    public ApplicationResult rejectApplication(ApplicationTableRow application) {
        return applicationService.rejectApplication(application);
    }

    public String getRoleName() {
        return applicationService.getRoleName();
    }
}
