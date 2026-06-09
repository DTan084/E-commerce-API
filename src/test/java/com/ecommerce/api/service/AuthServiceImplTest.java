package com.ecommerce.api.service;

import com.ecommerce.api.dto.request.SignUpDto;
import com.ecommerce.api.entity.Role;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.mapper.UserMapper;
import com.ecommerce.api.repository.RoleRepository;
import com.ecommerce.api.repository.UserRepository;
import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.security.JwtTokenProvider;
import com.ecommerce.api.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceImplTest {

    @Test
    void shouldEncodePasswordAndAssignDefaultUserRoleOnSignup() {
        UserRepository userRepository = mock(UserRepository.class);
        RoleRepository roleRepository = mock(RoleRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        UserMapper userMapper = Mappers.getMapper(UserMapper.class);
        Role userRole = new Role();
        userRole.setName(Authorities.ROLE_CUSTOMER);

        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(roleRepository.findByName(Authorities.ROLE_CUSTOMER)).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthServiceImpl service = new AuthServiceImpl(
                mock(AuthenticationManager.class),
                userRepository,
                passwordEncoder,
                mock(JwtTokenProvider.class),
                userMapper,
                roleRepository);

        service.register(new SignUpDto("User", "user@example.com", "raw-password"));

        verify(userRepository).save(org.mockito.ArgumentMatchers.argThat(user ->
                user.getRoles().equals(java.util.Set.of(userRole))
                        && "encoded-password".equals(user.getPasswordHash())));
        assertEquals(Authorities.ROLE_CUSTOMER, userRole.getName());
        assertNotEquals("raw-password", "encoded-password");
    }
}
