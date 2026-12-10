package com.corbi.vbotetest.config;

import com.corbi.vbotetest.filter.LoggingFilter;
import com.corbi.vbotetest.servlet.SimpleServlet;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<LoggingFilter> loggingFilterRegistration() {
        FilterRegistrationBean<LoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new LoggingFilter());

        registration.addUrlPatterns("/*");

        registration.setOrder(1);

        return registration;
    }

    @Bean
    public ServletRegistrationBean<SimpleServlet> servlet1Registration() {
        ServletRegistrationBean<SimpleServlet> registration = new ServletRegistrationBean<>(new SimpleServlet(), "/mi-servlet-1");
        registration.setLoadOnStartup(1);
        return registration;
    }

    @Bean
    public ServletRegistrationBean<SimpleServlet> servlet2Registration() {
        ServletRegistrationBean<SimpleServlet> registration = new ServletRegistrationBean<>(new SimpleServlet(), "/mi-servlet-2");
        registration.setLoadOnStartup(1);
        return registration;
    }
}
