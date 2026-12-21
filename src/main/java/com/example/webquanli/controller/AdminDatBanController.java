package com.example.webquanli.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.webquanli.model.DatBan;
import com.example.webquanli.repository.DatBanRepository;

@Controller
@RequestMapping("/admin/datban")
public class AdminDatBanController {

    @Autowired
    private DatBanRepository repo;

    // DANH SÁCH
    @GetMapping
    public String list(Model model) {
        model.addAttribute("list", repo.findAll());
        return "admin/datban-list";
    }

    // FORM THÊM
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("datban", new DatBan());
        return "admin/datban-form";
    }

    // LƯU THÊM
    @PostMapping("/add")
    public String addSave(@ModelAttribute DatBan datban) {
        repo.save(datban);
        return "redirect:/admin/datban";
    }

    // FORM SỬA
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        DatBan d = repo.findById(id).orElse(null);
        model.addAttribute("datban", d);
        return "admin/datban-form";
    }

    // LƯU SỬA
    @PostMapping("/edit")
    public String editSave(@ModelAttribute DatBan datban) {
        repo.save(datban);
        return "redirect:/admin/datban";
    }

    // XOÁ
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        repo.deleteById(id);
        return "redirect:/admin/datban";
    }

    // ⭐ XÁC NHẬN ĐẶT BÀN (THÊM MỚI)
    @GetMapping("/confirm/{id}")
    public String confirm(@PathVariable Integer id) {
        DatBan d = repo.findById(id).orElse(null);

        if (d != null) {
            d.setTrangThai("DA_XAC_NHAN");
            repo.save(d);
        }

        return "redirect:/admin/datban";
    }
}
