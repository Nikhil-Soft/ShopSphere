package com.shopsphere.admin.customer.controller;

import com.shopsphere.admin.customer.dto.CustomerResponse;
import com.shopsphere.admin.customer.service.AdminCustomerService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import com.shopsphere.admin.customer.dto.CustomerStatusRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/admin/customers")
public class AdminCustomerController {

    private final AdminCustomerService customerService;

    public AdminCustomerController(
            AdminCustomerService customerService) {
        this.customerService = customerService;
    }

    // Get all customers with pagination
//    @GetMapping
//    public Page<CustomerResponse> getAllCustomers(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size) {
//
//        int safePage = Math.max(page, 0);
//        int safeSize = Math.max(1, Math.min(size, 100));
//
//        return customerService.getAllCustomers(
//                PageRequest.of(
//                        safePage,
//                        safeSize,
//                        Sort.by(Sort.Direction.DESC, "id")
//                )
//        );
//    }
    @GetMapping
    public Page<CustomerResponse> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "id")
        );

        return customerService.getAllCustomers(keyword, pageable);
    }

    // Get customer details
    @GetMapping("/{id}")
    public CustomerResponse getCustomerById(
            @PathVariable Long id) {

        return customerService.getCustomerById(id);
    }

    @PatchMapping("/{customerId}/status")
    public CustomerResponse updateCustomerStatus(
            @PathVariable Long customerId,
            @Valid @RequestBody CustomerStatusRequest request) {

        return customerService.updateCustomerStatus(
                customerId,
                request.enabled()
        );
    }

}

