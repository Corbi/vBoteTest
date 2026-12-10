package com.corbi.vbotetest.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public class LoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        long startTime = System.currentTimeMillis();

        if (request instanceof HttpServletRequest httpRequest) {
            System.out.println("LOGGING FILTER: Petición iniciada a URL: " + httpRequest.getRequestURI());
        }

        try {
            chain.doFilter(request, response);
        } finally {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            if (request instanceof HttpServletRequest httpRequest) {
                System.out.println("LOGGING FILTER: Petición a " + httpRequest.getRequestURI() + " completada en " + duration + "ms.");
            }
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
}
