package com.ecommerce.api.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;

import java.util.LinkedHashSet;
import java.util.Set;

public class UserRolesRequest {

    @NotEmpty(message = "At least one role is required")
    private Set<@NotBlank(message = "Role name cannot be blank") String> roleNames =
            new LinkedHashSet<>();

    public Set<String> getRoleNames() { return roleNames; }
    public void setRoleNames(Set<String> roleNames) { this.roleNames = roleNames; }
}
