package controller;

import model.ConfirmedApplicationRow;
import model.EmploymentDocumentTableRow;
import model.User;
import service.EmploymentDocumentResult;
import service.EmploymentDocumentService;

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
