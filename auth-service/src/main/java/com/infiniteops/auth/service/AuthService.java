package com.infiniteops.auth.service;

import com.infiniteops.auth.dto.*;

/**
 * Service managing user authentication, registration, profiles, and token refresh workflows.
 */
public interface AuthService {

    /**
     * Registers a new user inside the system.
     *
     * @param request the registration details
     * @return the registered user's profile information
     */
    UserDto register(RegisterRequest request);

    /**
     * Authenticates a user and generates JWT access and refresh tokens.
     *
     * @param request the login credentials
     * @return the authentication tokens and user information
     */
    AuthResponse login(LoginRequest request);

    /**
     * Regenerates an access token using a valid refresh token.
     *
     * @param refreshToken the active refresh token
     * @return the updated authentication tokens
     */
    AuthResponse refresh(String refreshToken);

    /**
     * Retrieves the profile details of the currently authenticated user.
     *
     * @param username the username of the user
     * @return the user's details
     */
    UserDto getProfile(String username);
}
