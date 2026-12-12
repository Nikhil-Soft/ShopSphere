package com.shopsphere.auth.dto;

import java.util.Set;

public record AuthResponse(

        String accessToken,

        String tokenType,

        Long userId,

        String firstName,

        String email,

        Set<String> roles

) {}