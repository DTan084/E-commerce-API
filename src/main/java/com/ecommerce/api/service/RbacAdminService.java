package com.ecommerce.api.service;

import com.ecommerce.api.dto.request.RolePermissionsRequest;
import com.ecommerce.api.dto.request.RoleRequest;
import com.ecommerce.api.dto.request.UserRolesRequest;
import com.ecommerce.api.dto.response.PermissionResponse;
import com.ecommerce.api.dto.response.RoleResponse;
import com.ecommerce.api.dto.response.UserRoleResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RbacAdminService {
    List<PermissionResponse> getPermissions();
    List<RoleResponse> getRoles();
    RoleResponse createRole(RoleRequest request);
    RoleResponse updateRole(Long roleId, RoleRequest request);
    RoleResponse replacePermissions(Long roleId, RolePermissionsRequest request);
    void deleteRole(Long roleId);
    Page<UserRoleResponse> getUsers(int page, int size);
    UserRoleResponse getUserRoles(Long userId);
    UserRoleResponse replaceUserRoles(Long userId, UserRolesRequest request);
}
