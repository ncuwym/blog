package com.devblog.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Value("${admin.password}")
    private String adminPassword;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Skip auth for GET requests and login/config endpoints
        String method = request.getMethod();
        String uri = request.getRequestURI();
        
        if (method.equals("GET")) {
            return true;
        }
        
        if (uri.equals("/api/login") || uri.endsWith("/config/gitalk")) {
            return true;
        }
        
        // Check Authorization header for other POST/PUT/DELETE requests
        String token = request.getHeader("Authorization");
        if (token != null && token.equals("Bearer admin-token")) {
            return true;
        }
        
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("{\"error\":\"Unauthorized\"}");
        return false;
    }
}