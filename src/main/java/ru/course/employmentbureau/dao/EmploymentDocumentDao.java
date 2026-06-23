package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.EmploymentDocument;
import ru.course.employmentbureau.model.EmploymentDocumentTableRow;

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
    private static final String VIEW_SELECT = "SELECT d.id_employment_document, d.registration_date, "
            + "d.commission_amount, d.position_title, d.id_application, e.organization_name, "
            + "CONCAT(a.last_name, ' ', a.first_name, "
            + "IF(a.patronymic IS NULL OR a.patronymic = '', '', CONCAT(' ', a.patronymic))) AS applicant_full_name, "
            + "p.profession_name, v.id_open_vacancy "
            + "FROM employment_documents d "
            + "JOIN applications ap ON d.id_application = ap.id_application "
            + "JOIN applicants a ON ap.id_applicant = a.id_applicant "
            + "JOIN open_vacancies v ON ap.id_open_vacancy = v.id_open_vacancy "
            + "JOIN employers e ON v.id_employer = e.id_employer "
            + "JOIN professions p ON v.id_profession = p.id_profession ";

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

    public List<EmploymentDocumentTableRow> findAllForView() throws SQLException {
        String sql = VIEW_SELECT + "ORDER BY d.registration_date DESC, d.id_employment_document DESC";
        return findTableRowsWithoutParameters(sql);
    }

    public List<EmploymentDocumentTableRow> findByEmployerIdForView(int idEmployer) throws SQLException {
        String sql = VIEW_SELECT + "WHERE v.id_employer = ? "
                + "ORDER BY d.registration_date DESC, d.id_employment_document DESC";
        List<EmploymentDocumentTableRow> documents = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    documents.add(mapEmploymentDocumentTableRow(resultSet));
                }
            }
        }

        return documents;
    }

    public List<EmploymentDocumentTableRow> findByApplicantIdForView(int idApplicant) throws SQLException {
        String sql = VIEW_SELECT + "WHERE a.id_applicant = ? "
                + "ORDER BY d.registration_date DESC, d.id_employment_document DESC";
        List<EmploymentDocumentTableRow> documents = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplicant);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    documents.add(mapEmploymentDocumentTableRow(resultSet));
                }
            }
        }

        return documents;
    }

    public boolean existsByApplicationId(int idApplication) throws SQLException {
        String sql = "SELECT COUNT(*) FROM employment_documents WHERE id_application = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplication);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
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

    public int create(EmploymentDocument document, Connection connection) throws SQLException {
        String sql = "INSERT INTO employment_documents (id_application, registration_date, commission_amount, position_title) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, document.getIdApplication());
            statement.setDate(2, toSqlDate(document.getRegistrationDate()));
            statement.setBigDecimal(3, document.getCommissionAmount());
            statement.setString(4, document.getPositionTitle());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    private List<EmploymentDocumentTableRow> findTableRowsWithoutParameters(String sql) throws SQLException {
        List<EmploymentDocumentTableRow> documents = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                documents.add(mapEmploymentDocumentTableRow(resultSet));
            }
        }

        return documents;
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

    private EmploymentDocumentTableRow mapEmploymentDocumentTableRow(ResultSet resultSet) throws SQLException {
        return new EmploymentDocumentTableRow(
                resultSet.getInt("id_employment_document"),
                toLocalDate(resultSet.getDate("registration_date")),
                resultSet.getBigDecimal("commission_amount"),
                resultSet.getString("position_title"),
                resultSet.getInt("id_application"),
                resultSet.getString("organization_name"),
                resultSet.getString("applicant_full_name"),
                resultSet.getString("profession_name"),
                resultSet.getInt("id_open_vacancy")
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
