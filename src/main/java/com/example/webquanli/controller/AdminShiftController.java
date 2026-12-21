package com.example.webquanli.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.webquanli.model.Shift;
import com.example.webquanli.model.ShiftAssignment;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.ShiftAssignmentRepository;
import com.example.webquanli.repository.ShiftRepository;
import com.example.webquanli.repository.UserRepository;

@Controller
@RequestMapping("/admin")
public class AdminShiftController {

    @Autowired
    private ShiftRepository shiftRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ShiftAssignmentRepository saRepo;

    // ====================
    // DANH SÁCH CA LÀM
    // ====================
    @GetMapping("/ca")
    public String listCa(Model model) {
        model.addAttribute("list", shiftRepo.findAll());
        return "admin/ca-list";
    }

    // FORM THÊM CA
    @GetMapping("/ca/add")
    public String addCa(Model model) {
        model.addAttribute("ca", new Shift());
        return "admin/ca-form";
    }

    @PostMapping("/ca/add")
    public String saveCa(@ModelAttribute Shift ca) {
        shiftRepo.save(ca);
        return "redirect:/admin/ca";
    }

    // FORM SỬA CA
    @GetMapping("/ca/edit/{id}")
    public String editCa(@PathVariable Integer id, Model model) {

        Shift ca = shiftRepo.findById(id).orElse(null);
        if (ca == null) return "redirect:/admin/ca";

        model.addAttribute("ca", ca);
        return "admin/ca-edit";
    }

    @PostMapping("/ca/update")
    public String updateCa(@ModelAttribute Shift ca) {
        shiftRepo.save(ca);
        return "redirect:/admin/ca";
    }

    // XÓA CA
    @GetMapping("/ca/delete/{id}")
    public String deleteCa(@PathVariable Integer id) {
        shiftRepo.deleteById(id);
        return "redirect:/admin/ca";
    }


    // ====================
    // PHÂN CA — FORM
    // ====================
    @GetMapping("/phancong")
    public String phanCongForm(Model model) {

        model.addAttribute("nhanvien", userRepo.findByRole("EMPLOYEE"));
        model.addAttribute("calam", shiftRepo.findAll());

        return "admin/phancong-form";
    }

    // ====================
    // LƯU PHÂN CA
    // ====================
    @PostMapping("/phancong")
    public String savePhanCong(
            @RequestParam Integer userId,
            @RequestParam Integer shiftId,
            @RequestParam String ngay
    ) {
        ShiftAssignment sa = new ShiftAssignment();
        sa.setUserId(userId);
        sa.setShiftId(shiftId);
        sa.setNgay(LocalDate.parse(ngay));

        saRepo.save(sa);

        return "redirect:/admin/phancong/list";
    }

    // ====================
    // DANH SÁCH PHÂN CA
    // ====================
    @GetMapping("/phancong/list")
    public String listPhanCong(Model model) {

        List<ShiftAssignment> list = saRepo.findAll();
        model.addAttribute("list", list);

        // Map userId → tên nhân viên
        Map<Integer, String> userMap = userRepo.findAll().stream()
                .collect(Collectors.toMap(
                        User::getId,
                        u -> (u.getFullName() == null || u.getFullName().trim().isEmpty())
                                ? u.getUsername()
                                : u.getFullName()
                ));

        // Map shiftId → tên ca
        Map<Integer, String> shiftMap = shiftRepo.findAll().stream()
                .collect(Collectors.toMap(
                        Shift::getId,
                        Shift::getTenCa
                ));

        model.addAttribute("userMap", userMap);
        model.addAttribute("shiftMap", shiftMap);

        return "admin/phancong-list";
    }

    // ====================
    // FORM SỬA PHÂN CA
    // ====================
    @GetMapping("/phancong/edit/{id}")
    public String editPhanCong(@PathVariable Integer id, Model model) {

        ShiftAssignment pc = saRepo.findById(id).orElse(null);
        if (pc == null) return "redirect:/admin/phancong/list";

        model.addAttribute("pc", pc);
        model.addAttribute("nhanvien", userRepo.findByRole("EMPLOYEE"));
        model.addAttribute("calam", shiftRepo.findAll());

        return "admin/phancong-edit";
    }

    // ====================
    // CẬP NHẬT PHÂN CA
    // ====================
    @PostMapping("/phancong/update")
    public String updatePhanCong(
            @RequestParam Integer id,
            @RequestParam Integer userId,
            @RequestParam Integer shiftId,
            @RequestParam String ngay
    ) {
        ShiftAssignment pc = saRepo.findById(id).orElse(null);
        if (pc == null) return "redirect:/admin/phancong/list";

        pc.setUserId(userId);
        pc.setShiftId(shiftId);
        pc.setNgay(LocalDate.parse(ngay));

        saRepo.save(pc);
        return "redirect:/admin/phancong/list";
    }

    // ====================
    // XÓA PHÂN CA
    // ====================
    @GetMapping("/phancong/delete/{id}")
    public String deletePhanCong(@PathVariable Integer id) {
        saRepo.deleteById(id);
        return "redirect:/admin/phancong/list";
    }
}
