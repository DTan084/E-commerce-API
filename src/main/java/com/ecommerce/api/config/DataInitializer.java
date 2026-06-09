package com.ecommerce.api.config;

import com.ecommerce.api.entity.*;
import com.ecommerce.api.repository.*;
import com.ecommerce.api.security.Authorities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Set;

@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    public DataInitializer(UserRepository userRepository, 
                           CategoryRepository categoryRepository, 
                           ProductRepository productRepository, 
                           CartRepository cartRepository, 
                           PasswordEncoder passwordEncoder,
                           RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = requiredRole(Authorities.ROLE_ADMIN);
        Role customerRole = requiredRole(Authorities.ROLE_CUSTOMER);
        Role catalogManagerRole = requiredRole(Authorities.ROLE_CATALOG_MANAGER);
        Role orderManagerRole = requiredRole(Authorities.ROLE_ORDER_MANAGER);
        Role supportRole = requiredRole(Authorities.ROLE_SUPPORT);
        Role rbacAdminRole = requiredRole(Authorities.ROLE_RBAC_ADMIN);

        createUser("Admin User", "admin@example.com", "admin123", adminRole);
        User customer = createUser(
                "Customer User", "customer@example.com", "customer123", customerRole);
        createCart(customer);
        createUser(
                "Catalog Manager", "catalog@example.com", "catalog123", catalogManagerRole);
        createUser(
                "Order Manager", "orders@example.com", "orders123", orderManagerRole);
        createUser(
                "Support User", "support@example.com", "support123", supportRole);
        createUser(
                "RBAC Administrator", "rbac@example.com", "rbac123", rbacAdminRole);

        if (!categoryRepository.existsByName("Electronics")) {
            Category electronics = Category.builder().name("Electronics").description("Gadgets and devices").build();
            Category fashion = Category.builder().name("Fashion").description("Clothing and accessories").build();
            Category books = Category.builder().name("Books").description("Books and learning materials").build();
            Category home = Category.builder().name("Home").description("Home and kitchen products").build();
            
            categoryRepository.saveAll(Arrays.asList(electronics, fashion, books, home));

            Product laptop = Product.builder()
                    .name("Gaming Laptop")
                    .description("High performance gaming laptop")
                    .price(new BigDecimal("1500.00"))
                    .stockQuantity(10)
                    .category(electronics)
                    .build();

            Product smartphone = Product.builder()
                    .name("iPhone 15")
                    .description("Latest apple smartphone")
                    .price(new BigDecimal("999.00"))
                    .stockQuantity(20)
                    .category(electronics)
                    .build();

            Product headphones = Product.builder()
                    .name("Wireless Headphones")
                    .description("Noise cancelling over-ear headphones")
                    .price(new BigDecimal("249.00"))
                    .stockQuantity(35)
                    .category(electronics)
                    .build();

            Product jacket = Product.builder()
                    .name("Classic Jacket")
                    .description("Water-resistant everyday jacket")
                    .price(new BigDecimal("129.00"))
                    .stockQuantity(25)
                    .category(fashion)
                    .build();

            Product javaBook = Product.builder()
                    .name("Modern Java")
                    .description("Practical Java and Spring development")
                    .price(new BigDecimal("59.00"))
                    .stockQuantity(50)
                    .category(books)
                    .build();

            Product coffeeMaker = Product.builder()
                    .name("Coffee Maker")
                    .description("Programmable coffee maker")
                    .price(new BigDecimal("89.00"))
                    .stockQuantity(18)
                    .category(home)
                    .build();

            productRepository.saveAll(Arrays.asList(
                    laptop, smartphone, headphones, jacket, javaBook, coffeeMaker));
            log.info(">>> Sample categories and products created.");
        }
    }

    private User createUser(String name, String email, String password, Role role) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User user = User.builder()
                            .name(name)
                            .email(email)
                            .passwordHash(passwordEncoder.encode(password))
                            .roles(Set.of(role))
                            .build();
                    log.info(">>> Development account '{}' created.", email);
                    return userRepository.save(user);
                });
    }

    private void createCart(User user) {
        if (cartRepository.findByUserId(user.getId()).isEmpty()) {
            cartRepository.save(Cart.builder().user(user).build());
        }
    }

    private Role requiredRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Required role is missing: " + roleName));
    }
}
