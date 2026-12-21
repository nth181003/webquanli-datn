package com.example.webquanli.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.webquanli.model.DatBan;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.DatBanRepository;
import com.example.webquanli.repository.MonAnRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/datban")
public class DatBanController {

    @Autowired
    private DatBanRepository repo;

    @Autowired
    private MonAnRepository monRepo;

    private static final String KEY_USER = "currentUser";
    private static final String KEY_TMP  = "DATBAN_TMP";

    private static final int TONG_SO_BAN = 10;    // Tổng số bàn của nhà hàng
    private static final int THOI_LUONG_GIO = 2;  // Mỗi lượt đặt bàn giữ chỗ 2 tiếng

    // ===========================
    // HIỂN THỊ FORM ĐẶT BÀN
    // ===========================
    @GetMapping
    public String formDatBan(Model model, HttpSession session) {

        DatBan datBan = (DatBan) session.getAttribute(KEY_TMP);
        if (datBan == null) {
            datBan = new DatBan();
        }

        model.addAttribute("datBan", datBan);
        model.addAttribute("tongSoBan", TONG_SO_BAN);
        model.addAttribute("dsMon", monRepo.findAll());

        return "datban";
    }

    // ===========================
    // API LẤY DANH SÁCH BÀN ĐANG BẬN THEO NGÀY + GIỜ
    // ===========================
    @GetMapping("/ban-dang-ban")
    @ResponseBody
    public List<Integer> getBanDangBan(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngayDat,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime gioDat) {

        return getBookedTableNumbers(ngayDat, gioDat);
    }

    // ===========================
    // GET /datban/themmon
    // ===========================
    @GetMapping("/themmon")
    public String themMonGet() {
        return "redirect:/datban";
    }

    // ===========================
    // POST /datban/themmon
    // ===========================
    @PostMapping("/themmon")
    public String themMonTam(@ModelAttribute DatBan datBan,
                             HttpSession session) {

        User u = (User) session.getAttribute(KEY_USER);
        if (u == null) {
            return "redirect:/dang-nhap";
        }

        session.setAttribute(KEY_TMP, datBan);
        return "redirect:/";
    }

    // ===========================
    // POST /datban
    // ===========================
    @PostMapping
    public String datBan(@ModelAttribute DatBan datBan,
                         HttpSession session,
                         RedirectAttributes ra) {

        User u = (User) session.getAttribute(KEY_USER);
        if (u == null) {
            return "redirect:/dang-nhap";
        }

        LocalDate ngayDat = datBan.getNgayDat();
        LocalTime gioDat = datBan.getGioDat();
        Integer soBan = datBan.getSoBan();

        if (ngayDat == null || gioDat == null) {
            session.setAttribute(KEY_TMP, datBan);
            ra.addFlashAttribute("error", "Vui lòng chọn đầy đủ ngày và giờ đặt bàn!");
            return "redirect:/datban";
        }

        if (soBan == null || soBan < 1 || soBan > TONG_SO_BAN) {
            session.setAttribute(KEY_TMP, datBan);
            ra.addFlashAttribute("error", "Vui lòng chọn một bàn còn trống trên sơ đồ (Bàn 1 - Bàn " + TONG_SO_BAN + ")!");
            return "redirect:/datban";
        }

        if (ngayDat.isBefore(LocalDate.now())) {
            session.setAttribute(KEY_TMP, datBan);
            ra.addFlashAttribute("error", "Không thể đặt bàn cho ngày đã qua!");
            return "redirect:/datban";
        }

        List<Integer> banDangBan = getBookedTableNumbers(ngayDat, gioDat);

        if (banDangBan.contains(soBan)) {
            session.setAttribute(KEY_TMP, datBan);
            ra.addFlashAttribute("error",
                    "Bàn số " + soBan + " hiện đang được sử dụng trong khung giờ " + gioDat +
                    " ngày " + ngayDat + ". Vui lòng chọn bàn khác còn trống!");
            return "redirect:/datban";
        }

        datBan.setUserId(u.getId());
        datBan.setTrangThai("CHO_XAC_NHAN");
        if (datBan.getCreatedAt() == null) {
            datBan.setCreatedAt(LocalDateTime.now());
        }

        repo.save(datBan);

        session.removeAttribute(KEY_TMP);

        return "redirect:/datban/success";
    }

    // ===========================
    // LỌC BÀN ĐANG BẬN TRONG KHUNG 2 TIẾNG
    // ===========================
    private List<Integer> getBookedTableNumbers(LocalDate ngayDat, LocalTime gioDat) {
        LocalTime minStart = gioDat.minusHours(THOI_LUONG_GIO);
        LocalTime endTime = gioDat.plusHours(THOI_LUONG_GIO);
        boolean wrapsMidnight = minStart.isAfter(gioDat) || endTime.isBefore(gioDat);

        return repo.findByNgayDat(ngayDat).stream()
                .filter(d -> d.getSoBan() != null && d.getGioDat() != null)
                .filter(d -> !"DA_HUY".equals(d.getTrangThai()) && !"HOAN_THANH".equals(d.getTrangThai()))
                .filter(d -> wrapsMidnight || (d.getGioDat().isAfter(minStart) && d.getGioDat().isBefore(endTime)))
                .map(DatBan::getSoBan)
                .distinct()
                .toList();
    }

    // ===========================
    // TRANG THÀNH CÔNG
    // ===========================
    @GetMapping("/success")
    public String success() {
        return "datban-success";
    }

    // ===========================
    // LỊCH SỬ ĐẶT BÀN
    // ===========================
    @GetMapping("/lichsu")
    public String lichSu(HttpSession session, Model model) {

        User u = (User) session.getAttribute(KEY_USER);
        if (u == null) {
            return "redirect:/dang-nhap";
        }

        model.addAttribute("list", repo.findByUserId(u.getId()));
        return "lichsu-datban";
    }
}