package com.corbi.vbotetest.config;

import com.corbi.vbotetest.filter.DelegatedAuthenticationFilter;
import com.corbi.vbotetest.filter.TokenAuthenticationFilter;
import com.corbi.vbotetest.service.SessionService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private final SessionService sessionService;
    private final HandlerExceptionResolver resolver;

    public WebSecurityConfig(
            SessionService sessionService,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver
    ) {
        this.sessionService = sessionService;
        this.resolver = resolver;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        TokenAuthenticationFilter tokenFilter =
                new TokenAuthenticationFilter(sessionService, resolver);

        DelegatedAuthenticationFilter delegatedFilter =
                new DelegatedAuthenticationFilter(resolver);

        http

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(tokenFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(delegatedFilter, TokenAuthenticationFilter.class)

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/api/users",
                                "/api/sessions/login",
                                "/mi-servlet-1",
                                "/mi-servlet-2"
                        ).permitAll()

                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
