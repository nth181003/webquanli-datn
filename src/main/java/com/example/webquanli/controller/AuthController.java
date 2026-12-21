package com.example.webquanli.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.webquanli.model.User;
import com.example.webquanli.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserRepository userRepo;

    public AuthController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    // ========== ĐĂNG KÝ ==========
    @GetMapping("/dang-ky")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/dang-ky")
    public String doRegister(@ModelAttribute("user") User user, Model model) {

        if (userRepo.findByUsername(user.getUsername()) != null) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại");
            return "auth/register";
        }

        // mặc định user đăng ký là USER
        user.setRole("USER");
        userRepo.save(user);

        return "auth/success";
    }

    // ========== ĐĂNG NHẬP ==========
    @GetMapping("/dang-nhap")
    public String showLogin() {
        return "auth/login";
    }

    @PostMapping("/dang-nhap")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {

        User u = userRepo.findByUsername(username);

        if (u == null || !u.getPassword().equals(password)) {
            model.addAttribute("error", "Sai tài khoản hoặc mật khẩu");
            return "auth/login";
        }

        // LƯU SESSION
        session.setAttribute("currentUser", u);

        // ⭐ ADMIN
        if ("ADMIN".equalsIgnoreCase(u.getRole())) {
            return "redirect:/admin/dashboard";
        }

        // ⭐ EMPLOYEE
        if ("EMPLOYEE".equalsIgnoreCase(u.getRole()) ||
            "STAFF".equalsIgnoreCase(u.getRole())) {  // phòng trường hợp m dùng STAFF
            return "redirect:/nhanvien/home";
        }

        // ⭐ USER
        return "redirect:/";
    }

    // ========== ĐĂNG XUẤT ==========
    @GetMapping("/dang-xuat")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/dang-nhap";
    }
}
