package com.shopsphere.admin.customer.dto;

import jakarta.validation.constraints.NotNull;

public record CustomerStatusRequest(
        @NotNull Boolean enabled
) {}

