package com.ecommerce.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import java.util.LinkedHashSet;
import java.util.Set;

public class RolePermissionsRequest {

    @NotNull(message = "Permission names are required")
    private Set<@NotBlank(message = "Permission name cannot be blank") String> permissionNames =
            new LinkedHashSet<>();

    public Set<String> getPermissionNames() { return permissionNames; }
    public void setPermissionNames(Set<String> permissionNames) { this.permissionNames = permissionNames; }
}
