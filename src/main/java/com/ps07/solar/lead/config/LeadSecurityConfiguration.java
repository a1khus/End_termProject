package com.ps07.solar.lead.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration(proxyBeanMethods = false)
@Profile("!demo")
class LeadSecurityConfiguration {

    @Bean
    @Order(1)
    SecurityFilterChain leadApiSecurity(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/leads", "/api/leads/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/leads").permitAll()
                        .anyRequest().hasAnyRole("SALES", "ADMIN"))
                .sessionManagement(sessions -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // API writes require application/json, which cross-origin browsers cannot send without CORS.
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(withDefaults())
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain leadPageSecurity(HttpSecurity http) throws Exception {
        return http.securityMatcher("/leads/new", "/sales/leads", "/sales/leads/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/leads/new").permitAll()
                        .anyRequest().hasAnyRole("SALES", "ADMIN"))
                .httpBasic(withDefaults())
                .build();
    }

    @Bean
    InMemoryUserDetailsManager salesUsers(@Value("${spring.security.user.name:sales}") String name,
            @Value("${spring.security.user.password:}") String password) {
        var users = new InMemoryUserDetailsManager();
        if (!password.isBlank()) {
            var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
            users.createUser(User.withUsername(name).password(encoder.encode(password)).roles("SALES").build());
        }
        return users;
    }
}
