package org.example.hethongbophieu.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom success handler để chuyển hướng user dựa trên role
 * - ADMIN -> /admin
 * - USER -> /dashboard
 */
@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        // Kiểm tra role của user
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            // Admin -> chuyển đến trang admin
            System.out.println("✅ Admin login successful - Redirecting to /admin");
            response.sendRedirect("/admin");
        } else {
            // User thường -> chuyển đến dashboard
            System.out.println("✅ User login successful - Redirecting to /dashboard");
            response.sendRedirect("/dashboard");
        }
    }
}

