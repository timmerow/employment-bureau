package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.ActivityType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ActivityTypeDao {

    public List<ActivityType> findAll() throws SQLException {
        String sql = "SELECT id_activity_type, activity_name FROM activity_types ORDER BY activity_name";
        List<ActivityType> activityTypes = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                activityTypes.add(mapActivityType(resultSet));
            }
        }

        return activityTypes;
    }

    public ActivityType findById(int idActivityType) throws SQLException {
        String sql = "SELECT id_activity_type, activity_name FROM activity_types WHERE id_activity_type = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idActivityType);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapActivityType(resultSet);
                }
            }
        }

        return null;
    }

    public int create(ActivityType activityType) throws SQLException {
        String sql = "INSERT INTO activity_types (activity_name) VALUES (?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, activityType.getActivityName());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    public boolean existsByName(String activityName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM activity_types WHERE activity_name = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, activityName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean existsByNameExceptId(String activityName, int idActivityType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM activity_types WHERE activity_name = ? AND id_activity_type <> ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, activityName);
            statement.setInt(2, idActivityType);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean isUsed(int idActivityType) throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM employers WHERE id_activity_type = ?) + "
                + "(SELECT COUNT(*) FROM professions_activity_types WHERE id_activity_type = ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idActivityType);
            statement.setInt(2, idActivityType);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean update(ActivityType activityType) throws SQLException {
        String sql = "UPDATE activity_types SET activity_name = ? WHERE id_activity_type = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, activityType.getActivityName());
            statement.setInt(2, activityType.getIdActivityType());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idActivityType) throws SQLException {
        String sql = "DELETE FROM activity_types WHERE id_activity_type = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idActivityType);

            return statement.executeUpdate() > 0;
        }
    }

    private ActivityType mapActivityType(ResultSet resultSet) throws SQLException {
        return new ActivityType(
                resultSet.getInt("id_activity_type"),
                resultSet.getString("activity_name")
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
