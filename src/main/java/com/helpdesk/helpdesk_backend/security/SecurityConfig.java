package com.helpdesk.helpdesk_backend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers("/api/auth/**").permitAll()

                        // Swagger / OpenAPI
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // ADMIN only - user management
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        // SUPPORT_AGENT or ADMIN can update ticket status
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/tickets/*/status"
                        ).hasAnyRole("SUPPORT_AGENT", "ADMIN")

                        // ADMIN only can delete tickets
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/tickets/*"
                        ).hasRole("ADMIN")

                        // All authenticated roles can create tickets
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/tickets"
                        ).hasAnyRole(
                                "CUSTOMER",
                                "SUPPORT_AGENT",
                                "ADMIN"
                        )

                        // All authenticated roles can view tickets
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/tickets/**"
                        ).hasAnyRole(
                                "CUSTOMER",
                                "SUPPORT_AGENT",
                                "ADMIN"
                        )

                        // All authenticated roles can access comments
                        .requestMatchers(
                                "/api/tickets/*/comments/**"
                        ).hasAnyRole(
                                "CUSTOMER",
                                "SUPPORT_AGENT",
                                "ADMIN"
                        )

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}