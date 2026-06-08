package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.SignUpDto;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.model.enums.Role;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void shouldUseProvidedPasswordHashAndRole() {
        SignUpDto request = new SignUpDto("User", "user@example.com", "raw-password");

        User user = mapper.toEntity(request, "encoded-password", Role.ROLE_USER);

        assertNull(mapper.toEntity(null, null, null));
        assertAll(
                () -> assertEquals("User", user.getName()),
                () -> assertEquals("user@example.com", user.getEmail()),
                () -> assertEquals("encoded-password", user.getPasswordHash()),
                () -> assertNotEquals(request.getPassword(), user.getPasswordHash()),
                () -> assertEquals(Role.ROLE_USER, user.getRole()),
                () -> assertNull(user.getId())
        );
    }
}
