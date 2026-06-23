package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.ConfirmedApplicationRow;
import ru.course.employmentbureau.model.EmploymentDocumentTableRow;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.EmploymentDocumentResult;
import ru.course.employmentbureau.service.EmploymentDocumentService;

import java.util.List;

public class EmploymentDocumentController {
    private final EmploymentDocumentService employmentDocumentService;

    public EmploymentDocumentController(User currentUser) {
        employmentDocumentService = new EmploymentDocumentService(currentUser);
    }

    public List<EmploymentDocumentTableRow> findDocumentsForCurrentUser() {
        return employmentDocumentService.findDocumentsForCurrentUser();
    }

    public List<ConfirmedApplicationRow> findConfirmedApplicationsWithoutDocument() {
        return employmentDocumentService.findConfirmedApplicationsWithoutDocument();
    }

    public EmploymentDocumentResult createDocument(ConfirmedApplicationRow application, String positionTitle,
                                                   String commissionAmount) {
        return employmentDocumentService.createDocument(application, positionTitle, commissionAmount);
    }

    public String getRoleName() {
        return employmentDocumentService.getRoleName();
    }
}
