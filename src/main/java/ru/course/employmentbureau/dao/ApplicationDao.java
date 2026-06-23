package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Application;
import ru.course.employmentbureau.model.ApplicationTableRow;
import ru.course.employmentbureau.model.ConfirmedApplicationRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDao {
    private static final String VIEW_SELECT = "SELECT ap.id_application, ap.application_status, "
            + "v.id_open_vacancy, e.organization_name, v.position_title, p.profession_name, "
            + "a.id_applicant, CONCAT(a.last_name, ' ', a.first_name, "
            + "IF(a.patronymic IS NULL OR a.patronymic = '', '', CONCAT(' ', a.patronymic))) AS applicant_full_name, "
            + "a.qualification, a.email, a.phone "
            + "FROM applications ap "
            + "JOIN applicants a ON ap.id_applicant = a.id_applicant "
            + "JOIN open_vacancies v ON ap.id_open_vacancy = v.id_open_vacancy "
            + "JOIN employers e ON v.id_employer = e.id_employer "
            + "JOIN professions p ON v.id_profession = p.id_profession ";

    public List<Application> findAll() throws SQLException {
        String sql = "SELECT id_application, id_applicant, id_open_vacancy, application_status "
                + "FROM applications ORDER BY id_application";
        List<Application> applications = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                applications.add(mapApplication(resultSet));
            }
        }

        return applications;
    }

    public List<Application> findByApplicantId(int idApplicant) throws SQLException {
        String sql = "SELECT id_application, id_applicant, id_open_vacancy, application_status "
                + "FROM applications WHERE id_applicant = ? ORDER BY id_application";
        List<Application> applications = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplicant);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    public List<Application> findByOpenVacancyId(int idOpenVacancy) throws SQLException {
        String sql = "SELECT id_application, id_applicant, id_open_vacancy, application_status "
                + "FROM applications WHERE id_open_vacancy = ? ORDER BY id_application";
        List<Application> applications = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idOpenVacancy);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    public List<ApplicationTableRow> findAllForView() throws SQLException {
        String sql = VIEW_SELECT + "ORDER BY ap.id_application DESC";
        return findTableRowsWithoutParameters(sql);
    }

    public List<ApplicationTableRow> findByApplicantIdForView(int idApplicant) throws SQLException {
        String sql = VIEW_SELECT + "WHERE ap.id_applicant = ? ORDER BY ap.id_application DESC";
        List<ApplicationTableRow> applications = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplicant);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    applications.add(mapApplicationTableRow(resultSet));
                }
            }
        }

        return applications;
    }

    public List<ApplicationTableRow> findByEmployerIdForView(int idEmployer) throws SQLException {
        String sql = VIEW_SELECT + "WHERE v.id_employer = ? ORDER BY ap.id_application DESC";
        List<ApplicationTableRow> applications = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    applications.add(mapApplicationTableRow(resultSet));
                }
            }
        }

        return applications;
    }

    public Application findById(int idApplication) throws SQLException {
        String sql = "SELECT id_application, id_applicant, id_open_vacancy, application_status "
                + "FROM applications WHERE id_application = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplication);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapApplication(resultSet);
                }
            }
        }

        return null;
    }

    public int create(Application application) throws SQLException {
        String sql = "INSERT INTO applications (id_applicant, id_open_vacancy, application_status) VALUES (?, ?, ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, application.getIdApplicant());
            statement.setInt(2, application.getIdOpenVacancy());
            statement.setString(3, application.getApplicationStatus());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    public boolean updateStatus(int idApplication, String applicationStatus) throws SQLException {
        String sql = "UPDATE applications SET application_status = ? WHERE id_application = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, applicationStatus);
            statement.setInt(2, idApplication);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean hasActiveApplication(int idApplicant, int idOpenVacancy) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications "
                + "WHERE id_applicant = ? AND id_open_vacancy = ? AND application_status = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplicant);
            statement.setInt(2, idOpenVacancy);
            statement.setString(3, "Ожидает решения");

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean belongsToEmployer(int idApplication, int idEmployer) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications ap "
                + "JOIN open_vacancies v ON ap.id_open_vacancy = v.id_open_vacancy "
                + "WHERE ap.id_application = ? AND v.id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplication);
            statement.setInt(2, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public List<ConfirmedApplicationRow> findConfirmedWithoutDocumentForAdminView() throws SQLException {
        String sql = "SELECT ap.id_application, v.id_open_vacancy, e.organization_name, "
                + "CONCAT(a.last_name, ' ', a.first_name, "
                + "IF(a.patronymic IS NULL OR a.patronymic = '', '', CONCAT(' ', a.patronymic))) AS applicant_full_name, "
                + "v.position_title, p.profession_name "
                + "FROM applications ap "
                + "JOIN applicants a ON ap.id_applicant = a.id_applicant "
                + "JOIN open_vacancies v ON ap.id_open_vacancy = v.id_open_vacancy "
                + "JOIN employers e ON v.id_employer = e.id_employer "
                + "JOIN professions p ON v.id_profession = p.id_profession "
                + "LEFT JOIN employment_documents d ON ap.id_application = d.id_application "
                + "WHERE ap.application_status = ? AND d.id_employment_document IS NULL "
                + "ORDER BY ap.id_application DESC";
        List<ConfirmedApplicationRow> applications = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Подтвержден");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    applications.add(mapConfirmedApplicationRow(resultSet));
                }
            }
        }

        return applications;
    }

    public boolean rejectPendingByVacancyExceptApplication(int idOpenVacancy, int selectedApplicationId,
                                                           Connection connection) throws SQLException {
        String sql = "UPDATE applications SET application_status = ? "
                + "WHERE id_open_vacancy = ? AND id_application <> ? AND application_status = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Отклонен");
            statement.setInt(2, idOpenVacancy);
            statement.setInt(3, selectedApplicationId);
            statement.setString(4, "Ожидает решения");

            return statement.executeUpdate() >= 0;
        }
    }

    private List<ApplicationTableRow> findTableRowsWithoutParameters(String sql) throws SQLException {
        List<ApplicationTableRow> applications = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                applications.add(mapApplicationTableRow(resultSet));
            }
        }

        return applications;
    }

    private Application mapApplication(ResultSet resultSet) throws SQLException {
        return new Application(
                resultSet.getInt("id_application"),
                resultSet.getInt("id_applicant"),
                resultSet.getInt("id_open_vacancy"),
                resultSet.getString("application_status")
        );
    }

    private ApplicationTableRow mapApplicationTableRow(ResultSet resultSet) throws SQLException {
        return new ApplicationTableRow(
                resultSet.getInt("id_application"),
                resultSet.getString("application_status"),
                resultSet.getInt("id_open_vacancy"),
                resultSet.getString("organization_name"),
                resultSet.getString("position_title"),
                resultSet.getString("profession_name"),
                resultSet.getInt("id_applicant"),
                resultSet.getString("applicant_full_name"),
                resultSet.getString("qualification"),
                resultSet.getString("email"),
                resultSet.getString("phone")
        );
    }

    private ConfirmedApplicationRow mapConfirmedApplicationRow(ResultSet resultSet) throws SQLException {
        return new ConfirmedApplicationRow(
                resultSet.getInt("id_application"),
                resultSet.getInt("id_open_vacancy"),
                resultSet.getString("organization_name"),
                resultSet.getString("applicant_full_name"),
                resultSet.getString("position_title"),
                resultSet.getString("profession_name")
        );
    }

    private int readGeneratedId(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.getGeneratedKeys()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }
}
