package com.ecommerce.api.service;

import com.ecommerce.api.dto.request.RolePermissionsRequest;
import com.ecommerce.api.dto.request.RoleRequest;
import com.ecommerce.api.dto.request.UserRolesRequest;
import com.ecommerce.api.entity.Permission;
import com.ecommerce.api.entity.Role;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.exception.EcommerceApiException;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.repository.PermissionRepository;
import com.ecommerce.api.repository.RoleRepository;
import com.ecommerce.api.repository.UserRepository;
import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.service.impl.RbacAdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RbacAdminServiceImplTest {

    private PermissionRepository permissionRepository;
    private RoleRepository roleRepository;
    private UserRepository userRepository;
    private RbacAdminServiceImpl service;

    @BeforeEach
    void setUp() {
        permissionRepository = mock(PermissionRepository.class);
        roleRepository = mock(RoleRepository.class);
        userRepository = mock(UserRepository.class);
        service = new RbacAdminServiceImpl(permissionRepository, roleRepository, userRepository);
    }

    @Test
    void shouldProtectSystemRoleNameAndDeletion() {
        Role admin = role(1L, Authorities.ROLE_ADMIN, true);
        when(roleRepository.findById(1L)).thenReturn(Optional.of(admin));

        EcommerceApiException renameException = assertThrows(
                EcommerceApiException.class,
                () -> service.updateRole(1L, roleRequest("ROLE_ROOT")));
        EcommerceApiException deleteException = assertThrows(
                EcommerceApiException.class,
                () -> service.deleteRole(1L));

        assertEquals(HttpStatus.BAD_REQUEST, renameException.getStatus());
        assertEquals(HttpStatus.BAD_REQUEST, deleteException.getStatus());
        verify(roleRepository, never()).delete(any(Role.class));
    }

    @Test
    void shouldRejectDeletingAssignedCustomRole() {
        Role role = role(2L, "ROLE_SUPPORT", false);
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
        when(userRepository.existsByRolesId(2L)).thenReturn(true);

        EcommerceApiException exception = assertThrows(
                EcommerceApiException.class,
                () -> service.deleteRole(2L));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }

    @Test
    void shouldKeepAdministrationPermissionsOnAdminRole() {
        Role admin = role(1L, Authorities.ROLE_ADMIN, true);
        RolePermissionsRequest request = new RolePermissionsRequest();
        request.setPermissionNames(Set.of(Authorities.ROLE_READ));
        Permission permission = permission(Authorities.ROLE_READ);
        when(roleRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(permissionRepository.findByNameIn(request.getPermissionNames()))
                .thenReturn(java.util.List.of(permission));

        EcommerceApiException exception = assertThrows(
                EcommerceApiException.class,
                () -> service.replacePermissions(1L, request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void shouldRejectUnknownPermission() {
        Role manager = role(3L, Authorities.ROLE_CATALOG_MANAGER, true);
        RolePermissionsRequest request = new RolePermissionsRequest();
        request.setPermissionNames(Set.of("UNKNOWN_PERMISSION"));
        when(roleRepository.findById(3L)).thenReturn(Optional.of(manager));
        when(permissionRepository.findByNameIn(request.getPermissionNames()))
                .thenReturn(java.util.List.of());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.replacePermissions(3L, request));
    }

    @Test
    void shouldPreventRemovingRoleFromLastAdministrator() {
        Role admin = role(1L, Authorities.ROLE_ADMIN, true);
        Role userRole = role(2L, Authorities.ROLE_CUSTOMER, true);
        User user = user(10L, Set.of(admin));
        UserRolesRequest request = new UserRolesRequest();
        request.setRoleNames(Set.of(Authorities.ROLE_CUSTOMER));
        when(userRepository.findWithRolesById(10L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(Authorities.ROLE_CUSTOMER)).thenReturn(Optional.of(userRole));
        when(userRepository.findUsersByRoleNameForUpdate(Authorities.ROLE_ADMIN))
                .thenReturn(java.util.List.of(user));

        EcommerceApiException exception = assertThrows(
                EcommerceApiException.class,
                () -> service.replaceUserRoles(10L, request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAssignMultipleExistingRoles() {
        Role userRole = role(2L, Authorities.ROLE_CUSTOMER, true);
        Role managerRole = role(3L, Authorities.ROLE_CATALOG_MANAGER, true);
        User user = user(11L, Set.of(userRole));
        UserRolesRequest request = new UserRolesRequest();
        request.setRoleNames(Set.of("CUSTOMER", "CATALOG_MANAGER"));
        when(userRepository.findWithRolesById(11L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(Authorities.ROLE_CUSTOMER)).thenReturn(Optional.of(userRole));
        when(roleRepository.findByName(Authorities.ROLE_CATALOG_MANAGER))
                .thenReturn(Optional.of(managerRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(
                Set.of(Authorities.ROLE_CUSTOMER, Authorities.ROLE_CATALOG_MANAGER),
                service.replaceUserRoles(11L, request).getRoles());
    }

    private RoleRequest roleRequest(String name) {
        RoleRequest request = new RoleRequest();
        request.setName(name);
        return request;
    }

    private Role role(Long id, String name, boolean systemRole) {
        Role role = new Role();
        role.setId(id);
        role.setName(name);
        role.setSystemRole(systemRole);
        return role;
    }

    private Permission permission(String name) {
        Permission permission = new Permission();
        permission.setName(name);
        return permission;
    }

    private User user(Long id, Set<Role> roles) {
        User user = User.builder()
                .email("user@example.com")
                .passwordHash("hash")
                .name("User")
                .roles(roles)
                .build();
        user.setId(id);
        return user;
    }
}
