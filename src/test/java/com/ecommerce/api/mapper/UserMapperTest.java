package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.SignUpDto;
import com.ecommerce.api.entity.Role;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.security.Authorities;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void shouldUseProvidedPasswordHashAndRole() {
        SignUpDto request = new SignUpDto("User", "user@example.com", "raw-password");

        Role role = new Role();
        role.setName(Authorities.ROLE_CUSTOMER);

        User user = mapper.toEntity(request, "encoded-password", Set.of(role));

        assertNull(mapper.toEntity(null, null, null));
        assertAll(
                () -> assertEquals("User", user.getName()),
                () -> assertEquals("user@example.com", user.getEmail()),
                () -> assertEquals("encoded-password", user.getPasswordHash()),
                () -> assertNotEquals(request.getPassword(), user.getPasswordHash()),
                () -> assertEquals(Set.of(role), user.getRoles()),
                () -> assertNull(user.getId())
        );
    }
}
