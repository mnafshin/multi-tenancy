package info.mnafshin.multitenancy.integration;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SharedSchemaIsolationIntegrationTest extends PostgresIntegrationTestSupport {

    @Test
    void tenantFilterKeepsDataIsolatedInSharedSchema() throws Exception {
        try (Connection connection = adminConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS orders_shared");
            statement.execute("""
                    CREATE TABLE orders_shared (
                        id SERIAL PRIMARY KEY,
                        tenant_id TEXT NOT NULL,
                        amount NUMERIC(12,2) NOT NULL
                    )
                    """);
            statement.execute("INSERT INTO orders_shared(tenant_id, amount) VALUES ('tenant_a', 100.00)");
            statement.execute("INSERT INTO orders_shared(tenant_id, amount) VALUES ('tenant_b', 200.00)");
        }

        assertEquals(1, countForTenant("tenant_a"));
        assertEquals(1, countForTenant("tenant_b"));
    }

    private int countForTenant(String tenantId) throws Exception {
        try (Connection connection = adminConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM orders_shared WHERE tenant_id = ?")) {
            preparedStatement.setString(1, tenantId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }
}

