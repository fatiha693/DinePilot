package com.dinepilot.customerservice.service;

import java.util.NoSuchElementException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dinepilot.customerservice.dto.AuthResponse;
import com.dinepilot.customerservice.dto.LoginRequest;
import com.dinepilot.customerservice.dto.ProfileUpdateRequest;
import com.dinepilot.customerservice.dto.RegisterRequest;
import com.dinepilot.customerservice.model.Address;
import com.dinepilot.customerservice.model.Customer;
import com.dinepilot.customerservice.repository.CustomerRepository;
import com.dinepilot.customerservice.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("Email is already registered");
        }

        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .build();

        customer = customerRepository.save(customer);
        String token = jwtUtil.generateToken(customer.getId(), customer.getEmail());
        return new AuthResponse(token, customer.getId(), customer.getName());
    }

    public AuthResponse login(LoginRequest request) {
        Customer customer = customerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(customer.getId(), customer.getEmail());
        return new AuthResponse(token, customer.getId(), customer.getName());
    }

    public Customer getProfile(String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Customer not found: " + id));
    }

    public Customer updateProfile(String id, ProfileUpdateRequest request) {
        Customer customer = getProfile(id);

        if (request.getName() != null) {
            customer.setName(request.getName());
        }
        if (request.getPhone() != null) {
            customer.setPhone(request.getPhone());
        }

        return customerRepository.save(customer);
    }

    public Customer addAddress(String id, Address address) {
        Customer customer = getProfile(id);
        customer.getAddresses().add(address);
        return customerRepository.save(customer);
    }
}
