package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.SignUpDto;
import com.ecommerce.api.entity.Role;
import com.ecommerce.api.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;

@Mapper(config = MapperConfig.class)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "passwordHash", source = "passwordHash")
    @Mapping(target = "roles", source = "roles")
    User toEntity(SignUpDto signUpDto, String passwordHash, Set<Role> roles);
}
