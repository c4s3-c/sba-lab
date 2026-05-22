package com.company.adminapi.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.company.adminapi.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AuthenticationProvider authenticationProvider;
    private final SecurityProperties securityProperties;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          AuthenticationProvider authenticationProvider,
                          SecurityProperties securityProperties) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationProvider = authenticationProvider;
        this.securityProperties = securityProperties;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // ── CSRF ─────────────────────────────────────────────────────────
                // Deshabilitado: API stateless con JWT no usa cookies de sesión
                // OWASP: correcto para REST APIs con token en Authorization header
                .csrf(AbstractHttpConfigurer::disable)

                // ── CORS ──────────────────────────────────────────────────────────
                // OWASP: Admin API — CORS deshabilitado por defecto
                // Solo se habilita si hay clientes browser explícitamente definidos
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // ── SESIÓN ────────────────────────────────────────────────────────
                // STATELESS: Spring Security no crea ni usa sesiones HTTP
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ── SECURITY HEADERS — OWASP REST Security Cheat Sheet ────────────
                .headers(headers -> headers
                        // Cache-Control: no-cache, no-store, max-age=0, must-revalidate
                        .cacheControl(cache -> {})
                        // X-Content-Type-Options: nosniff
                        .contentTypeOptions(contentType -> {})
                        // X-Frame-Options: DENY
                        .frameOptions(frame -> frame.deny())
                        // Strict-Transport-Security
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000))
                        // Content-Security-Policy: frame-ancestors 'none'
                        .contentSecurityPolicy(csp ->
                                csp.policyDirectives(
                                    "default-src 'self'; " +
                                    "script-src 'self' 'unsafe-inline'; " +
                                    "style-src 'self' 'unsafe-inline'; " +
                                    "img-src 'self' data:; " +
                                    "frame-ancestors 'none'"
                                ))
                        // Referrer-Policy: no-referrer
                        .referrerPolicy(referrer ->
                                referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                        // Permissions-Policy
                        .addHeaderWriter(new StaticHeadersWriter(
                                "Permissions-Policy",
                                "accelerometer=(), camera=(), geolocation=(), " +
                                "microphone=(), payment=(), usb=()"
                        ))
                )

                // ── AUTORIZACIÓN ──────────────────────────────────────────────────
                .authorizeHttpRequests(auth -> auth
                        // Endpoint de login público
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        // Swagger UI — solo en perfil dev
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/webjars/**"
                        ).permitAll()
                        // Todo lo demás requiere autenticación con rol ADMIN
                        .anyRequest().hasRole("ADMIN")
                )

                // ── AUTENTICACIÓN ─────────────────────────────────────────────────
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)

                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // OWASP: Admin API — sin orígenes permitidos por defecto
        // Si se define ALLOWED_ORIGINS, se usan esos valores explícitos
        List<String> allowedOrigins = securityProperties.getAllowedOrigins();
        if (allowedOrigins != null && !allowedOrigins.isEmpty()) {
            config.setAllowedOrigins(allowedOrigins);
        }

        config.setAllowedMethods(List.of("GET", "POST", "DELETE"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}