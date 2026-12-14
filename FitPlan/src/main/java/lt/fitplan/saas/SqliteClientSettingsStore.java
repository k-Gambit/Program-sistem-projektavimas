package lt.fitplan.saas;

import lt.fitplan.ClientSettings;
import java.sql.*;

/** SaaS nustatymai saugomi SQLite, o ne sesijoje ar proceso atmintyje. */
public class SqliteClientSettingsStore {
    private final String url;

    public SqliteClientSettingsStore(String path) {
        url = "jdbc:sqlite:" + path;
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS client_settings (
                        client_id TEXT PRIMARY KEY,
                        bendra_vp_j INTEGER NOT NULL CHECK(bendra_vp_j IN (0, 1))
                    )
                    """);
            statement.execute("INSERT OR IGNORE INTO client_settings VALUES ('A', 1), ('B', 0)");
        } catch (SQLException e) {
            throw new IllegalStateException("Nepavyko paruošti klientų nustatymų", e);
        }
    }

    private Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA busy_timeout = 5000");
            return connection;
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }

    public ClientSettings get(String clientId) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT bendra_vp_j FROM client_settings WHERE client_id = ?")) {
            statement.setString(1, clientId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new IllegalArgumentException("Nežinomas klientas");
                return new ClientSettings(result.getBoolean(1));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Nepavyko gauti nustatymų", e);
        }
    }

    public ClientSettings setBendraVpJ(String clientId, boolean useJ) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE client_settings SET bendra_vp_j = ? WHERE client_id = ?")) {
            statement.setBoolean(1, useJ);
            statement.setString(2, clientId);
            if (statement.executeUpdate() != 1) throw new IllegalArgumentException("Nežinomas klientas");
            return new ClientSettings(useJ);
        } catch (SQLException e) {
            throw new IllegalStateException("Nepavyko pakeisti nustatymų", e);
        }
    }
}
