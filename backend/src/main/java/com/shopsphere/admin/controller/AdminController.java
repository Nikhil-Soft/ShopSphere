package com.shopsphere.admin.controller;

import org.springframework.web.bind.annotation.*;

        import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public Map<String, String> dashboard() {

        return Map.of(
                "message", "Welcome to ShopSphere Admin Dashboard",
                "status", "SUCCESS"
        );
    }
}

