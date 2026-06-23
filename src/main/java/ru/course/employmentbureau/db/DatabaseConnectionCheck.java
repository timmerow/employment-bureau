package ru.course.employmentbureau.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseConnectionCheck {

    public int countRoles() throws SQLException {
        String sql = "SELECT COUNT(*) FROM roles";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    public static void main(String[] args) {
        try {
            int count = new DatabaseConnectionCheck().countRoles();
            System.out.println("Подключение к БД успешно. Количество ролей: " + count);
        } catch (SQLException | IllegalStateException exception) {
            System.err.println("Не удалось подключиться к базе данных employment_bureau.");
            System.err.println(exception.getMessage());
        }
    }
}
