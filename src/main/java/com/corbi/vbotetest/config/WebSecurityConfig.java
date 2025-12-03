package com.corbi.vbotetest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )


            .authorizeHttpRequests(auth -> auth

                    .requestMatchers(
                            "/api/users/**",
                            "/api/sessions/login/**",
                            "/mi-servlet-1",
                            "/mi-servlet-2"
                    ).permitAll()

                    .anyRequest().authenticated()
            );

        return http.build();
    }
}
