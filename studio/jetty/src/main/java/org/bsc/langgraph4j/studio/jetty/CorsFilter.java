package org.bsc.langgraph4j.studio.jetty;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Set;

import static java.util.Objects.requireNonNullElse;

/**
 * Custom CORS Filter for Jetty — no external dependencies.
 * Supports:
 * - Allowed origins (whitelist)
 * - Credentials support
 * - Preflight (OPTIONS) handling
 * - Standard headers and methods
 */
public class CorsFilter implements Filter {

    private static final String ALLOWED_METHODS = "GET, POST, PUT, DELETE, OPTIONS";
    private static final String ALLOWED_HEADERS = "Content-Type, Authorization, X-Requested-With, Accept";
    private static final int MAX_AGE_SECONDS = 1800; // 30 minutes

    private final Set<String> allowedOrigins;

    public CorsFilter() {
        this.allowedOrigins = Set.of("http://localhost:1234");
    }
    public CorsFilter(String... allowedOrigins) {
        this.allowedOrigins = requireNonNullElse(Set.of( allowedOrigins ), Set.of());
    }
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Get the Origin header from the client
        String origin = req.getHeader("Origin");

        // ✅ Only allow if origin is in our whitelist
        if (origin != null && allowedOrigins.contains(origin)) {
            res.setHeader("Access-Control-Allow-Origin", origin);
            res.setHeader("Access-Control-Allow-Credentials", "true"); // Required if frontend uses credentials
        }

        // Always set these for all requests (even if origin not allowed — avoids preflight errors)
        res.setHeader("Access-Control-Allow-Methods", ALLOWED_METHODS);
        res.setHeader("Access-Control-Allow-Headers", ALLOWED_HEADERS);
        res.setHeader("Access-Control-Max-Age", String.valueOf(MAX_AGE_SECONDS));

        // ✅ Handle preflight (OPTIONS) request — respond immediately
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            res.setStatus(HttpServletResponse.SC_OK);
            return; // Do NOT call chain.doFilter() — we handled it
        }
        // ✅ For non-OPTIONS requests (GET, POST, etc.), continue the filter chain
        chain.doFilter(req, res);
    }

    @Override
    public void init(FilterConfig filterConfig) {
        System.out.println("✅ CustomCorsFilter initialized");
    }

    @Override
    public void destroy() {
        System.out.println("❌ CustomCorsFilter destroyed");
    }
}
