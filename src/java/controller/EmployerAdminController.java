package controller;

import model.ActivityType;
import model.Employer;
import model.EmployerTableRow;
import model.User;
import service.EmployerAdminResult;
import service.EmployerAdminService;

import java.util.List;

public class EmployerAdminController {
    private final EmployerAdminService employerAdminService;

    public EmployerAdminController(User currentUser) {
        employerAdminService = new EmployerAdminService(currentUser);
    }

    public List<EmployerTableRow> findAllEmployers() {
        return employerAdminService.findAllEmployers();
    }

    public List<ActivityType> findAllActivityTypes() {
        return employerAdminService.findAllActivityTypes();
    }

    public EmployerAdminResult create(String login, String password, ActivityType activityType,
                                      String organizationName, String address, String phone, String contactPerson) {
        return employerAdminService.create(login, password,
                buildEmployer(activityType, organizationName, address, phone, contactPerson));
    }

    public EmployerAdminResult update(EmployerTableRow selectedEmployer, ActivityType activityType,
                                      String organizationName, String address, String phone, String contactPerson) {
        return employerAdminService.update(selectedEmployer,
                buildEmployer(activityType, organizationName, address, phone, contactPerson));
    }

    public EmployerAdminResult delete(EmployerTableRow employer) {
        return employerAdminService.delete(employer);
    }

    private Employer buildEmployer(ActivityType activityType, String organizationName, String address,
                                   String phone, String contactPerson) {
        Employer employer = new Employer();
        if (activityType != null) {
            employer.setIdActivityType(activityType.getIdActivityType());
        }
        employer.setOrganizationName(organizationName);
        employer.setAddress(address);
        employer.setPhone(phone);
        employer.setContactPerson(contactPerson);
        return employer;
    }
}
