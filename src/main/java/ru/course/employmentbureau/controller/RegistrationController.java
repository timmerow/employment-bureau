package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.dao.ActivityTypeDao;
import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.service.RegistrationResult;
import ru.course.employmentbureau.service.RegistrationService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RegistrationController {
    private final RegistrationService registrationService;
    private final ActivityTypeDao activityTypeDao;

    public RegistrationController() {
        this(new RegistrationService(), new ActivityTypeDao());
    }

    public RegistrationController(RegistrationService registrationService, ActivityTypeDao activityTypeDao) {
        this.registrationService = registrationService;
        this.activityTypeDao = activityTypeDao;
    }

    public RegistrationResult registerApplicant(String login, String password, String repeatPassword,
                                                String firstName, String lastName, String patronymic,
                                                String phone, String email, String qualification, String resume) {
        Applicant applicant = new Applicant();
        applicant.setFirstName(firstName);
        applicant.setLastName(lastName);
        applicant.setPatronymic(patronymic);
        applicant.setPhone(phone);
        applicant.setEmail(email);
        applicant.setQualification(qualification);
        applicant.setResume(resume);

        return registrationService.registerApplicant(login, password, repeatPassword, applicant);
    }

    public RegistrationResult registerEmployer(String login, String password, String repeatPassword,
                                               ActivityType activityType, String organizationName, String address,
                                               String phone, String contactPerson) {
        Employer employer = new Employer();

        if (activityType != null) {
            employer.setIdActivityType(activityType.getIdActivityType());
        }

        employer.setOrganizationName(organizationName);
        employer.setAddress(address);
        employer.setPhone(phone);
        employer.setContactPerson(contactPerson);

        return registrationService.registerEmployer(login, password, repeatPassword, employer);
    }

    public List<ActivityType> findAllActivityTypes() {
        try {
            return activityTypeDao.findAll();
        } catch (SQLException exception) {
            return new ArrayList<>();
        }
    }
}
