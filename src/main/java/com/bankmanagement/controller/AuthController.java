package com.bankmanagement.controller;

import com.bankmanagement.dto.AuthRequest;
import com.bankmanagement.dto.AuthResponse;
import com.bankmanagement.dto.RefreshTokenRequest;
import com.bankmanagement.model.Customer;
import com.bankmanagement.service.CustomerService;
import com.bankmanagement.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequest.getUsername(),
                    authRequest.getPassword()
                )
            );

            if (authentication.isAuthenticated()) {
                String token = jwtUtil.generateToken(authRequest.getUsername());
                String refreshToken = jwtUtil.generateRefreshToken(authRequest.getUsername());
                
                AuthResponse response = new AuthResponse();
                response.setToken(token);
                response.setUsername(authRequest.getUsername());
                response.setMessage("Login successful");
                response.setSuccess(true);
                
                return ResponseEntity.ok(response);
            } else {
                AuthResponse response = new AuthResponse();
                response.setMessage("Invalid credentials");
                response.setSuccess(false);
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            AuthResponse response = new AuthResponse();
            response.setMessage("Authentication failed: " + e.getMessage());
            response.setSuccess(false);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest refreshTokenRequest) {
        try {
            String username = jwtUtil.extractUsername(refreshTokenRequest.getToken());
            
            if (username != null) {
                String newToken = jwtUtil.generateToken(username);
                String newRefreshToken = jwtUtil.generateRefreshToken(username);
                
                AuthResponse response = new AuthResponse();
                response.setToken(newToken);
                response.setUsername(username);
                response.setMessage("Token refreshed successfully");
                response.setSuccess(true);
                
                return ResponseEntity.ok(response);
            } else {
                AuthResponse response = new AuthResponse();
                response.setMessage("Invalid refresh token");
                response.setSuccess(false);
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            AuthResponse response = new AuthResponse();
            response.setMessage("Token refresh failed: " + e.getMessage());
            response.setSuccess(false);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            String username = null;
            
            // If Authorization header is provided, try to extract username from token
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                try {
                    String token = authHeader.substring(7);
                    username = jwtUtil.extractUsername(token);
                } catch (Exception e) {
                    // Token is invalid, but we'll still allow logout
                }
            }
            
            // Clear the security context if any exists
            SecurityContextHolder.clearContext();
            
            AuthResponse response = new AuthResponse();
            response.setUsername(username);
            response.setMessage("Logged out successfully");
            response.setSuccess(true);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // Even if there's an error, we should still return a success response for logout
            AuthResponse response = new AuthResponse();
            response.setMessage("Logged out successfully");
            response.setSuccess(true);
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<AuthResponse> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                String username = jwtUtil.extractUsername(token);
                
                if (username != null && jwtUtil.validateToken(token, username)) {
                    AuthResponse response = new AuthResponse();
                    response.setUsername(username);
                    response.setMessage("Token is valid");
                    response.setSuccess(true);
                    return ResponseEntity.ok(response);
                }
            }
            
            AuthResponse response = new AuthResponse();
            response.setMessage("Invalid token");
            response.setSuccess(false);
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            AuthResponse response = new AuthResponse();
            response.setMessage("Token validation failed: " + e.getMessage());
            response.setSuccess(false);
            return ResponseEntity.badRequest().body(response);
        }
    }
} 