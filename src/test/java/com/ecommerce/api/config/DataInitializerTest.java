package com.ecommerce.api.config;

import com.ecommerce.api.repository.CategoryRepository;
import com.ecommerce.api.repository.ProductRepository;
import com.ecommerce.api.repository.UserRepository;
import com.ecommerce.api.security.Authorities;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ecommerce_dev_data;MODE=MySQL;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("dev")
class DataInitializerTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    @Transactional
    void shouldSeedDevelopmentAccountsAndCatalogOnlyInDevProfile() {
        assertEquals(6, userRepository.count());
        assertEquals(4, categoryRepository.count());
        assertEquals(6, productRepository.count());

        Set<String> seededRoles = userRepository.findAll().stream()
                .flatMap(user -> user.getRoles().stream())
                .map(role -> role.getName())
                .collect(Collectors.toSet());

        assertTrue(seededRoles.containsAll(Set.of(
                Authorities.ROLE_ADMIN,
                Authorities.ROLE_CUSTOMER,
                Authorities.ROLE_CATALOG_MANAGER,
                Authorities.ROLE_ORDER_MANAGER,
                Authorities.ROLE_SUPPORT,
                Authorities.ROLE_RBAC_ADMIN)));
    }
}
