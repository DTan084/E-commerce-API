package com.ecommerce.api.service.impl;

import com.ecommerce.api.dto.request.RolePermissionsRequest;
import com.ecommerce.api.dto.request.RoleRequest;
import com.ecommerce.api.dto.request.UserRolesRequest;
import com.ecommerce.api.dto.response.PermissionResponse;
import com.ecommerce.api.dto.response.RoleResponse;
import com.ecommerce.api.dto.response.UserRoleResponse;
import com.ecommerce.api.entity.Permission;
import com.ecommerce.api.entity.Role;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.exception.EcommerceApiException;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.repository.PermissionRepository;
import com.ecommerce.api.repository.RoleRepository;
import com.ecommerce.api.repository.UserRepository;
import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.service.RbacAdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RbacAdminServiceImpl implements RbacAdminService {

    private static final Set<String> ADMIN_REQUIRED_PERMISSIONS = Set.of(
            Authorities.ROLE_READ,
            Authorities.ROLE_CREATE,
            Authorities.ROLE_UPDATE,
            Authorities.ROLE_DELETE,
            Authorities.PERMISSION_READ,
            Authorities.USER_ROLE_READ,
            Authorities.USER_ROLE_ASSIGN);

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public RbacAdminServiceImpl(
            PermissionRepository permissionRepository,
            RoleRepository roleRepository,
            UserRepository userRepository) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getPermissions() {
        return permissionRepository.findAllByOrderByNameAsc().stream()
                .map(this::toPermissionResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getRoles() {
        return roleRepository.findAllByOrderByNameAsc().stream()
                .map(this::toRoleResponse)
                .toList();
    }

    @Override
    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        String roleName = normalizeRoleName(request.getName());
        if (roleRepository.existsByName(roleName)) {
            throw new EcommerceApiException(HttpStatus.CONFLICT, "Role already exists: " + roleName);
        }

        Role role = new Role();
        role.setName(roleName);
        role.setDescription(request.getDescription());
        role.setSystemRole(false);
        return toRoleResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public RoleResponse updateRole(Long roleId, RoleRequest request) {
        Role role = getRole(roleId);
        String requestedName = normalizeRoleName(request.getName());
        if (role.isSystemRole() && !role.getName().equals(requestedName)) {
            throw new EcommerceApiException(HttpStatus.BAD_REQUEST, "System role name cannot be changed");
        }
        if (!role.getName().equals(requestedName) && roleRepository.existsByName(requestedName)) {
            throw new EcommerceApiException(HttpStatus.CONFLICT, "Role already exists: " + requestedName);
        }

        role.setName(requestedName);
        role.setDescription(request.getDescription());
        return toRoleResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public RoleResponse replacePermissions(Long roleId, RolePermissionsRequest request) {
        Role role = getRole(roleId);
        Set<String> requestedNames = normalizeNames(request.getPermissionNames());
        List<Permission> permissions = permissionRepository.findByNameIn(requestedNames);
        Set<String> foundNames = permissions.stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());
        if (!foundNames.equals(requestedNames)) {
            Set<String> missing = new LinkedHashSet<>(requestedNames);
            missing.removeAll(foundNames);
            throw new ResourceNotFoundException("Permissions not found: " + missing);
        }
        if (Authorities.ROLE_ADMIN.equals(role.getName())
                && !requestedNames.containsAll(ADMIN_REQUIRED_PERMISSIONS)) {
            throw new EcommerceApiException(
                    HttpStatus.BAD_REQUEST,
                    "ROLE_ADMIN must keep all RBAC administration permissions");
        }

        role.setPermissions(new LinkedHashSet<>(permissions));
        return toRoleResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public void deleteRole(Long roleId) {
        Role role = getRole(roleId);
        if (role.isSystemRole()) {
            throw new EcommerceApiException(HttpStatus.BAD_REQUEST, "System roles cannot be deleted");
        }
        if (userRepository.existsByRolesId(roleId)) {
            throw new EcommerceApiException(HttpStatus.CONFLICT, "Role is assigned to one or more users");
        }
        roleRepository.delete(role);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserRoleResponse> getUsers(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size, Sort.by("id").ascending()))
                .map(this::toUserRoleResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserRoleResponse getUserRoles(Long userId) {
        return toUserRoleResponse(getUser(userId));
    }

    @Override
    @Transactional
    public UserRoleResponse replaceUserRoles(Long userId, UserRolesRequest request) {
        User user = getUser(userId);
        Set<String> requestedNames = normalizeNames(request.getRoleNames()).stream()
                .map(this::normalizeRoleName)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        List<Role> roles = requestedNames.stream()
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + name)))
                .toList();

        boolean removesAdmin = user.getRoles().stream()
                .anyMatch(role -> Authorities.ROLE_ADMIN.equals(role.getName()))
                && !requestedNames.contains(Authorities.ROLE_ADMIN);
        if (removesAdmin
                && userRepository.findUsersByRoleNameForUpdate(Authorities.ROLE_ADMIN).size() <= 1) {
            throw new EcommerceApiException(HttpStatus.BAD_REQUEST, "Cannot remove the last administrator");
        }

        user.setRoles(new LinkedHashSet<>(roles));
        return toUserRoleResponse(userRepository.save(user));
    }

    private Role getRole(Long roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));
    }

    private User getUser(Long userId) {
        return userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private String normalizeRoleName(String name) {
        String normalized = name.trim().toUpperCase(Locale.ROOT);
        return normalized.startsWith("ROLE_") ? normalized : "ROLE_" + normalized;
    }

    private Set<String> normalizeNames(Collection<String> names) {
        return names.stream()
                .map(name -> name.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private PermissionResponse toPermissionResponse(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getName(),
                permission.getDescription());
    }

    private RoleResponse toRoleResponse(Role role) {
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setName(role.getName());
        response.setDescription(role.getDescription());
        response.setSystemRole(role.isSystemRole());
        response.setPermissions(role.getPermissions().stream()
                .map(Permission::getName)
                .sorted()
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        return response;
    }

    private UserRoleResponse toUserRoleResponse(User user) {
        UserRoleResponse response = new UserRoleResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setName(user.getName());
        response.setRoles(user.getRoles().stream()
                .map(Role::getName)
                .sorted()
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        return response;
    }
}
