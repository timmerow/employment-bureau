package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.Applicant;
import ru.course.employmentbureau.model.ApplicantTableRow;
import ru.course.employmentbureau.model.Profession;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ApplicantAdminResult;
import ru.course.employmentbureau.service.ApplicantAdminService;

import java.util.List;

public class ApplicantAdminController {
    private final ApplicantAdminService applicantAdminService;

    public ApplicantAdminController(User currentUser) {
        applicantAdminService = new ApplicantAdminService(currentUser);
    }

    public List<ApplicantTableRow> findAllApplicants() {
        return applicantAdminService.findAllApplicants();
    }

    public List<Profession> findAllProfessions() {
        return applicantAdminService.findAllProfessions();
    }

    public List<Profession> findApplicantProfessions(int idApplicant) {
        return applicantAdminService.findApplicantProfessions(idApplicant);
    }

    public ApplicantAdminResult create(String login, String password, String firstName, String lastName,
                                       String patronymic, String phone, String email, String qualification,
                                       String resume, List<Integer> professionIds) {
        return applicantAdminService.create(login, password,
                buildApplicant(firstName, lastName, patronymic, phone, email, qualification, resume), professionIds);
    }

    public ApplicantAdminResult update(ApplicantTableRow selectedApplicant, String firstName, String lastName,
                                       String patronymic, String phone, String email, String qualification,
                                       String resume, List<Integer> professionIds) {
        return applicantAdminService.update(selectedApplicant,
                buildApplicant(firstName, lastName, patronymic, phone, email, qualification, resume), professionIds);
    }

    public ApplicantAdminResult delete(ApplicantTableRow applicant) {
        return applicantAdminService.delete(applicant);
    }

    private Applicant buildApplicant(String firstName, String lastName, String patronymic, String phone,
                                     String email, String qualification, String resume) {
        Applicant applicant = new Applicant();
        applicant.setFirstName(firstName);
        applicant.setLastName(lastName);
        applicant.setPatronymic(patronymic);
        applicant.setPhone(phone);
        applicant.setEmail(email);
        applicant.setQualification(qualification);
        applicant.setResume(resume);
        return applicant;
    }
}
