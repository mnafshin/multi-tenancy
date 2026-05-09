package info.mnafshin.multitenancy.integration;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SchemaPerTenantIsolationIntegrationTest extends PostgresIntegrationTestSupport {

    @Test
    void searchPathRoutesQueriesToTenantSchema() throws Exception {
        try (Connection connection = adminConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP SCHEMA IF EXISTS tenant_a CASCADE");
            statement.execute("DROP SCHEMA IF EXISTS tenant_b CASCADE");
            statement.execute("CREATE SCHEMA tenant_a");
            statement.execute("CREATE SCHEMA tenant_b");

            statement.execute("CREATE TABLE tenant_a.orders (id SERIAL PRIMARY KEY, amount NUMERIC(12,2) NOT NULL)");
            statement.execute("CREATE TABLE tenant_b.orders (id SERIAL PRIMARY KEY, amount NUMERIC(12,2) NOT NULL)");
            statement.execute("INSERT INTO tenant_a.orders(amount) VALUES (100.00)");
            statement.execute("INSERT INTO tenant_b.orders(amount) VALUES (200.00)");
        }

        assertEquals(1, countUsingSearchPath("tenant_a"));
        assertEquals(1, countUsingSearchPath("tenant_b"));
    }

    private int countUsingSearchPath(String schema) throws Exception {
        try (Connection connection = adminConnection(); Statement statement = connection.createStatement()) {
            statement.execute("SET search_path TO " + schema + ", public");
            try (ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM orders")) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }
}

