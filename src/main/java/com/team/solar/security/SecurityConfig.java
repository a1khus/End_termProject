package com.team.solar.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Public JSON endpoints are CSRF-exempt; everything stateful (PATCH stage, admin CMS) is protected.
            .csrf(csrf -> csrf.ignoringRequestMatchers(
                    new AntPathRequestMatcher("/api/estimates", "POST"),
                    new AntPathRequestMatcher("/api/leads", "POST")))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/estimates", "/api/leads").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/estimates/*", "/api/pages", "/api/pages/*").permitAll()
                .requestMatchers("/", "/about", "/services", "/projects", "/contact", "/calculator",
                        "/pages/*", "/sitemap.xml", "/robots.txt", "/error",
                        "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                .requestMatchers("/api/admin/**", "/admin/**").hasRole("ADMIN")
                .requestMatchers("/sales", "/sales/**", "/api/leads", "/api/leads/**").hasAnyRole("SALES", "ADMIN")
                .anyRequest().authenticated())
            .formLogin(Customizer.withDefaults())
            .httpBasic(Customizer.withDefaults())
            .logout(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService users(PasswordEncoder encoder,
                             @Value("${app.security.sales-password}") String salesPassword,
                             @Value("${app.security.admin-password}") String adminPassword) {
        if (salesPassword.length() < 12 || adminPassword.length() < 12) {
            throw new IllegalStateException("SALES_PASSWORD and ADMIN_PASSWORD must be at least 12 characters");
        }
        return new InMemoryUserDetailsManager(
                User.withUsername("sales").password(encoder.encode(salesPassword)).roles("SALES").build(),
                User.withUsername("admin").password(encoder.encode(adminPassword)).roles("ADMIN", "SALES").build());
    }
}
