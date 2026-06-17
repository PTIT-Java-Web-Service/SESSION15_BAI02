package com.re.btvn.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    @GetMapping("/admin/orders")
    public String getOrders() {
        return "List of all orders (ADMIN only)";
    }

    @GetMapping("/public/products")
    public String getPublicProducts() {
        return "List of public products";
    }

    @GetMapping("/")
    public String home() {
        return "Welcome to SmartRetail Hub Homepage";
    }

    @GetMapping("/user/profile")
    public String userProfile() {
        return "User Profile Page";
    }

    // Mock API endpoints for Exercise 2
    @PostMapping("/api/auth/login")
    public String apiLogin() {
        return "API Login Success (Public)";
    }

    @PostMapping("/api/auth/register")
    public String apiRegister() {
        return "API Register Success (Public)";
    }

    @GetMapping("/api/data")
    public String getApiData() {
        return "Secure API Data (Authenticated)";
    }
}
