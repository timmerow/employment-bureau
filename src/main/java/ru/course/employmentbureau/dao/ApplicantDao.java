package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Applicant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ApplicantDao {

    public List<Applicant> findAll() throws SQLException {
        String sql = "SELECT id_applicant, id_user, first_name, last_name, patronymic, phone, email, resume, qualification "
                + "FROM applicants ORDER BY id_applicant";
        List<Applicant> applicants = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                applicants.add(mapApplicant(resultSet));
            }
        }

        return applicants;
    }

    public Applicant findById(int idApplicant) throws SQLException {
        String sql = "SELECT id_applicant, id_user, first_name, last_name, patronymic, phone, email, resume, qualification "
                + "FROM applicants WHERE id_applicant = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idApplicant);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapApplicant(resultSet);
                }
            }
        }

        return null;
    }

    public Applicant findByUserId(int idUser) throws SQLException {
        String sql = "SELECT id_applicant, id_user, first_name, last_name, patronymic, phone, email, resume, qualification "
                + "FROM applicants WHERE id_user = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapApplicant(resultSet);
                }
            }
        }

        return null;
    }

    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applicants WHERE email = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean existsByEmailExceptId(String email, int idApplicant) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applicants WHERE email = ? AND id_applicant <> ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setInt(2, idApplicant);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean existsByPhone(String phone) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applicants WHERE phone = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phone);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean existsByPhoneExceptId(String phone, int idApplicant) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applicants WHERE phone = ? AND id_applicant <> ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phone);
            statement.setInt(2, idApplicant);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public int create(Applicant applicant) throws SQLException {
        String sql = "INSERT INTO applicants (id_user, first_name, last_name, patronymic, phone, email, resume, qualification) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, applicant.getIdUser());
            statement.setString(2, applicant.getFirstName());
            statement.setString(3, applicant.getLastName());
            statement.setString(4, applicant.getPatronymic());
            statement.setString(5, applicant.getPhone());
            statement.setString(6, applicant.getEmail());
            statement.setString(7, applicant.getResume());
            statement.setString(8, applicant.getQualification());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    public boolean update(Applicant applicant) throws SQLException {
        String sql = "UPDATE applicants SET first_name = ?, last_name = ?, patronymic = ?, phone = ?, email = ?, "
                + "resume = ?, qualification = ? WHERE id_applicant = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, applicant.getFirstName());
            statement.setString(2, applicant.getLastName());
            statement.setString(3, applicant.getPatronymic());
            statement.setString(4, applicant.getPhone());
            statement.setString(5, applicant.getEmail());
            statement.setString(6, applicant.getResume());
            statement.setString(7, applicant.getQualification());
            statement.setInt(8, applicant.getIdApplicant());

            return statement.executeUpdate() > 0;
        }
    }

    private Applicant mapApplicant(ResultSet resultSet) throws SQLException {
        return new Applicant(
                resultSet.getInt("id_applicant"),
                resultSet.getInt("id_user"),
                resultSet.getString("first_name"),
                resultSet.getString("last_name"),
                resultSet.getString("patronymic"),
                resultSet.getString("phone"),
                resultSet.getString("email"),
                resultSet.getString("resume"),
                resultSet.getString("qualification")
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
