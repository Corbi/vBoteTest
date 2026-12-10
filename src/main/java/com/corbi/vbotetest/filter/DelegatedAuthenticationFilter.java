package com.corbi.vbotetest.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.GenericFilterBean;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

public class DelegatedAuthenticationFilter extends GenericFilterBean {

    private final HandlerExceptionResolver resolver;

    public DelegatedAuthenticationFilter(HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(req, res);
        } catch (Exception ex) {
            resolver.resolveException((HttpServletRequest) req, (HttpServletResponse) res, null, ex);
        }
    }
}
