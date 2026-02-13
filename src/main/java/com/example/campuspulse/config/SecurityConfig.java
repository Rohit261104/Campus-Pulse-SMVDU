package com.example.campuspulse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the application.
 *
 * @Configuration tells Spring: "This class provides beans"
 */
@Configuration
public class SecurityConfig {

    /**
     * Password encoder bean.
     * BCrypt is a one-way hashing algorithm.
     *
     * encode("password") → "$2a$10$AbCdEf..." (hash)
     * matches("password", hash) → true/false
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Security filter chain - controls who can access what.
     *
     * For now, we're disabling security to test easily.
     * Later, we'll add proper JWT authentication.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF (for REST APIs)
                .csrf(csrf -> csrf.disable())

                // Allow all requests (no authentication needed)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );

        return http.build();
    }
}