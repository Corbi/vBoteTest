package com.corbi.vbotetest.servlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class SimpleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("text/plain");
        resp.getWriter().write("Respuesta del Servlet 1. Ruta: " + req.getRequestURI());
        System.out.println("SERVLET 1: Solicitud GET procesada.");
    }
}
