package dao;

import db.DatabaseConnection;
import model.OpenVacancy;
import model.VacancyTableRow;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OpenVacancyDao {
    private static final String VIEW_SELECT = "SELECT v.id_open_vacancy, v.id_employer, v.id_profession, "
            + "e.organization_name, p.profession_name, v.position_title, v.vacancy_status, v.salary_from, "
            + "v.salary_to, v.created_at, v.closed_at, v.description, v.requirements "
            + "FROM open_vacancies v "
            + "JOIN employers e ON v.id_employer = e.id_employer "
            + "JOIN professions p ON v.id_profession = p.id_profession ";

    public List<OpenVacancy> findAll() throws SQLException {
        String sql = "SELECT id_open_vacancy, id_employer, id_profession, vacancy_status, description, "
                + "salary_from, salary_to, closed_at, created_at, requirements, position_title "
                + "FROM open_vacancies ORDER BY id_open_vacancy";
        return findBySqlWithoutParameters(sql);
    }

    public List<OpenVacancy> findOpenVacancies() throws SQLException {
        String sql = "SELECT id_open_vacancy, id_employer, id_profession, vacancy_status, description, "
                + "salary_from, salary_to, closed_at, created_at, requirements, position_title "
                + "FROM open_vacancies WHERE vacancy_status = ? ORDER BY created_at DESC";
        List<OpenVacancy> vacancies = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Открыта");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    vacancies.add(mapOpenVacancy(resultSet));
                }
            }
        }

        return vacancies;
    }

    public List<OpenVacancy> findByEmployerId(int idEmployer) throws SQLException {
        String sql = "SELECT id_open_vacancy, id_employer, id_profession, vacancy_status, description, "
                + "salary_from, salary_to, closed_at, created_at, requirements, position_title "
                + "FROM open_vacancies WHERE id_employer = ? ORDER BY created_at DESC";
        List<OpenVacancy> vacancies = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    vacancies.add(mapOpenVacancy(resultSet));
                }
            }
        }

        return vacancies;
    }

    public OpenVacancy findById(int idOpenVacancy) throws SQLException {
        String sql = "SELECT id_open_vacancy, id_employer, id_profession, vacancy_status, description, "
                + "salary_from, salary_to, closed_at, created_at, requirements, position_title "
                + "FROM open_vacancies WHERE id_open_vacancy = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idOpenVacancy);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapOpenVacancy(resultSet);
                }
            }
        }

        return null;
    }

    public List<VacancyTableRow> findAllForView() throws SQLException {
        String sql = VIEW_SELECT + "ORDER BY v.created_at DESC, v.id_open_vacancy DESC";
        return findTableRowsWithoutParameters(sql);
    }

    public List<VacancyTableRow> findOpenForApplicantView() throws SQLException {
        String sql = VIEW_SELECT + "WHERE v.vacancy_status = ? ORDER BY v.created_at DESC, v.id_open_vacancy DESC";
        List<VacancyTableRow> vacancies = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Открыта");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    vacancies.add(mapVacancyTableRow(resultSet));
                }
            }
        }

        return vacancies;
    }

    public List<VacancyTableRow> findOpenForApplicantViewByActivityType(int idActivityType) throws SQLException {
        String sql = VIEW_SELECT
                + "WHERE v.vacancy_status = ? AND e.id_activity_type = ? "
                + "ORDER BY v.created_at DESC, v.id_open_vacancy DESC";
        List<VacancyTableRow> vacancies = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Открыта");
            statement.setInt(2, idActivityType);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    vacancies.add(mapVacancyTableRow(resultSet));
                }
            }
        }

        return vacancies;
    }

    public List<VacancyTableRow> findByEmployerIdForView(int idEmployer) throws SQLException {
        String sql = VIEW_SELECT + "WHERE v.id_employer = ? ORDER BY v.created_at DESC, v.id_open_vacancy DESC";
        List<VacancyTableRow> vacancies = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    vacancies.add(mapVacancyTableRow(resultSet));
                }
            }
        }

        return vacancies;
    }

    public boolean belongsToEmployer(int idOpenVacancy, int idEmployer) throws SQLException {
        String sql = "SELECT COUNT(*) FROM open_vacancies WHERE id_open_vacancy = ? AND id_employer = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idOpenVacancy);
            statement.setInt(2, idEmployer);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public int create(OpenVacancy vacancy) throws SQLException {
        String sql = "INSERT INTO open_vacancies (id_employer, id_profession, vacancy_status, description, "
                + "salary_from, salary_to, closed_at, requirements, position_title) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, vacancy.getIdEmployer());
            statement.setInt(2, vacancy.getIdProfession());
            statement.setString(3, vacancy.getVacancyStatus());
            statement.setString(4, vacancy.getDescription());
            statement.setBigDecimal(5, vacancy.getSalaryFrom());
            statement.setBigDecimal(6, vacancy.getSalaryTo());
            statement.setDate(7, toSqlDate(vacancy.getClosedAt()));
            statement.setString(8, vacancy.getRequirements());
            statement.setString(9, vacancy.getPositionTitle());
            statement.executeUpdate();

            return readGeneratedId(statement);
        }
    }

    public boolean update(OpenVacancy vacancy) throws SQLException {
        String sql = "UPDATE open_vacancies SET id_employer = ?, id_profession = ?, vacancy_status = ?, "
                + "description = ?, salary_from = ?, salary_to = ?, closed_at = ?, requirements = ?, "
                + "position_title = ? WHERE id_open_vacancy = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vacancy.getIdEmployer());
            statement.setInt(2, vacancy.getIdProfession());
            statement.setString(3, vacancy.getVacancyStatus());
            statement.setString(4, vacancy.getDescription());
            statement.setBigDecimal(5, vacancy.getSalaryFrom());
            statement.setBigDecimal(6, vacancy.getSalaryTo());
            statement.setDate(7, toSqlDate(vacancy.getClosedAt()));
            statement.setString(8, vacancy.getRequirements());
            statement.setString(9, vacancy.getPositionTitle());
            statement.setInt(10, vacancy.getIdOpenVacancy());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean closeVacancy(int idOpenVacancy) throws SQLException {
        String sql = "UPDATE open_vacancies SET vacancy_status = ?, closed_at = CURRENT_DATE WHERE id_open_vacancy = ?";
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Закрыта");
            statement.setInt(2, idOpenVacancy);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean closeVacancy(int idOpenVacancy, Connection connection) throws SQLException {
        String sql = "UPDATE open_vacancies SET vacancy_status = ?, closed_at = CURRENT_DATE WHERE id_open_vacancy = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Закрыта");
            statement.setInt(2, idOpenVacancy);

            return statement.executeUpdate() > 0;
        }
    }

    private List<OpenVacancy> findBySqlWithoutParameters(String sql) throws SQLException {
        List<OpenVacancy> vacancies = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                vacancies.add(mapOpenVacancy(resultSet));
            }
        }

        return vacancies;
    }

    private List<VacancyTableRow> findTableRowsWithoutParameters(String sql) throws SQLException {
        List<VacancyTableRow> vacancies = new ArrayList<>();
        Connection connection = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                vacancies.add(mapVacancyTableRow(resultSet));
            }
        }

        return vacancies;
    }

    private OpenVacancy mapOpenVacancy(ResultSet resultSet) throws SQLException {
        return new OpenVacancy(
                resultSet.getInt("id_open_vacancy"),
                resultSet.getInt("id_employer"),
                resultSet.getInt("id_profession"),
                resultSet.getString("vacancy_status"),
                resultSet.getString("description"),
                resultSet.getBigDecimal("salary_from"),
                resultSet.getBigDecimal("salary_to"),
                toLocalDate(resultSet.getDate("closed_at")),
                toLocalDateTime(resultSet.getTimestamp("created_at")),
                resultSet.getString("requirements"),
                resultSet.getString("position_title")
        );
    }

    private VacancyTableRow mapVacancyTableRow(ResultSet resultSet) throws SQLException {
        return new VacancyTableRow(
                resultSet.getInt("id_open_vacancy"),
                resultSet.getInt("id_employer"),
                resultSet.getInt("id_profession"),
                resultSet.getString("organization_name"),
                resultSet.getString("profession_name"),
                resultSet.getString("position_title"),
                resultSet.getString("vacancy_status"),
                resultSet.getBigDecimal("salary_from"),
                resultSet.getBigDecimal("salary_to"),
                toLocalDateTime(resultSet.getTimestamp("created_at")),
                toLocalDate(resultSet.getDate("closed_at")),
                resultSet.getString("description"),
                resultSet.getString("requirements")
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
