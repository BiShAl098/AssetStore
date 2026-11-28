package org.qalambit.gallery.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiter rateLimiter;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean post = request.getMethod().equals("POST");

        String key = null;
        int limit = 0;
        Duration window = null;

        if (post && (path.equals("/api/auth/login") || path.equals("/api/auth/register"))) {
            key = "auth:" + request.getRemoteAddr();
            limit = 5;
            window = Duration.ofMinutes(1);
        } else if (post && path.equals("/api/models")) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwtAuth) {
                key = "upload:" + jwtAuth.getToken().getSubject();
                limit = 10;
                window = Duration.ofHours(1);
            }
        }   // <-- the if/else-if ends HERE

        if (key != null && !rateLimiter.allow(key, limit, window)) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.setHeader("Retry-After", String.valueOf(window.toSeconds()));
            response.getWriter().write("{\"error\":\"Too many requests, slow down\"}");
            return;
        }

        chain.doFilter(request, response);   // always runs unless we blocked above
    }
}


