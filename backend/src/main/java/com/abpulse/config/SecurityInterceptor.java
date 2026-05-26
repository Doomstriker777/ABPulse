package com.abpulse.config;

import com.abpulse.dto.AuthResponse;
import com.abpulse.exception.ForbiddenException;
import com.abpulse.exception.UnauthorizedException;
import com.abpulse.model.Role;
import com.abpulse.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor that guards API routes and checks session token.
 */
@Component
@RequiredArgsConstructor
public class SecurityInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Always allow OPTIONS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Authorization token is missing or invalid");
        }

        String token = authHeader.substring(7);
        // This throws UnauthorizedException if session is invalid or expired
        AuthResponse userContext = authService.validateSession(token);

        // Bind user context to the request attributes for downstream controllers if needed
        request.setAttribute("currentUser", userContext);

        String method = request.getMethod();
        String path = request.getRequestURI();
        Role role = userContext.getRole();

        // Enforce Role-Based Access Control (RBAC)
        // If the request is mutating (POST, PUT, DELETE), enforce rules:
        if (!"GET".equalsIgnoreCase(method)) {
            // 1. DEVELOPER role is completely read-only for system resources.
            //    Exception: they can trigger logout (POST /auth/logout)
            if (role == Role.DEVELOPER) {
                if (!path.endsWith("/auth/logout")) {
                    throw new ForbiddenException("DEVELOPER role does not have permission to modify system configurations or resources.");
                }
            }

            // 2. SRE role is allowed to modify services, incidents, alerts,
            //    but is restricted from modifying Teams. Only ADMIN can manage teams.
            if (role == Role.SRE) {
                if (path.startsWith("/api/v1/teams")) {
                    throw new ForbiddenException("SRE role does not have permission to manage engineering teams.");
                }
            }
        }

        return true;
    }
}
