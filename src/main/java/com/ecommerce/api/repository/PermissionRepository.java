package com.ecommerce.api.repository;

import com.ecommerce.api.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    List<Permission> findAllByOrderByNameAsc();
    List<Permission> findByNameIn(Collection<String> names);
}
