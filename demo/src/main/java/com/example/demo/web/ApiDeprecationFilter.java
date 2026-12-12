package com.example.demo.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Adds standardized deprecation headers to every /api/v1/** response.
 * Deprecation value: 2026-12-07T00:00:00Z as an RFC 9745 timestamp.
 * Sunset value: 2027-06-07T00:00:00Z (six months later).
 */
@Component
public class ApiDeprecationFilter extends OncePerRequestFilter {

    public static final String DEPRECATED_SINCE = "@1796601600";
    public static final String SUNSET = "Mon, 07 Jun 2027 00:00:00 GMT";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.startsWith("/api/v1/")) {
            response.setHeader("Deprecation", DEPRECATED_SINCE);
            response.setHeader("Sunset", SUNSET);
            String successor = "/api/v2/" + path.substring("/api/v1/".length());
            response.setHeader(HttpHeaders.LINK, "<" + successor + ">; rel=\"successor-version\"");
        }
        filterChain.doFilter(request, response);
    }
}
