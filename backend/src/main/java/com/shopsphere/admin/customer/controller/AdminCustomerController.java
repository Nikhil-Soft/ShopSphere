package com.shopsphere.admin.customer.controller;

import com.shopsphere.admin.customer.dto.CustomerResponse;
import com.shopsphere.admin.customer.service.AdminCustomerService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/customers")
public class AdminCustomerController {

    private final AdminCustomerService customerService;

    public AdminCustomerController(
            AdminCustomerService customerService) {
        this.customerService = customerService;
    }

    // Get all customers with pagination
    @GetMapping
    public Page<CustomerResponse> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(1, Math.min(size, 100));

        return customerService.getAllCustomers(
                PageRequest.of(
                        safePage,
                        safeSize,
                        Sort.by(Sort.Direction.DESC, "id")
                )
        );
    }

    // Get customer details
    @GetMapping("/{id}")
    public CustomerResponse getCustomerById(
            @PathVariable Long id) {

        return customerService.getCustomerById(id);
    }
}

