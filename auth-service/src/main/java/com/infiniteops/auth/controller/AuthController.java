package com.infiniteops.auth.controller;

import com.infiniteops.auth.dto.*;
import com.infiniteops.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication Controller", description = "Endpoints for user registration, login, profile retrieval, and JWT token refreshing")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user profile with selected roles in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User successfully registered",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = com.infiniteops.auth.dto.ApiResponse.class))}),
            @ApiResponse(responseCode = "400", description = "Invalid registration parameters or user already exists",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<com.infiniteops.auth.dto.ApiResponse<UserDto>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        log.info("REST request to register user: {}", registerRequest.getUsername());
        UserDto userDto = authService.register(registerRequest);
        return ResponseEntity.ok(com.infiniteops.auth.dto.ApiResponse.success("User registered successfully", userDto));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT tokens", description = "Authenticates credentials and returns access token + refresh token.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Authentication successful",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = com.infiniteops.auth.dto.ApiResponse.class))}),
            @ApiResponse(responseCode = "401", description = "Invalid username or password credentials",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<com.infiniteops.auth.dto.ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        log.info("REST request to login user: {} from IP: {}", loginRequest.getUsername(), ipAddress);
        try {
            AuthResponse response = authService.login(loginRequest);
            return ResponseEntity.ok(com.infiniteops.auth.dto.ApiResponse.success("Authentication successful", response));
        } catch (Exception e) {
            log.warn("FAILED authentication attempt with username: '{}' from IP: '{}'", loginRequest.getUsername(), ipAddress);
            throw e;
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT access token", description = "Takes a valid refresh token and returns a new access token.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Access token refreshed successfully",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = com.infiniteops.auth.dto.ApiResponse.class))}),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<com.infiniteops.auth.dto.ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshRequest refreshRequest) {
        log.info("REST request to refresh token");
        AuthResponse response = authService.refresh(refreshRequest.getRefreshToken());
        return ResponseEntity.ok(com.infiniteops.auth.dto.ApiResponse.success("Token refreshed successfully", response));
    }

    @GetMapping("/profile")
    @Operation(summary = "Retrieve user profile details", description = "Fetches details of the currently authenticated user.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile retrieved successfully",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = com.infiniteops.auth.dto.ApiResponse.class))}),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<com.infiniteops.auth.dto.ApiResponse<UserDto>> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        log.info("REST request to get profile of user: {}", userDetails.getUsername());
        UserDto userDto = authService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(com.infiniteops.auth.dto.ApiResponse.success("Profile retrieved successfully", userDto));
    }
}
