package com.company.publicapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import com.company.publicapi.dto.request.LoginRequest;
import com.company.publicapi.dto.response.TokenResponse;
import com.company.publicapi.exception.BadCredentialsException;
import com.company.publicapi.security.JwtTokenProvider;
import com.company.publicapi.security.UserPrincipal;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public TokenResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

            // OWASP: verificar rol USER — un ADMIN no puede autenticarse aquí
            boolean isUser = principal.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

            if (!isUser) {
                log.warn("Login attempt by non-user role: {}", request.getEmail());
                throw new BadCredentialsException();
            }

            String token = jwtTokenProvider.generateToken(principal);
            log.info("Successful user login: {}", request.getEmail());

            return new TokenResponse(token, jwtTokenProvider.getExpirationMs());

        } catch (AuthenticationException e) {
            log.warn("Failed login attempt for: {}", request.getEmail());
            throw new BadCredentialsException();
        }
    }

    public void logout(String token) {
        jwtTokenProvider.revokeToken(token);
        log.info("Token revoked successfully");
    }
}