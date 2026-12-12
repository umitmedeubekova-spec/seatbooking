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
 * Deprecation value: 2027-01-12T00:00:00Z as an RFC 9745 timestamp.
 * Sunset value: 2027-06-30T23:59:59Z.
 */
@Component
public class ApiDeprecationFilter extends OncePerRequestFilter {

    public static final String DEPRECATED_SINCE = "@1799712000";
    public static final String SUNSET = "Wed, 30 Jun 2027 23:59:59 GMT";

    public static final String MIGRATION_LINK =
            "<https://seatbooking.example/docs/migrate-v2>; rel=\"deprecation\"";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.startsWith("/api/v1/")) {
            response.setHeader("Deprecation", DEPRECATED_SINCE);
            response.setHeader("Sunset", SUNSET);
            String successor = "/api/v2/" + path.substring("/api/v1/".length());
            response.setHeader(HttpHeaders.LINK,
                    "<" + successor + ">; rel=\"successor-version\", " + MIGRATION_LINK);
        }
        filterChain.doFilter(request, response);
    }
}
