package com.example.webquanli.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.webquanli.model.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        String uri = req.getRequestURI();
        User u = (User) req.getSession().getAttribute("currentUser");

        // Chưa đăng nhập
        if (u == null) {
            res.sendRedirect("/dang-nhap");
            return false;
        }

        String role = u.getRole() == null ? "" : u.getRole();

        // Chỉ ADMIN mới vào được /admin/**
        if (uri.startsWith("/admin") && !"ADMIN".equalsIgnoreCase(role)) {
            if ("EMPLOYEE".equalsIgnoreCase(role) || "STAFF".equalsIgnoreCase(role)) {
                res.sendRedirect("/nhanvien/home");
            } else {
                res.sendRedirect("/");
            }
            return false;
        }

        // Chỉ EMPLOYEE, STAFF hoặc ADMIN mới vào được /nhanvien/**
        if (uri.startsWith("/nhanvien")
                && !"EMPLOYEE".equalsIgnoreCase(role)
                && !"STAFF".equalsIgnoreCase(role)
                && !"ADMIN".equalsIgnoreCase(role)) {
            res.sendRedirect("/");
            return false;
        }

        return true;
    }
}