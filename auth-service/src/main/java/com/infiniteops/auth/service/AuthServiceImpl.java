package com.infiniteops.auth.service;

import com.infiniteops.auth.dto.*;
import com.infiniteops.auth.entity.RefreshToken;
import com.infiniteops.auth.entity.Role;
import com.infiniteops.auth.entity.User;
import com.infiniteops.auth.enums.UserRole;
import com.infiniteops.auth.exception.ResourceNotFoundException;
import com.infiniteops.auth.exception.UnauthorizedException;
import com.infiniteops.auth.exception.ValidationException;
import com.infiniteops.auth.mapper.UserMapper;
import com.infiniteops.auth.repository.RefreshTokenRepository;
import com.infiniteops.auth.repository.RoleRepository;
import com.infiniteops.auth.repository.UserRepository;
import com.infiniteops.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Value("${security.jwt.refreshTokenExpiration:604800000}")
    private long refreshTokenDurationMs;

    @Override
    @Transactional
    public UserDto register(RegisterRequest request) {
        log.info("Attempting to register user with username: {} and email: {}", request.getUsername(), request.getEmail());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ValidationException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email is already in use");
        }

        Set<Role> roles = new HashSet<>();
        for (String roleStr : request.getRoles()) {
            try {
                UserRole userRole = UserRole.valueOf(roleStr.toUpperCase());
                Role role = roleRepository.findByName(userRole)
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleStr));
                roles.add(role);
            } catch (IllegalArgumentException e) {
                throw new ValidationException("Invalid role provided: " + roleStr);
            }
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());
        return userMapper.toDto(savedUser);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt for username: {}", request.getUsername());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userDetails.getUsername()));

            String accessToken = tokenProvider.generateAccessToken(userDetails, user.getId().toString());
            
            // Generate or update Refresh Token
            refreshTokenRepository.deleteByUser(user);
            String tokenValue = UUID.randomUUID().toString();
            RefreshToken refreshToken = RefreshToken.builder()
                    .token(tokenValue)
                    .user(user)
                    .expiryDate(Instant.now().plusMillis(refreshTokenDurationMs))
                    .build();
            refreshTokenRepository.save(refreshToken);

            List<String> roles = user.getRoles().stream()
                    .map(role -> role.getName().name())
                    .collect(Collectors.toList());

            log.info("User {} logged in successfully.", user.getUsername());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(tokenValue)
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .roles(roles)
                    .build();

        } catch (AuthenticationException e) {
            log.warn("FAILED login attempt. Invalid username/password. Username: {}", request.getUsername());
            throw new UnauthorizedException("Invalid username or password");
        }
    }

    @Override
    @Transactional
    public AuthResponse refresh(String refreshTokenValue) {
        log.info("Attempting to refresh access token using refresh token");

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new UnauthorizedException("Refresh token has expired. Please login again.");
        }

        User user = refreshToken.getUser();
        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        String newAccessToken = tokenProvider.generateTokenFromUsername(user.getUsername(), user.getId().toString(), roles);

        log.info("Access token refreshed successfully for user: {}", user.getUsername());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenValue)
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(roles)
                .build();
    }

    @Override
    public UserDto getProfile(String username) {
        log.info("Fetching profile details for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return userMapper.toDto(user);
    }
}
