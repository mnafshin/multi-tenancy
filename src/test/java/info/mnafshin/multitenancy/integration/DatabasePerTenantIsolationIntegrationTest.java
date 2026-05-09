package info.mnafshin.multitenancy.integration;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabasePerTenantIsolationIntegrationTest extends PostgresIntegrationTestSupport {

    @Test
    void separateDatabasesKeepTenantDataIndependent() throws Exception {
        try (Connection admin = adminConnection(); Statement statement = admin.createStatement()) {
            statement.execute("DROP DATABASE IF EXISTS tenant_a_db WITH (FORCE)");
            statement.execute("DROP DATABASE IF EXISTS tenant_b_db WITH (FORCE)");
            statement.execute("CREATE DATABASE tenant_a_db");
            statement.execute("CREATE DATABASE tenant_b_db");
        }

        createOrdersTableAndSeed("tenant_a_db", 100.00);
        createOrdersTableAndSeed("tenant_b_db", 200.00);

        assertEquals(1, countOrders("tenant_a_db"));
        assertEquals(1, countOrders("tenant_b_db"));
    }

    private void createOrdersTableAndSeed(String databaseName, double amount) throws Exception {
        try (Connection connection = connectionForDatabase(databaseName); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS orders (id SERIAL PRIMARY KEY, amount NUMERIC(12,2) NOT NULL)");
            statement.execute("INSERT INTO orders(amount) VALUES (" + amount + ")");
        }
    }

    private int countOrders(String databaseName) throws Exception {
        try (Connection connection = connectionForDatabase(databaseName);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM orders")) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}

