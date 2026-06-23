package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportDao {

    public BigDecimal getTotalCommissionAmount() throws SQLException {
        String sql = "SELECT COALESCE(SUM(commission_amount), 0) FROM employment_documents";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }

    public BigDecimal getTotalCommissionAmountByEmployerId(int idEmployer) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.commission_amount), 0) "
                + "FROM employment_documents d "
                + "JOIN applications a ON d.id_application = a.id_application "
                + "JOIN open_vacancies v ON a.id_open_vacancy = v.id_open_vacancy "
                + "WHERE v.id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }

    public int countVacanciesByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM open_vacancies WHERE vacancy_status = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            return readCount(statement);
        }
    }

    public int countVacanciesByStatusAndEmployerId(String status, int idEmployer) throws SQLException {
        String sql = "SELECT COUNT(*) FROM open_vacancies WHERE vacancy_status = ? AND id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, idEmployer);
            return readCount(statement);
        }
    }

    public int countApplicationsByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications WHERE application_status = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            return readCount(statement);
        }
    }

    public int countApplicationsByStatusAndApplicantId(String status, int idApplicant) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications WHERE application_status = ? AND id_applicant = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, idApplicant);
            return readCount(statement);
        }
    }

    public int countApplicationsByEmployerId(int idEmployer) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications a "
                + "JOIN open_vacancies v ON a.id_open_vacancy = v.id_open_vacancy "
                + "WHERE v.id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);
            return readCount(statement);
        }
    }

    public int countDocumentsByApplicantId(int idApplicant) throws SQLException {
        String sql = "SELECT COUNT(*) FROM employment_documents d "
                + "JOIN applications a ON d.id_application = a.id_application "
                + "WHERE a.id_applicant = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplicant);
            return readCount(statement);
        }
    }

    private int readCount(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }
}
