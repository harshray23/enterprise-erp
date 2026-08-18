package com.erp.backend.auth;

import com.erp.backend.auth.dto.LoginRequest;
import com.erp.backend.auth.dto.LoginResponse;
import com.erp.backend.security.JwtService;
import com.erp.backend.user.User;
import com.erp.backend.user.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        User user = userRepository
                .findByUsername(request.username())
                .orElseThrow();

        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getUsername())
                        .password(user.getPassword())
                        .authorities(
                                user.getRoles()
                                        .stream()
                                        .map(role ->
                                                "ROLE_" + role.getName()
                                        )
                                        .toArray(String[]::new)
                        )
                        .disabled(!user.getEnabled())
                        .build();

        String token =
                jwtService.generateToken(userDetails);

        List<String> roles =
                user.getRoles()
                        .stream()
                        .map(role -> role.getName())
                        .sorted()
                        .toList();

        return new LoginResponse(
                token,
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                roles
        );
    }
}