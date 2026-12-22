package com.careerpilot.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Reuse the CORS rules from CorsConfig
            .cors(Customizer.withDefaults())
            // No cookies are used, so there is no CSRF to defend against
            .csrf(csrf -> csrf.disable())
            // No server-side session: every request carries its own token
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/health", "/api/version", "/actuator/health/**").permitAll()
                // Errors are forwarded to /error: without this they would turn into 401
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated())
            // Reads "Authorization: Bearer <token>" and checks it with the JwtDecoder
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}