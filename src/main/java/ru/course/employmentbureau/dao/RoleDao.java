package ru.course.employmentbureau.dao;

import ru.course.employmentbureau.db.DatabaseConnection;
import ru.course.employmentbureau.model.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoleDao {

    public List<Role> findAll() throws SQLException {
        String sql = "SELECT id_role, role_name FROM roles ORDER BY id_role";
        List<Role> roles = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                roles.add(mapRole(resultSet));
            }
        }

        return roles;
    }

    public Role findById(int idRole) throws SQLException {
        String sql = "SELECT id_role, role_name FROM roles WHERE id_role = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idRole);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRole(resultSet);
                }
            }
        }

        return null;
    }

    public Role findByName(String roleName) throws SQLException {
        String sql = "SELECT id_role, role_name FROM roles WHERE role_name = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, roleName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRole(resultSet);
                }
            }
        }

        return null;
    }

    private Role mapRole(ResultSet resultSet) throws SQLException {
        return new Role(
                resultSet.getInt("id_role"),
                resultSet.getString("role_name")
        );
    }
}
