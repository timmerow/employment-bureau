package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Employer;
import ru.course.employmentbureau.model.EmployerTableRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmployerDao {

    public List<Employer> findAll() throws SQLException {
        String sql = "SELECT id_employer, id_user, id_activity_type, organization_name, address, phone, contact_person "
                + "FROM employers ORDER BY id_employer";
        List<Employer> employers = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                employers.add(mapEmployer(resultSet));
            }
        }

        return employers;
    }

    public Employer findById(int idEmployer) throws SQLException {
        String sql = "SELECT id_employer, id_user, id_activity_type, organization_name, address, phone, contact_person "
                + "FROM employers WHERE id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapEmployer(resultSet);
                }
            }
        }

        return null;
    }

    public Employer findByUserId(int idUser) throws SQLException {
        String sql = "SELECT id_employer, id_user, id_activity_type, organization_name, address, phone, contact_person "
                + "FROM employers WHERE id_user = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapEmployer(resultSet);
                }
            }
        }

        return null;
    }

    public List<EmployerTableRow> findAllForAdminView() throws SQLException {
        String sql = "SELECT e.id_employer, e.id_user, u.login, u.account_status, a.activity_name, "
                + "e.organization_name, e.address, e.phone, e.contact_person "
                + "FROM employers e "
                + "JOIN users u ON e.id_user = u.id_user "
                + "JOIN activity_types a ON e.id_activity_type = a.id_activity_type "
                + "ORDER BY e.id_employer";
        List<EmployerTableRow> employers = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                employers.add(mapEmployerTableRow(resultSet));
            }
        }

        return employers;
    }

    public boolean existsByOrganizationName(String organizationName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM employers WHERE organization_name = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, organizationName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean existsByOrganizationNameExceptId(String organizationName, int idEmployer) throws SQLException {
        String sql = "SELECT COUNT(*) FROM employers WHERE organization_name = ? AND id_employer <> ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, organizationName);
            statement.setInt(2, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean hasVacancies(int idEmployer) throws SQLException {
        String sql = "SELECT COUNT(*) FROM open_vacancies WHERE id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public int create(Employer employer) throws SQLException {
        String sql = "INSERT INTO employers (id_user, id_activity_type, organization_name, address, phone, contact_person) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, employer.getIdUser());
            statement.setInt(2, employer.getIdActivityType());
            statement.setString(3, employer.getOrganizationName());
            statement.setString(4, employer.getAddress());
            statement.setString(5, employer.getPhone());
            statement.setString(6, employer.getContactPerson());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    public boolean update(Employer employer) throws SQLException {
        String sql = "UPDATE employers SET id_activity_type = ?, organization_name = ?, address = ?, phone = ?, "
                + "contact_person = ? WHERE id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employer.getIdActivityType());
            statement.setString(2, employer.getOrganizationName());
            statement.setString(3, employer.getAddress());
            statement.setString(4, employer.getPhone());
            statement.setString(5, employer.getContactPerson());
            statement.setInt(6, employer.getIdEmployer());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idEmployer) throws SQLException {
        String sql = "DELETE FROM employers WHERE id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            return statement.executeUpdate() > 0;
        }
    }

    private Employer mapEmployer(ResultSet resultSet) throws SQLException {
        return new Employer(
                resultSet.getInt("id_employer"),
                resultSet.getInt("id_user"),
                resultSet.getInt("id_activity_type"),
                resultSet.getString("organization_name"),
                resultSet.getString("address"),
                resultSet.getString("phone"),
                resultSet.getString("contact_person")
        );
    }

    private EmployerTableRow mapEmployerTableRow(ResultSet resultSet) throws SQLException {
        return new EmployerTableRow(
                resultSet.getInt("id_employer"),
                resultSet.getInt("id_user"),
                resultSet.getString("login"),
                resultSet.getString("account_status"),
                resultSet.getString("activity_name"),
                resultSet.getString("organization_name"),
                resultSet.getString("address"),
                resultSet.getString("phone"),
                resultSet.getString("contact_person")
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
