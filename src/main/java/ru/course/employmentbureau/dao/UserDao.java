package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.model.UserTableRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    public List<User> findAll() throws SQLException {
        String sql = "SELECT id_user, id_role, login, created_at, account_status, updated_at, password_hash "
                + "FROM users ORDER BY id_user";
        List<User> users = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
        }

        return users;
    }

    public List<UserTableRow> findAllForAdminView() throws SQLException {
        String sql = "SELECT u.id_user, u.login, r.role_name, u.account_status, u.created_at, u.updated_at "
                + "FROM users u JOIN roles r ON u.id_role = r.id_role ORDER BY u.id_user";
        List<UserTableRow> users = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUserTableRow(resultSet));
            }
        }

        return users;
    }

    public User findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, id_role, login, created_at, account_status, updated_at, password_hash "
                + "FROM users WHERE id_user = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }
        }

        return null;
    }

    public User findByLogin(String login) throws SQLException {
        String sql = "SELECT id_user, id_role, login, created_at, account_status, updated_at, password_hash "
                + "FROM users WHERE login = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }
        }

        return null;
    }

    public boolean existsByLogin(String login) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE login = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean existsByLoginExceptId(String login, int idUser) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE login = ? AND id_user <> ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);
            statement.setInt(2, idUser);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public int create(User user) throws SQLException {
        String sql = "INSERT INTO users (id_role, login, account_status, password_hash) VALUES (?, ?, ?, ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, user.getIdRole());
            statement.setString(2, user.getLogin());
            statement.setString(3, user.getAccountStatus());
            statement.setString(4, user.getPasswordHash());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET id_role = ?, login = ?, account_status = ?, password_hash = ? WHERE id_user = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, user.getIdRole());
            statement.setString(2, user.getLogin());
            statement.setString(3, user.getAccountStatus());
            statement.setString(4, user.getPasswordHash());
            statement.setInt(5, user.getIdUser());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateLogin(int idUser, String login) throws SQLException {
        String sql = "UPDATE users SET login = ? WHERE id_user = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);
            statement.setInt(2, idUser);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int idUser, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id_user = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setInt(2, idUser);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int idUser, String accountStatus) throws SQLException {
        String sql = "UPDATE users SET account_status = ? WHERE id_user = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountStatus);
            statement.setInt(2, idUser);

            return statement.executeUpdate() > 0;
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("id_user"),
                resultSet.getInt("id_role"),
                resultSet.getString("login"),
                toLocalDateTime(resultSet.getTimestamp("created_at")),
                resultSet.getString("account_status"),
                toLocalDateTime(resultSet.getTimestamp("updated_at")),
                resultSet.getString("password_hash")
        );
    }

    private UserTableRow mapUserTableRow(ResultSet resultSet) throws SQLException {
        return new UserTableRow(
                resultSet.getInt("id_user"),
                resultSet.getString("login"),
                resultSet.getString("role_name"),
                resultSet.getString("account_status"),
                toLocalDateTime(resultSet.getTimestamp("created_at")),
                toLocalDateTime(resultSet.getTimestamp("updated_at"))
        );
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        if (timestamp == null) {
            return null;
        }

        return timestamp.toLocalDateTime();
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
