package com.erp.backend.config;

import com.erp.backend.role.Role;
import com.erp.backend.role.RoleRepository;
import com.erp.backend.user.User;
import com.erp.backend.user.UserRepository;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.CommandLineRunner;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Component;

@Component
public class AdminDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${erp.admin.username:admin}")
    private String adminUsername;

    @Value("${erp.admin.email:admin@erp.local}")
    private String adminEmail;

    @Value("${erp.admin.password:}")
    private String adminPassword;

    public AdminDataInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }

        if (adminPassword == null ||
                adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "ERP admin password is not configured. " +
                    "Set ERP_ADMIN_PASSWORD before starting."
            );
        }

        Role adminRole =
                roleRepository.findByName("ADMIN")
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "ADMIN role does not exist."
                                )
                        );

        User admin = new User();

        admin.setUsername(adminUsername);
        admin.setEmail(adminEmail);

        admin.setPassword(
                passwordEncoder.encode(adminPassword)
        );

        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setEnabled(true);

        admin.getRoles().add(adminRole);

        userRepository.save(admin);

        System.out.println(
                "================================================="
        );

        System.out.println(
                "Initial ERP administrator created: "
                        + adminUsername
        );

        System.out.println(
                "================================================="
        );
    }
}