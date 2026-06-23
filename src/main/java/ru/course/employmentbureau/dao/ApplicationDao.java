package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDao {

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

    private Application mapApplication(ResultSet resultSet) throws SQLException {
        return new Application(
                resultSet.getInt("id_application"),
                resultSet.getInt("id_applicant"),
                resultSet.getInt("id_open_vacancy"),
                resultSet.getString("application_status")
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
