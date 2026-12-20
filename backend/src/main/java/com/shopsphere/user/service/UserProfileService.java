package com.shopsphere.user.service;

import com.shopsphere.user.dto.ChangePasswordRequest;
import com.shopsphere.user.dto.UpdateProfileRequest;
import com.shopsphere.user.dto.UserProfileResponse;
import com.shopsphere.user.entity.User;
import com.shopsphere.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserProfileService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(User authenticatedUser) {

        User user = getUser(authenticatedUser.getId());

        return mapToResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(
            User authenticatedUser,
            UpdateProfileRequest request
    ) {
        User user = getUser(authenticatedUser.getId());

        user.setFirstName(request.firstName().trim());

        user.setLastName(
                request.lastName() == null
                        ? null
                        : request.lastName().trim()
        );

        user.setPhoneNumber(
                request.phoneNumber() == null
                        ? null
                        : request.phoneNumber().trim()
        );

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    @Transactional
    public void changePassword(
            User authenticatedUser,
            ChangePasswordRequest request
    ) {
        User user = getUser(authenticatedUser.getId());

        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPassword()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                request.newPassword(),
                user.getPassword()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password"
            );
        }

        user.setPassword(
                passwordEncoder.encode(request.newPassword())
        );

        userRepository.save(user);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private UserProfileResponse mapToResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber()
        );
    }
}
