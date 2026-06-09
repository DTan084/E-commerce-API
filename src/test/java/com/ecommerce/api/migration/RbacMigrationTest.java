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

    @Test
    void shouldUpgradeLegacyRolesToEnterpriseRoleMatrix() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:enterprise_rbac_migration;MODE=MySQL;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");

        Flyway.configure()
                .dataSource(dataSource)
                .target(MigrationVersion.fromVersion("2"))
                .load()
                .migrate();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO users (
                        email, password_hash, name, created_at, deleted
                    ) VALUES
                        ('customer@example.com', 'hash', 'Customer', CURRENT_TIMESTAMP, FALSE),
                        ('manager@example.com', 'hash', 'Manager', CURRENT_TIMESTAMP, FALSE)
                    """);
            statement.executeUpdate("""
                    INSERT INTO user_roles (user_id, role_id)
                    SELECT u.id, r.id
                    FROM users u
                    JOIN roles r ON
                        (u.email = 'customer@example.com' AND r.name = 'ROLE_USER')
                        OR (u.email = 'manager@example.com' AND r.name = 'ROLE_MANAGER')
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
                    WHERE u.email = 'customer@example.com'
                      AND r.name = 'ROLE_CUSTOMER'
                    """));
            assertEquals(2, queryCount(statement, """
                    SELECT COUNT(*)
                    FROM users u
                    JOIN user_roles ur ON ur.user_id = u.id
                    JOIN roles r ON r.id = ur.role_id
                    WHERE u.email = 'manager@example.com'
                      AND r.name IN ('ROLE_CATALOG_MANAGER', 'ROLE_ORDER_MANAGER')
                    """));
            assertEquals(0, queryCount(statement, """
                    SELECT COUNT(*)
                    FROM roles
                    WHERE name IN ('ROLE_USER', 'ROLE_MANAGER')
                    """));
            assertEquals(25, queryCount(statement, "SELECT COUNT(*) FROM permissions"));
            assertEquals(25, queryCount(statement, """
                    SELECT COUNT(*)
                    FROM role_permissions rp
                    JOIN roles r ON r.id = rp.role_id
                    WHERE r.name = 'ROLE_ADMIN'
                    """));
            assertEquals(5, rolePermissionCount(statement, "ROLE_CUSTOMER"));
            assertEquals(8, rolePermissionCount(statement, "ROLE_CATALOG_MANAGER"));
            assertEquals(2, rolePermissionCount(statement, "ROLE_ORDER_MANAGER"));
            assertEquals(2, rolePermissionCount(statement, "ROLE_SUPPORT"));
            assertEquals(8, rolePermissionCount(statement, "ROLE_RBAC_ADMIN"));
        }
    }

    private int rolePermissionCount(Statement statement, String roleName) throws Exception {
        return queryCount(statement, """
                SELECT COUNT(*)
                FROM role_permissions rp
                JOIN roles r ON r.id = rp.role_id
                WHERE r.name = '%s'
                """.formatted(roleName));
    }

    private int queryCount(Statement statement, String sql) throws Exception {
        try (ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}
