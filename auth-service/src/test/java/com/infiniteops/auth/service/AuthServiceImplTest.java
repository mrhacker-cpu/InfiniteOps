package com.infiniteops.auth.service;

import com.infiniteops.auth.dto.*;
import com.infiniteops.auth.entity.Role;
import com.infiniteops.auth.entity.User;
import com.infiniteops.auth.enums.UserRole;
import com.infiniteops.auth.exception.ValidationException;
import com.infiniteops.auth.mapper.UserMapper;
import com.infiniteops.auth.repository.RefreshTokenRepository;
import com.infiniteops.auth.repository.RoleRepository;
import com.infiniteops.auth.repository.UserRepository;
import com.infiniteops.auth.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void testRegister_UsernameExists_ThrowsException() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("admin");
        request.setEmail("admin@infiniteops.com");
        request.setRoles(Set.of("ADMIN"));

        when(userRepository.existsByUsername("admin")).thenReturn(true);

        assertThrows(ValidationException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@infiniteops.com");
        request.setPassword("password");
        request.setRoles(Set.of("DEVELOPER"));

        Role devRole = Role.builder().name(UserRole.DEVELOPER).build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@infiniteops.com")).thenReturn(false);
        when(roleRepository.findByName(UserRole.DEVELOPER)).thenReturn(Optional.of(devRole));
        when(passwordEncoder.encode("password")).thenReturn("encoded_pass");

        User savedUser = User.builder()
                .username("newuser")
                .email("newuser@infiniteops.com")
                .password("encoded_pass")
                .roles(Set.of(devRole))
                .active(true)
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userMapper.toDto(any(User.class))).thenReturn(new UserDto());

        UserDto response = authService.register(request);

        assertNotNull(response);
        verify(userRepository, times(1)).save(any(User.class));
    }
}
