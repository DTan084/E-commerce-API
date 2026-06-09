package com.ecommerce.api.security;

import com.ecommerce.api.entity.Permission;
import com.ecommerce.api.entity.Role;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Test
    void shouldMergeRolesAndPermissionsWithoutDuplicates() {
        Permission sharedPermission = permission(Authorities.PRODUCT_UPDATE);
        Role admin = role(Authorities.ROLE_ADMIN, sharedPermission);
        Role manager = role(Authorities.ROLE_CATALOG_MANAGER, sharedPermission);
        User user = User.builder()
                .email("manager@example.com")
                .passwordHash("hash")
                .name("Manager")
                .roles(Set.of(admin, manager))
                .build();

        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserDetails userDetails = new CustomUserDetailsService(userRepository)
                .loadUserByUsername(user.getEmail());

        assertEquals(
                Set.of(
                        Authorities.ROLE_ADMIN,
                        Authorities.ROLE_CATALOG_MANAGER,
                        Authorities.PRODUCT_UPDATE),
                userDetails.getAuthorities().stream()
                        .map(authority -> authority.getAuthority())
                        .collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void shouldReloadAuthoritiesFromDatabaseForEveryRequest() {
        Role userRole = role(
                Authorities.ROLE_CUSTOMER,
                permission(Authorities.CART_READ_OWN));
        Role managerRole = role(
                Authorities.ROLE_CATALOG_MANAGER,
                permission(Authorities.PRODUCT_UPDATE));
        User beforeChange = User.builder()
                .email("user@example.com")
                .passwordHash("hash")
                .name("User")
                .roles(Set.of(userRole))
                .build();
        User afterChange = User.builder()
                .email("user@example.com")
                .passwordHash("hash")
                .name("User")
                .roles(Set.of(managerRole))
                .build();
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(beforeChange), Optional.of(afterChange));
        CustomUserDetailsService service = new CustomUserDetailsService(userRepository);

        UserDetails firstRequest = service.loadUserByUsername("user@example.com");
        UserDetails nextRequest = service.loadUserByUsername("user@example.com");

        assertEquals(
                Set.of(Authorities.ROLE_CUSTOMER, Authorities.CART_READ_OWN),
                authorityNames(firstRequest));
        assertEquals(
                Set.of(Authorities.ROLE_CATALOG_MANAGER, Authorities.PRODUCT_UPDATE),
                authorityNames(nextRequest));
    }

    private Set<String> authorityNames(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(java.util.stream.Collectors.toSet());
    }

    private Role role(String name, Permission permission) {
        Role role = new Role();
        role.setName(name);
        role.setPermissions(Set.of(permission));
        return role;
    }

    private Permission permission(String name) {
        Permission permission = new Permission();
        permission.setName(name);
        return permission;
    }
}
