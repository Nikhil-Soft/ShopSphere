package com.shopsphere.address.controller;

import com.shopsphere.address.dto.AddressRequest;
import com.shopsphere.address.dto.AddressResponse;
import com.shopsphere.address.service.AddressService;
import com.shopsphere.user.entity.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(addressService.addAddress(user, request));
    }

//    @GetMapping
//    public ResponseEntity<List<AddressResponse>> getAddresses(
//            @AuthenticationPrincipal User user
//    ) {
//        return ResponseEntity.ok(
//                addressService.getAddresses(user)
//        );
//    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAddresses(
            @AuthenticationPrincipal User user
    ) {
        System.out.println("Authenticated user: " + user);

        if (user == null) {
            throw new IllegalStateException(
                    "Authenticated user is null. Check JWT authentication."
            );
        }

        return ResponseEntity.ok(
                addressService.getAddresses(user)
        );
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(
                addressService.getAddress(user, addressId)
        );
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity.ok(
                addressService.updateAddress(
                        user,
                        addressId,
                        request
                )
        );
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long addressId
    ) {
        addressService.deleteAddress(user, addressId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @AuthenticationPrincipal User user,
            @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(
                addressService.setDefaultAddress(user, addressId)
        );
    }
}
