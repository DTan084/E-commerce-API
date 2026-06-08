package com.ecommerce.api.migration;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RbacMigrationTest {

    @Test
    void shouldMigrateExistingUserRoleFromV1ToV2() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:rbac_migration;MODE=MySQL;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");

        Flyway.configure()
                .dataSource(dataSource)
                .target(MigrationVersion.fromVersion("1"))
                .load()
                .migrate();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO users (
                        email, password_hash, name, role, created_at, deleted
                    ) VALUES (
                        'legacy@example.com', 'hash', 'Legacy User',
                        'ROLE_ADMIN', CURRENT_TIMESTAMP, FALSE
                    )
                    """);
        }

        Flyway.configure()
                .dataSource(dataSource)
                .load()
                .migrate();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            assertEquals(1, queryCount(statement, """
                    SELECT COUNT(*)
                    FROM users u
                    JOIN user_roles ur ON ur.user_id = u.id
                    JOIN roles r ON r.id = ur.role_id
                    WHERE u.email = 'legacy@example.com'
                      AND r.name = 'ROLE_ADMIN'
                    """));
            assertEquals(0, queryCount(statement, """
                    SELECT COUNT(*)
                    FROM information_schema.columns
                    WHERE table_name = 'USERS'
                      AND column_name = 'ROLE'
                    """));
        }
    }

    private int queryCount(Statement statement, String sql) throws Exception {
        try (ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}
