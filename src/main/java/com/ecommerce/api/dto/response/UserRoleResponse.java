package com.ecommerce.api.dto.response;

import java.util.LinkedHashSet;
import java.util.Set;

public class UserRoleResponse {

    private Long id;
    private String email;
    private String name;
    private Set<String> roles = new LinkedHashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }
}
