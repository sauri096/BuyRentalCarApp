package com.mlv.cars.config;

import com.mlv.cars.session.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final UserSession userSession;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String path = request.getRequestURI();

        // Public paths — accessible without login
        if (path.startsWith("/auth") || path.startsWith("/css") ||
                path.startsWith("/js") || path.equals("/") ||
                path.startsWith("/h2-console")) {
            return true;
        }

        // Admin-only paths
        if (path.startsWith("/car/create") || path.startsWith("/car/edit") ||
                path.startsWith("/car/delete") || path.startsWith("/admin")) {
            if (!userSession.isAuthenticated() || !userSession.isAdmin()) {
                response.sendRedirect("/auth/login?error=unauthorized");
                return false;
            }
            return true;
        }

        // Authenticated paths
        if (!userSession.isAuthenticated()) {
            response.sendRedirect("/auth/login");
            return false;
        }

        return true;
    }
}
