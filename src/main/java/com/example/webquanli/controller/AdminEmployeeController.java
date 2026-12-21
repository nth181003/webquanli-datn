package com.example.webquanli.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.webquanli.model.User;
import com.example.webquanli.repository.UserRepository;

@Controller
@RequestMapping("/admin/nhanvien")
public class AdminEmployeeController {

    @Autowired
    private UserRepository userRepo;

    // DANH SÁCH NHÂN VIÊN
    @GetMapping
    public String list(Model model) {
        List<User> list = userRepo.findByRole("EMPLOYEE");
        model.addAttribute("list", list);
        return "admin/nhanvien/list";
    }

    // FORM SỬA
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        User nv = userRepo.findById(id).orElse(null);
        model.addAttribute("nv", nv);
        return "admin/nhanvien/edit";
    }

    // LƯU SỬA
    @PostMapping("/edit")
    public String update(@ModelAttribute User nv) {
        nv.setRole("EMPLOYEE"); 
        userRepo.save(nv);
        return "redirect:/admin/nhanvien";
    }


    // FORM THÊM NHÂN VIÊN
@GetMapping("/add")
public String addForm(Model model) {
    User nv = new User();
    nv.setRole("EMPLOYEE"); // mặc định là nhân viên
    model.addAttribute("nv", nv);
    return "admin/nhanvien/add";
}

// LƯU NHÂN VIÊN MỚI
@PostMapping("/add")
public String save(@ModelAttribute User nv) {
    nv.setRole("EMPLOYEE"); 
    userRepo.save(nv);
    return "redirect:/admin/nhanvien";
}
    // XÓA
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        userRepo.deleteById(id);
        return "redirect:/admin/nhanvien";
    }
}
