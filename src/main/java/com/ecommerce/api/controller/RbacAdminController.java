package com.ecommerce.api.controller;

import com.ecommerce.api.dto.request.RolePermissionsRequest;
import com.ecommerce.api.dto.request.RoleRequest;
import com.ecommerce.api.dto.request.UserRolesRequest;
import com.ecommerce.api.dto.response.ApiResponse;
import com.ecommerce.api.dto.response.PermissionResponse;
import com.ecommerce.api.dto.response.RoleResponse;
import com.ecommerce.api.dto.response.UserRoleResponse;
import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.service.RbacAdminService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class RbacAdminController {

    private final RbacAdminService rbacAdminService;

    public RbacAdminController(RbacAdminService rbacAdminService) {
        this.rbacAdminService = rbacAdminService;
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('" + Authorities.PERMISSION_READ + "')")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getPermissions() {
        return ResponseEntity.ok(ApiResponse.success(
                rbacAdminService.getPermissions(),
                "Permissions retrieved successfully"));
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('" + Authorities.ROLE_READ + "')")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getRoles() {
        return ResponseEntity.ok(ApiResponse.success(
                rbacAdminService.getRoles(),
                "Roles retrieved successfully"));
    }

    @PostMapping("/roles")
    @PreAuthorize("hasAuthority('" + Authorities.ROLE_CREATE + "')")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(@Valid @RequestBody RoleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                rbacAdminService.createRole(request),
                "Role created successfully"));
    }

    @PutMapping("/roles/{roleId}")
    @PreAuthorize("hasAuthority('" + Authorities.ROLE_UPDATE + "')")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(
            @PathVariable Long roleId,
            @Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                rbacAdminService.updateRole(roleId, request),
                "Role updated successfully"));
    }

    @PutMapping("/roles/{roleId}/permissions")
    @PreAuthorize("hasAuthority('" + Authorities.ROLE_UPDATE + "')")
    public ResponseEntity<ApiResponse<RoleResponse>> replacePermissions(
            @PathVariable Long roleId,
            @Valid @RequestBody RolePermissionsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                rbacAdminService.replacePermissions(roleId, request),
                "Role permissions updated successfully"));
    }

    @DeleteMapping("/roles/{roleId}")
    @PreAuthorize("hasAuthority('" + Authorities.ROLE_DELETE + "')")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable Long roleId) {
        rbacAdminService.deleteRole(roleId);
        return ResponseEntity.ok(ApiResponse.success(null, "Role deleted successfully"));
    }

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('" + Authorities.USER_ROLE_READ + "')")
    public ResponseEntity<ApiResponse<Page<UserRoleResponse>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                rbacAdminService.getUsers(page, size),
                "Users retrieved successfully"));
    }

    @GetMapping("/users/{userId}/roles")
    @PreAuthorize("hasAuthority('" + Authorities.USER_ROLE_READ + "')")
    public ResponseEntity<ApiResponse<UserRoleResponse>> getUserRoles(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(
                rbacAdminService.getUserRoles(userId),
                "User roles retrieved successfully"));
    }

    @PutMapping("/users/{userId}/roles")
    @PreAuthorize("hasAuthority('" + Authorities.USER_ROLE_ASSIGN + "')")
    public ResponseEntity<ApiResponse<UserRoleResponse>> replaceUserRoles(
            @PathVariable Long userId,
            @Valid @RequestBody UserRolesRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                rbacAdminService.replaceUserRoles(userId, request),
                "User roles updated successfully"));
    }
}
