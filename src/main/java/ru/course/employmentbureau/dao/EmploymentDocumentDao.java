package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.EmploymentDocument;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmploymentDocumentDao {

    public List<EmploymentDocument> findAll() throws SQLException {
        String sql = "SELECT id_employment_document, id_application, registration_date, commission_amount, position_title "
                + "FROM employment_documents ORDER BY id_employment_document";
        List<EmploymentDocument> documents = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                documents.add(mapEmploymentDocument(resultSet));
            }
        }

        return documents;
    }

    public EmploymentDocument findById(int idEmploymentDocument) throws SQLException {
        String sql = "SELECT id_employment_document, id_application, registration_date, commission_amount, position_title "
                + "FROM employment_documents WHERE id_employment_document = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmploymentDocument);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapEmploymentDocument(resultSet);
                }
            }
        }

        return null;
    }

    public EmploymentDocument findByApplicationId(int idApplication) throws SQLException {
        String sql = "SELECT id_employment_document, id_application, registration_date, commission_amount, position_title "
                + "FROM employment_documents WHERE id_application = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplication);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapEmploymentDocument(resultSet);
                }
            }
        }

        return null;
    }

    public int create(EmploymentDocument document) throws SQLException {
        String sql = "INSERT INTO employment_documents (id_application, registration_date, commission_amount, position_title) "
                + "VALUES (?, ?, ?, ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, document.getIdApplication());
            statement.setDate(2, toSqlDate(document.getRegistrationDate()));
            statement.setBigDecimal(3, document.getCommissionAmount());
            statement.setString(4, document.getPositionTitle());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    private EmploymentDocument mapEmploymentDocument(ResultSet resultSet) throws SQLException {
        return new EmploymentDocument(
                resultSet.getInt("id_employment_document"),
                resultSet.getInt("id_application"),
                toLocalDate(resultSet.getDate("registration_date")),
                resultSet.getBigDecimal("commission_amount"),
                resultSet.getString("position_title")
        );
    }

    private Date toSqlDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }

        return Date.valueOf(localDate);
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }

        return date.toLocalDate();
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
