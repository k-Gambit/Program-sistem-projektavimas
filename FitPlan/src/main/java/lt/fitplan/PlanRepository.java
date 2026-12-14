
package lt.fitplan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanRepository {

    private final String databaseUrl;

    public PlanRepository(String databasePath) {
        this.databaseUrl = "jdbc:sqlite:" + databasePath;
        createTable();
    }

    private Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(databaseUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA busy_timeout = 5000");
            return connection;
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }

    private void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS plans (
                    plan_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    client_id TEXT NOT NULL,
                    plan_text TEXT NOT NULL
                )
                """;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Nepavyko sukurti duomenu bazes", e);
        }
    }

    public int savePlan(String clientId, String planText) {
        String sql = """
                INSERT INTO plans (client_id, plan_text)
                VALUES (?, ?)
                """;

        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, clientId);
            statement.setString(2, planText);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new IllegalStateException("Nepavyko gauti plano ID");
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Nepavyko issaugoti plano", e);
        }
    }

    public String getPlan(String clientId, int planId) {
        String sql = """
                SELECT plan_text FROM plans
                WHERE plan_id = ? AND client_id = ?
                """;

        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, planId);
            statement.setString(2, clientId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? result.getString("plan_text")
                        : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Nepavyko gauti plano", e);
        }
    }

    public boolean updatePlan(
            String clientId, int planId, String newText) {

        String sql = """
                UPDATE plans SET plan_text = ?
                WHERE plan_id = ? AND client_id = ?
                """;

        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, newText);
            statement.setInt(2, planId);
            statement.setString(3, clientId);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Nepavyko pakeisti plano", e);
        }
    }

    public List<Integer> getClientPlanIds(String clientId) {
        List<Integer> ids = new ArrayList<>();

        String sql = """
                SELECT plan_id FROM plans
                WHERE client_id = ?
                ORDER BY plan_id
                """;

        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, clientId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    ids.add(result.getInt("plan_id"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Nepavyko gauti planu saraso", e);
        }

        return ids;
    }
}
