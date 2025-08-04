package com.bankmanagement.service;

import com.bankmanagement.dto.CustomerRegistrationRequest;
import com.bankmanagement.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ValidationService {

    @Autowired
    private CustomerRepository customerRepository;

    public List<String> validateCustomerRegistration(CustomerRegistrationRequest request) {
        List<String> errors = new ArrayList<>();

        // Check if username already exists
        if (customerRepository.findByUsername(request.getUsername().toLowerCase()).isPresent()) {
            errors.add("Username '" + request.getUsername() + "' is already taken. Please choose a different username.");
        }

        // Check if email already exists
        if (customerRepository.findByEmail(request.getEmail().toLowerCase()).isPresent()) {
            errors.add("Email '" + request.getEmail() + "' is already registered. Please use a different email address.");
        }

        // Check if PAN already exists
        if (customerRepository.findByPan(request.getPan().toUpperCase()).isPresent()) {
            errors.add("PAN '" + request.getPan() + "' is already registered. Please check your PAN number.");
        }

        // Validate contact number format for Indian numbers
        if (request.getContactNumber() != null) {
            String contactNo = request.getContactNumber().replaceAll("[\\s\\-()]", "");
            if (contactNo.startsWith("+91")) {
                contactNo = contactNo.substring(3);
            }
            if (contactNo.length() != 10 || !contactNo.matches("^[6-9]\\d{9}$")) {
                errors.add("Please provide a valid 10-digit Indian mobile number starting with 6, 7, 8, or 9.");
            }
        }

        // Validate state and country combination (basic validation)
        if (request.getState() != null && request.getCountry() != null) {
            if (request.getState().equalsIgnoreCase("Tamil Nadu") && !request.getCountry().equalsIgnoreCase("India")) {
                errors.add("Tamil Nadu is a state in India. Please check the country field.");
            }
        }

        return errors;
    }
} 