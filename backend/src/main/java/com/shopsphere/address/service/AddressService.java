package com.shopsphere.address.service;

import com.shopsphere.address.dto.AddressRequest;
import com.shopsphere.address.dto.AddressResponse;
import com.shopsphere.address.entity.Address;
import com.shopsphere.address.repository.AddressRepository;
import com.shopsphere.user.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Transactional
    public AddressResponse addAddress(
            User authenticatedUser,
            AddressRequest request
    ) {
        Long userId = authenticatedUser.getId();

        Address address = new Address();
        address.setUser(authenticatedUser);

        applyRequest(address, request);

        // First address automatically becomes the default.
        boolean firstAddress = addressRepository.countByUser_Id(userId) == 0;

        if (firstAddress || request.defaultAddress()) {
            clearDefaultAddress(userId);
            address.setDefaultAddress(true);
        } else {
            address.setDefaultAddress(false);
        }

        return mapToResponse(addressRepository.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(User authenticatedUser) {
        return addressRepository
                .findByUser_IdOrderByDefaultAddressDescCreatedAtDesc(
                        authenticatedUser.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(
            User authenticatedUser,
            Long addressId
    ) {
        Address address = getOwnedAddress(
                addressId,
                authenticatedUser.getId()
        );

        return mapToResponse(address);
    }

    @Transactional
    public AddressResponse updateAddress(
            User authenticatedUser,
            Long addressId,
            AddressRequest request
    ) {
        Long userId = authenticatedUser.getId();

        Address address = getOwnedAddress(addressId, userId);

        boolean wasDefault = address.isDefaultAddress();

        applyRequest(address, request);

        if (request.defaultAddress()) {
            clearDefaultAddress(userId);
            address.setDefaultAddress(true);
        } else {
            address.setDefaultAddress(wasDefault);
        }

        return mapToResponse(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(
            User authenticatedUser,
            Long addressId
    ) {
        Long userId = authenticatedUser.getId();

        Address address = getOwnedAddress(addressId, userId);

        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);

        // If the default address was deleted, promote another address.
        if (wasDefault) {
            List<Address> remainingAddresses =
                    addressRepository
                            .findByUser_IdOrderByDefaultAddressDescCreatedAtDesc(
                                    userId
                            );

            if (!remainingAddresses.isEmpty()) {
                Address newDefault = remainingAddresses.get(0);
                newDefault.setDefaultAddress(true);
                addressRepository.save(newDefault);
            }
        }
    }

    @Transactional
    public AddressResponse setDefaultAddress(
            User authenticatedUser,
            Long addressId
    ) {
        Long userId = authenticatedUser.getId();

        Address address = getOwnedAddress(addressId, userId);

        clearDefaultAddress(userId);

        address.setDefaultAddress(true);

        return mapToResponse(addressRepository.save(address));
    }

    private void clearDefaultAddress(Long userId) {
        List<Address> addresses =
                addressRepository
                        .findByUser_IdOrderByDefaultAddressDescCreatedAtDesc(
                                userId
                        );

        addresses.forEach(item -> item.setDefaultAddress(false));

        addressRepository.saveAll(addresses);
    }

    private Address getOwnedAddress(Long addressId, Long userId) {
        return addressRepository
                .findByIdAndUser_Id(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"
                ));
    }

    private void applyRequest(
            Address address,
            AddressRequest request
    ) {
        address.setFullName(request.fullName().trim());
        address.setPhoneNumber(request.phoneNumber().trim());
        address.setAddressLine1(request.addressLine1().trim());

        address.setAddressLine2(
                request.addressLine2() == null
                        ? null
                        : request.addressLine2().trim()
        );

        address.setCity(request.city().trim());
        address.setState(request.state().trim());
        address.setCountry(request.country().trim());
        address.setPostalCode(request.postalCode().trim());

        address.setAddressType(
                request.addressType() == null
                        ? null
                        : request.addressType().trim()
        );
    }

    private AddressResponse mapToResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getPhoneNumber(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getCountry(),
                address.getPostalCode(),
                address.getAddressType(),
                address.isDefaultAddress(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }
}
