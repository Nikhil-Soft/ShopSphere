package com.shopsphere.user.controller;

import com.shopsphere.user.entity.User;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
            @AuthenticationPrincipal User user) {

        return Map.of(
                "id", user.getId(),
                "firstName", user.getFirstName(),
                "email", user.getEmail(),
                "roles", user.getAuthorities()
                        .stream()
                        .map(authority -> authority.getAuthority())
                        .toList()
        );
    }
}
