package com.bankmanagement.controller;

import com.bankmanagement.dto.CustomerRegistrationRequest;
import com.bankmanagement.dto.ErrorResponse;
import com.bankmanagement.model.Customer;
import com.bankmanagement.service.CustomerService;
import com.bankmanagement.service.ValidationService;
import com.bankmanagement.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/customers")
public class CustomerController
 {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ValidationService validationService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody CustomerRegistrationRequest request, BindingResult bindingResult) {
        try {
            // Check for validation errors
            if (bindingResult.hasErrors()) {
                Map<String, String> fieldErrors = new HashMap<>();
                for (FieldError error : bindingResult.getFieldErrors()) {
                    fieldErrors.put(error.getField(), error.getDefaultMessage());
                }
                
                ErrorResponse errorResponse = new ErrorResponse(
                    400, "Validation Error", 
                    "Please correct the following errors: " + fieldErrors.toString(), 
                    "/api/customers/register"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Business logic validation
            List<String> businessErrors = validationService.validateCustomerRegistration(request);
            if (!businessErrors.isEmpty()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    400, "Business Validation Error", 
                    "Registration failed: " + String.join("; ", businessErrors), 
                    "/api/customers/register"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Convert DTO to entity
            Customer customer = new Customer();
            customer.setName(request.getName());
            customer.setUsername(request.getUsername().toLowerCase());
            customer.setPassword(request.getPassword());
            customer.setAddress(request.getAddress());
            customer.setState(request.getState());
            customer.setCountry(request.getCountry());
            customer.setEmail(request.getEmail().toLowerCase());
            customer.setPan(request.getPan().toUpperCase());
            customer.setContactNo(request.getContactNumber());
            customer.setAccountType(request.getAccountType());

            // Register the customer
            Customer registeredCustomer = customerService.registerCustomer(customer);
            
            // Return success response without password
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Customer registered successfully!");
            response.put("customerId", registeredCustomer.getId());
            response.put("username", registeredCustomer.getUsername());
            response.put("email", registeredCustomer.getEmail());
            response.put("name", registeredCustomer.getName());
            response.put("accountType", registeredCustomer.getAccountType());
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ErrorResponse errorResponse = new ErrorResponse(
                500, "Internal Server Error", 
                "Failed to register customer: " + e.getMessage(), 
                "/api/customers/register"
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        return customerService.updateCustomer(id, customer);
    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

        @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            // Get the authenticated user from security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    401, "Unauthorized", 
                    "Authentication required. Please provide a valid Bearer token.", 
                    "/api/customers/profile"
                );
                return ResponseEntity.status(401).body(errorResponse);
            }

            String username = authentication.getName();
            Optional<Customer> customer = customerService.getCustomerByUsername(username);
            
            if (customer.isEmpty()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    404, "User Not Found", 
                    "User profile not found for the authenticated user.", 
                    "/api/customers/profile"
                );
                return ResponseEntity.status(404).body(errorResponse);
            }

            return ResponseEntity.ok(customer.get());
            
        } catch (Exception e) {
            ErrorResponse errorResponse = new ErrorResponse(
                500, "Internal Server Error", 
                "Failed to retrieve profile: " + e.getMessage(), 
                "/api/customers/profile"
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
