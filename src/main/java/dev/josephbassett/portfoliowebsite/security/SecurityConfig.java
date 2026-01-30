package dev.josephbassett.portfoliowebsite.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final SendMailRateLimitFilter sendMailRateLimitFilter;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/sendMail", "/styles/**", "/js/**", "/assets/**").permitAll()
                        .requestMatchers("/error").permitAll()
                .anyRequest().denyAll())
                .csrf(Customizer.withDefaults())
                .build();
    }
}
