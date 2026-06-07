package com.example.ss20_bai1.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    @GetMapping("/profile")
    public String profile(Authentication authentication) {
        return "Chào " + authentication.getName();
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "Employee Dashboard";
    }
}