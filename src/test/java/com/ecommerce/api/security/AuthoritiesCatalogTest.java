package com.ecommerce.api.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class AuthoritiesCatalogTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void javaAuthoritiesMatchDatabaseCatalog() {
        Set<String> javaAuthorities = Arrays.stream(Authorities.class.getFields())
                .filter(field -> field.getType().equals(String.class))
                .filter(field -> Modifier.isPublic(field.getModifiers()))
                .filter(field -> Modifier.isStatic(field.getModifiers()))
                .filter(field -> Modifier.isFinal(field.getModifiers()))
                .map(AuthoritiesCatalogTest::readConstant)
                .collect(Collectors.toSet());

        Set<String> javaRoles = Authorities.systemRoles();
        Set<String> javaPermissions = javaAuthorities.stream()
                .filter(authority -> !javaRoles.contains(authority))
                .collect(Collectors.toSet());

        Set<String> databaseRoles = new HashSet<>(jdbcTemplate.queryForList(
                "SELECT name FROM roles WHERE system_role = TRUE", String.class));
        Set<String> databasePermissions = new HashSet<>(jdbcTemplate.queryForList(
                "SELECT name FROM permissions", String.class));

        assertEquals(
                databaseRoles,
                javaRoles,
                "Role constants must match Flyway's system role catalog");
        assertEquals(
                databasePermissions,
                javaPermissions,
                "Permission constants must match Flyway's permission catalog");
    }

    private static String readConstant(Field field) {
        try {
            return (String) field.get(null);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Cannot read authority constant: " + field.getName(), exception);
        }
    }
}
