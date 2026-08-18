package com.erp.backend.auth;

import com.erp.backend.auth.dto.LoginRequest;
import com.erp.backend.auth.dto.LoginResponse;
import com.erp.backend.user.User;
import com.erp.backend.user.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(
            AuthService authService,
            UserRepository userRepository
    ) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse> currentUser(
            Authentication authentication
    ) {

        String username = authentication.getName();

        User user = userRepository
                .findByUsername(username)
                .orElseThrow();

        List<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getName())
                .sorted()
                .toList();

        LoginResponse response = new LoginResponse(
                null,
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                roles
        );

        return ResponseEntity.ok(response);
    }
}