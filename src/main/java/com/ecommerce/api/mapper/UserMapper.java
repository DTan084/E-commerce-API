package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.SignUpDto;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.model.enums.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "passwordHash", source = "passwordHash")
    @Mapping(target = "role", source = "role")
    User toEntity(SignUpDto signUpDto, String passwordHash, Role role);
}
