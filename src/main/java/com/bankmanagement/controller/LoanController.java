package com.bankmanagement.controller;

import com.bankmanagement.dto.ErrorResponse;
import com.bankmanagement.model.Customer;
import com.bankmanagement.model.Loan;
import com.bankmanagement.service.CustomerService;
import com.bankmanagement.service.LoanService;
import com.bankmanagement.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/apply")
    public ResponseEntity<?> applyLoan(@RequestParam Long customerId, @RequestBody Loan loan) {
        try {
            // Get the authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    401, "Unauthorized", 
                    "Authentication required. Please provide a valid Bearer token.", 
                    "/api/loans/apply"
                );
                return ResponseEntity.status(401).body(errorResponse);
            }

            String authenticatedUsername = authentication.getName();
            
            // Verify that the authenticated user is applying for their own loan
            Optional<Customer> authenticatedCustomer = customerService.getCustomerByUsername(authenticatedUsername);
            if (authenticatedCustomer.isEmpty()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    404, "User Not Found", 
                    "Authenticated user not found in the system.", 
                    "/api/loans/apply"
                );
                return ResponseEntity.status(404).body(errorResponse);
            }

            // Check if the customerId matches the authenticated user
            if (!authenticatedCustomer.get().getId().equals(customerId)) {
                ErrorResponse errorResponse = new ErrorResponse(
                    403, "Forbidden", 
                    "You can only apply for loans on your own behalf. Customer ID mismatch.", 
                    "/api/loans/apply"
                );
                return ResponseEntity.status(403).body(errorResponse);
            }

            // Validate loan data
            if (loan.getLoanAmount() == null || loan.getLoanAmount() <= 0) {
                ErrorResponse errorResponse = new ErrorResponse(
                    400, "Bad Request", 
                    "Loan amount must be greater than zero.", 
                    "/api/loans/apply"
                );
                return ResponseEntity.status(400).body(errorResponse);
            }

            if (loan.getLoanType() == null || loan.getLoanType().trim().isEmpty()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    400, "Bad Request", 
                    "Loan type is required.", 
                    "/api/loans/apply"
                );
                return ResponseEntity.status(400).body(errorResponse);
            }

            // Apply the loan
            loan.setCustomer(authenticatedCustomer.get());
            loan.setLoanDate(LocalDate.now());
            Loan appliedLoan = loanService.applyLoan(loan);

            return ResponseEntity.ok(Map.of(
                "message", "Loan applied successfully!",
                "loanId", appliedLoan.getId(),
                "customerName", authenticatedCustomer.get().getName(),
                "loanAmount", appliedLoan.getLoanAmount(),
                "loanType", appliedLoan.getLoanType(),
                "applicationDate", appliedLoan.getLoanDate()
            ));

        } catch (Exception e) {
            ErrorResponse errorResponse = new ErrorResponse(
                500, "Internal Server Error", 
                "Failed to apply loan: " + e.getMessage(), 
                "/api/loans/apply"
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @GetMapping("/view/{customerId}")
    public ResponseEntity<?> viewLoans(@PathVariable Long customerId) {
        try {
            // Get the authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    401, "Unauthorized", 
                    "Authentication required. Please provide a valid Bearer token.", 
                    "/api/loans/view/" + customerId
                );
                return ResponseEntity.status(401).body(errorResponse);
            }

            String authenticatedUsername = authentication.getName();
            
            // Verify that the authenticated user is viewing their own loans
            Optional<Customer> authenticatedCustomer = customerService.getCustomerByUsername(authenticatedUsername);
            if (authenticatedCustomer.isEmpty()) {
                ErrorResponse errorResponse = new ErrorResponse(
                    404, "User Not Found", 
                    "Authenticated user not found in the system.", 
                    "/api/loans/view/" + customerId
                );
                return ResponseEntity.status(404).body(errorResponse);
            }

            // Check if the customerId matches the authenticated user
            if (!authenticatedCustomer.get().getId().equals(customerId)) {
                ErrorResponse errorResponse = new ErrorResponse(
                    403, "Forbidden", 
                    "You can only view your own loans. Customer ID mismatch.", 
                    "/api/loans/view/" + customerId
                );
                return ResponseEntity.status(403).body(errorResponse);
            }

            List<Loan> loans = loanService.getLoansByCustomerId(customerId);
            return ResponseEntity.ok(Map.of(
                "customerName", authenticatedCustomer.get().getName(),
                "totalLoans", loans.size(),
                "loans", loans
            ));

        } catch (Exception e) {
            ErrorResponse errorResponse = new ErrorResponse(
                500, "Internal Server Error", 
                "Failed to retrieve loans: " + e.getMessage(), 
                "/api/loans/view/" + customerId
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
