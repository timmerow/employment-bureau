package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ProfileResult;
import ru.course.employmentbureau.service.ProfileService;

import java.util.List;

public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(User currentUser) {
        profileService = new ProfileService(currentUser);
    }

    public User loadCurrentUser() {
        return profileService.loadCurrentUser();
    }

    public Applicant loadApplicantProfile() {
        return profileService.loadApplicantProfile();
    }

    public Employer loadEmployerProfile() {
        return profileService.loadEmployerProfile();
    }

    public List<ActivityType> findAllActivityTypes() {
        return profileService.findAllActivityTypes();
    }

    public List<Profession> findAllProfessions() {
        return profileService.findAllProfessions();
    }

    public List<Profession> findApplicantProfessions(int idApplicant) {
        return profileService.findApplicantProfessions(idApplicant);
    }

    public ProfileResult updateAccount(String login, String newPassword, String repeatPassword) {
        return profileService.updateAccount(login, newPassword, repeatPassword);
    }

    public ProfileResult updateApplicantProfile(Applicant applicant, List<Integer> professionIds) {
        return profileService.updateApplicantProfile(applicant, professionIds);
    }

    public ProfileResult updateEmployerProfile(Employer employer) {
        return profileService.updateEmployerProfile(employer);
    }
}
