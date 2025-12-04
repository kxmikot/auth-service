package org.example.authservice.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Minimal Spring Security setup.
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtFilter filter;

    public SecurityConfig(JwtFilter filter) {
        this.filter = filter;
    }

    @Bean
    public SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
        http.httpBasic(basic -> basic.disable());

        http
                .authorizeHttpRequests(config -> config
                        // here we open auth endpoints for user login or registration
                        .requestMatchers("/api/auth/**").permitAll()
                        // serving images without auth
                        .requestMatchers("/uploads/**").permitAll()
                        // ws handshake endpoint, in interceptor we validated token
                        .requestMatchers("/avatar").permitAll()
                        .anyRequest().authenticated()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        http.addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt for password
        return new BCryptPasswordEncoder();
    }

    @PostConstruct
    public void init() {
        System.out.println(">>> SecurityConfig init <<<");
    }
}
