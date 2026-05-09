package info.mnafshin.multitenancy.integration;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static java.sql.DriverManager.getConnection;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HybridIsolationIntegrationTest extends PostgresIntegrationTestSupport {

    @Test
    void appFilterAndRlsProvideDefenseInDepth() throws Exception {
        try (Connection connection = adminConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS orders_hybrid CASCADE");
            statement.execute("DROP ROLE IF EXISTS app_user");

            statement.execute("CREATE TABLE orders_hybrid (id SERIAL PRIMARY KEY, tenant_id TEXT NOT NULL, amount NUMERIC(12,2) NOT NULL)");
            statement.execute("INSERT INTO orders_hybrid(tenant_id, amount) VALUES ('tenant_a', 100.00)");
            statement.execute("INSERT INTO orders_hybrid(tenant_id, amount) VALUES ('tenant_b', 200.00)");

            statement.execute("ALTER TABLE orders_hybrid ENABLE ROW LEVEL SECURITY");
            statement.execute("CREATE POLICY tenant_isolation_policy ON orders_hybrid USING (tenant_id = current_setting('app.tenant_id')::text)");

            statement.execute("CREATE ROLE app_user LOGIN PASSWORD 'app_pwd'");
            statement.execute("GRANT SELECT ON orders_hybrid TO app_user");
        }

        assertEquals(1, countWithAppFilterAndRls("tenant_a", "tenant_a"));
        assertEquals(0, countWithAppFilterAndRls("tenant_a", "tenant_b"));
        assertEquals(1, countBypassAttemptBlockedByRls("tenant_b"));
    }

    private int countWithAppFilterAndRls(String dbTenantContext, String appTenantFilter) throws Exception {
        try (Connection connection = appUserConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SET app.tenant_id = '" + dbTenantContext + "'");
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT COUNT(*) FROM orders_hybrid WHERE tenant_id = ?")) {
                preparedStatement.setString(1, appTenantFilter);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    return resultSet.getInt(1);
                }
            }
        }
    }

    private int countBypassAttemptBlockedByRls(String dbTenantContext) throws Exception {
        try (Connection connection = appUserConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SET app.tenant_id = '" + dbTenantContext + "'");
            try (ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM orders_hybrid")) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    private Connection appUserConnection() throws Exception {
        return getConnection(POSTGRES.getJdbcUrl(), "app_user", "app_pwd");
    }
}

