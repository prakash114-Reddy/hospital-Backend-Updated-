// src/main/java/com/example/hospital/jwt/config/JwtAuthenticationFilter.java
package com.example.hospital.jwt.config;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

import org.slf4j.Logger; // ✅ Import Logger
import org.slf4j.LoggerFactory; // ✅ Import LoggerFactory
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.hospital.enums.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException; // ✅ Import specific JWT exceptions
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class); // ✅ Logger instance

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        logger.info("JwtAuthenticationFilter: Processing request for URI: {}", request.getRequestURI()); // Debug log

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        String username = null; // Initialize username to null

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("JwtAuthenticationFilter: No Authorization header or does not start with Bearer. Skipping JWT authentication."); // Debug log
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7); // Remove "Bearer "
        logger.info("JwtAuthenticationFilter: JWT extracted: {}", jwt); // Debug log (be careful with production logs)

        try {
            username = jwtService.extractUsername(jwt);
            logger.info("JwtAuthenticationFilter: Username extracted from JWT: {}", username); // Debug log
        } catch (ExpiredJwtException e) {
            logger.error("JwtAuthenticationFilter: JWT token is expired: {}", e.getMessage()); // Specific error log
            // You might want to send a 401 Unauthorized response here instead of just continuing the filter chain
            // response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            // return;
        } catch (MalformedJwtException e) {
            logger.error("JwtAuthenticationFilter: JWT token is malformed: {}", e.getMessage()); // Specific error log
        } catch (SignatureException e) {
            logger.error("JwtAuthenticationFilter: Invalid JWT signature: {}", e.getMessage()); // Specific error log
        } catch (Exception e) {
            logger.error("JwtAuthenticationFilter: Error extracting username from JWT: {}", e.getMessage(), e); // Generic error log
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            logger.info("JwtAuthenticationFilter: Username is not null and no existing authentication. Attempting to load UserDetails."); // Debug log
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtService.validateToken(jwt, userDetails)) {
                logger.info("JwtAuthenticationFilter: JWT token is valid for user: {}", username); // Debug log
                Claims claims = jwtService.extractAllClaims(jwt);
                String role = claims.get("role", String.class);
                logger.info("JwtAuthenticationFilter: Role extracted from JWT claims: {}", role); // Debug log

                Collection<GrantedAuthority> authorities =
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)); // ROLE_ prefix required

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

                SecurityContextHolder.getContext().setAuthentication(authToken);
                logger.info("JwtAuthenticationFilter: Authentication set in SecurityContextHolder for user: {}", username); // Debug log
            } else {
                logger.warn("JwtAuthenticationFilter: JWT token validation failed for user: {}", username); // Debug log
            }
        } else if (username == null) {
            logger.warn("JwtAuthenticationFilter: Username is null after extraction. Not authenticating."); // Debug log
        } else {
            logger.info("JwtAuthenticationFilter: User already authenticated in SecurityContext. Skipping."); // Debug log
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        // Log the path being checked
        logger.debug("JwtAuthenticationFilter: Checking shouldNotFilter for path: {}", path); // Debug log

        // Keep permitAll paths here to skip JWT filter for them
        return path.equals("/api/appointments/book") ||
               path.startsWith("/api/auth/") ||
               path.startsWith("/api/otp/"); // ✅ Ensure OTP paths are also not filtered by JWT
    }
}
