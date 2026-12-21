package com.example.webquanli.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.webquanli.model.MonAn;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.MonAnRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final MonAnRepository monAnRepo;

    public HomeController(MonAnRepository monAnRepo) {
        this.monAnRepo = monAnRepo;
    }

    // TRANG CHỦ
    @GetMapping("/")
    public String home(Model model, HttpSession session) {

        // LẤY USER TỪ SESSION
        User u = (User) session.getAttribute("currentUser");
        model.addAttribute("user", u);

        model.addAttribute("monan", monAnRepo.findAll());
        return "home";
    }

    // LỌC THEO LOẠI MÓN ĂN
    @GetMapping("/category/{loai}")
    public String category(@PathVariable String loai, Model model, HttpSession session) {

        // LẤY USER TỪ SESSION ĐỂ HIỆN TÊN
        User u = (User) session.getAttribute("currentUser");
        model.addAttribute("user", u);

        List<MonAn> list = monAnRepo.findByLoai(loai);
        model.addAttribute("monan", list);
        model.addAttribute("loai", loai);
        return "home";
    }

    // XEM CHI TIẾT MÓN ĂN
    @GetMapping("/monan/{id}")
    public String detail(@PathVariable Integer id, Model model, HttpSession session) {

        // LẤY USER TỪ SESSION
        User u = (User) session.getAttribute("currentUser");
        model.addAttribute("user", u);

        MonAn mon = monAnRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ID: " + id));

        model.addAttribute("mon", mon);
        return "detail";
    }
}
