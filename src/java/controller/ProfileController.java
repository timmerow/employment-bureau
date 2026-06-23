package controller;

import model.ActivityType;
import model.Applicant;
import model.Employer;
import model.Profession;
import model.User;
import service.ProfileResult;
import service.ProfileService;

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
