package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Profession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProfessionDao {

    public List<Profession> findAll() throws SQLException {
        String sql = "SELECT id_profession, profession_name FROM professions ORDER BY profession_name";
        List<Profession> professions = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                professions.add(mapProfession(resultSet));
            }
        }

        return professions;
    }

    public Profession findById(int idProfession) throws SQLException {
        String sql = "SELECT id_profession, profession_name FROM professions WHERE id_profession = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProfession);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapProfession(resultSet);
                }
            }
        }

        return null;
    }

    public int create(Profession profession) throws SQLException {
        String sql = "INSERT INTO professions (profession_name) VALUES (?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, profession.getProfessionName());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    public boolean existsByName(String professionName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM professions WHERE profession_name = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, professionName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean existsByNameExceptId(String professionName, int idProfession) throws SQLException {
        String sql = "SELECT COUNT(*) FROM professions WHERE profession_name = ? AND id_profession <> ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, professionName);
            statement.setInt(2, idProfession);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean isUsed(int idProfession) throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM open_vacancies WHERE id_profession = ?) + "
                + "(SELECT COUNT(*) FROM applicants_professions WHERE id_profession = ?) + "
                + "(SELECT COUNT(*) FROM professions_activity_types WHERE id_profession = ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProfession);
            statement.setInt(2, idProfession);
            statement.setInt(3, idProfession);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean update(Profession profession) throws SQLException {
        String sql = "UPDATE professions SET profession_name = ? WHERE id_profession = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, profession.getProfessionName());
            statement.setInt(2, profession.getIdProfession());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idProfession) throws SQLException {
        String sql = "DELETE FROM professions WHERE id_profession = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProfession);

            return statement.executeUpdate() > 0;
        }
    }

    private Profession mapProfession(ResultSet resultSet) throws SQLException {
        return new Profession(
                resultSet.getInt("id_profession"),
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
