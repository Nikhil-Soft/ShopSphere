package com.shopsphere.user.controller;

import com.shopsphere.user.dto.ChangePasswordRequest;
import com.shopsphere.user.dto.UpdateProfileRequest;
import com.shopsphere.user.dto.UserProfileResponse;
import com.shopsphere.user.entity.User;
import com.shopsphere.user.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(
            UserProfileService userProfileService
    ) {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(
                userProfileService.getProfile(user)
        );
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(
                userProfileService.updateProfile(user, request)
        );
    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        userProfileService.changePassword(user, request);

        return ResponseEntity.ok("Password changed successfully");
    }
}
