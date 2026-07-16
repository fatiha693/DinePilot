package com.dinepilot.customerservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dinepilot.customerservice.dto.AuthResponse;
import com.dinepilot.customerservice.dto.LoginRequest;
import com.dinepilot.customerservice.dto.ProfileUpdateRequest;
import com.dinepilot.customerservice.dto.RegisterRequest;
import com.dinepilot.customerservice.model.Address;
import com.dinepilot.customerservice.model.Customer;
import com.dinepilot.customerservice.service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(customerService.login(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getProfile(@PathVariable String id, Authentication authentication) {
        requireSelf(id, authentication);
        return ResponseEntity.ok(customerService.getProfile(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateProfile(@PathVariable String id,
                                                   @RequestBody ProfileUpdateRequest request,
                                                   Authentication authentication) {
        requireSelf(id, authentication);
        return ResponseEntity.ok(customerService.updateProfile(id, request));
    }

    @PostMapping("/{id}/addresses")
    public ResponseEntity<Customer> addAddress(@PathVariable String id, @Valid @RequestBody Address address,
                                                Authentication authentication) {
        requireSelf(id, authentication);
        return ResponseEntity.ok(customerService.addAddress(id, address));
    }

    private void requireSelf(String id, Authentication authentication) {
        if (!id.equals(authentication.getName())) {
            throw new AccessDeniedException("Not allowed to access another customer's profile");
        }
    }
}
