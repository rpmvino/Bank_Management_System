package com.bankmanagement.config;

import com.bankmanagement.exception.JwtAuthenticationException;
import com.bankmanagement.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        
        // Skip authentication for public endpoints
        if (isPublicEndpoint(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Check if Authorization header is missing
        if (authHeader == null || authHeader.isEmpty()) {
            handleAuthenticationError(response, "You are not authorised to access this resource", 401);
            return;
        }

        // Check if Authorization header has correct format
        if (!authHeader.startsWith("Bearer ")) {
            handleAuthenticationError(response, "You are not authorised to access this resource", 401);
            return;
        }

        final String jwt = authHeader.substring(7);
        
        // Check if token is empty
        if (jwt == null || jwt.trim().isEmpty()) {
            handleAuthenticationError(response, "You are not authorised to access this resource", 401);
            return;
        }

        try {
            final String username = jwtUtil.extractUsername(jwt);
            
            if (username == null || username.trim().isEmpty()) {
                handleAuthenticationError(response, "You are not authorised to access this resource", 401);
                return;
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                try {
                    UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                    
                    if (jwtUtil.validateToken(jwt, userDetails.getUsername())) {
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    } else {
                        handleAuthenticationError(response, "You are not authorised to access this resource", 401);
                        return;
                    }
                } catch (UsernameNotFoundException e) {
                    handleAuthenticationError(response, "You are not authorised to access this resource", 401);
                    return;
                }
            }
            
            filterChain.doFilter(request, response);
            
        } catch (Exception e) {
            handleAuthenticationError(response, "You are not authorised to access this resource", 401);
        }
    }

    private boolean isPublicEndpoint(String requestURI) {
        return requestURI.equals("/api/auth/login") || 
               requestURI.equals("/api/auth/refresh") ||
               requestURI.equals("/api/auth/logout") ||
               requestURI.equals("/api/customers/register") ||
               requestURI.startsWith("/swagger-ui/") ||
               requestURI.startsWith("/v3/api-docs/");
    }

    private void handleAuthenticationError(HttpServletResponse response, String message, int status) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", java.time.LocalDateTime.now().toString());
        errorResponse.put("status", status);
        errorResponse.put("error", status == 401 ? "Unauthorized" : "Forbidden");
        errorResponse.put("message", message);
        errorResponse.put("path", "Authentication Filter");
        
        ObjectMapper mapper = new ObjectMapper();
        String jsonResponse = mapper.writeValueAsString(errorResponse);
        
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
    }
} 