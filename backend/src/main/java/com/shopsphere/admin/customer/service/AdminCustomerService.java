package com.shopsphere.admin.customer.service;

import com.shopsphere.admin.customer.dto.CustomerResponse;
import com.shopsphere.user.entity.User;
import com.shopsphere.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCustomerService {

    private final UserRepository userRepository;

    public AdminCustomerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllCustomers(Pageable pageable) {
        return userRepository.findAllCustomers(pageable)
                .map(this::mapResponse);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long customerId) {
        User customer = userRepository.findCustomerById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found: " + customerId
                        )
                );

        return mapResponse(customer);
    }

    private CustomerResponse mapResponse(User user) {
        return new CustomerResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.isEnabled()
        );
    }
}

