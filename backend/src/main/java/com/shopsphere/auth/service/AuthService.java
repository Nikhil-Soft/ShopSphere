package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.*;
import com.shopsphere.role.entity.Role;
import com.shopsphere.role.repository.RoleRepository;
import com.shopsphere.security.JwtService;
import com.shopsphere.user.entity.User;
import com.shopsphere.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        Role customerRole = roleRepository
                .findByName("ROLE_CUSTOMER")
                .orElseThrow(() ->
                        new IllegalStateException("Customer role not found")
                );

        User user = new User();

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email().toLowerCase().trim());
        user.setPhoneNumber(request.phoneNumber());

        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        user.setRoles(Set.of(customerRole));

        User savedUser = userRepository.save(user);

        return createAuthResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmail(request.email().toLowerCase().trim())
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or password")
                );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        if (!user.isEnabled()) {
            throw new IllegalArgumentException(
                    "Account is disabled"
            );
        }

        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {

        String token = jwtService.generateToken(user);

        Set<String> roles = user.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toSet());

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFirstName(),
                user.getEmail(),
                roles
        );
    }
}

