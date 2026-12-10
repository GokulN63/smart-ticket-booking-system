package com.smartticket.customer_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class TestEndpointSecurityConfig {

    @Bean
    SecurityFilterChain testEndpointSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/test/common/**").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
