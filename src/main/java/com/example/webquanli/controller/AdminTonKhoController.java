package com.example.webquanli.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.webquanli.model.DinhLuongMon;
import com.example.webquanli.model.DuDoanTonKho;
import com.example.webquanli.model.LichSuNhapKho;
import com.example.webquanli.model.LichSuXuatKho;
import com.example.webquanli.model.MonAn;
import com.example.webquanli.model.NguyenLieu;
import com.example.webquanli.repository.DinhLuongMonRepository;
import com.example.webquanli.repository.DuDoanTonKhoRepository;
import com.example.webquanli.repository.LichSuNhapKhoRepository;
import com.example.webquanli.repository.LichSuXuatKhoRepository;
import com.example.webquanli.repository.MonAnRepository;
import com.example.webquanli.repository.NguyenLieuRepository;
import com.example.webquanli.service.RandomForestService;

@Controller
@RequestMapping("/admin/tonkho")
public class AdminTonKhoController {

    @Autowired
    private NguyenLieuRepository nguyenLieuRepository;

    @Autowired
    private LichSuNhapKhoRepository nhapKhoRepository;

    @Autowired
    private LichSuXuatKhoRepository xuatKhoRepository;

    @Autowired
    private DuDoanTonKhoRepository duDoanRepository;

    @Autowired
    private DinhLuongMonRepository dinhLuongRepository;

    @Autowired
    private MonAnRepository monAnRepository;

    @Autowired
    private RandomForestService randomForestService;

    @GetMapping
    public String trangTonKho(Model model) {
        List<NguyenLieu> dsNguyenLieu = nguyenLieuRepository.findAll();
        Map<Integer, NguyenLieu> mapNguyenLieu = dsNguyenLieu.stream()
                .collect(Collectors.toMap(NguyenLieu::getId, nl -> nl));

        List<MonAn> dsMonAn = monAnRepository.findAll();
        Map<Integer, String> mapMonAn = dsMonAn.stream()
                .collect(Collectors.toMap(MonAn::getId, MonAn::getTenMon));

        List<DuDoanTonKho> dsDuDoan = duDoanRepository.findAllByOrderByNgayDuDoanDescIdDesc();
        if (dsDuDoan.isEmpty() && !dsNguyenLieu.isEmpty()) {
            dsDuDoan = randomForestService.chayDuDoanTatCaNguyenLieu();
        }

        Map<Integer, DuDoanTonKho> mapDuDoanMoiNhat = dsDuDoan.stream()
                .collect(Collectors.toMap(
                        DuDoanTonKho::getNguyenLieuId,
                        dd -> dd,
                        (existing, replacement) -> existing
                ));

        long soCanNhapGap = mapDuDoanMoiNhat.values().stream()
                .filter(d -> "CAN_NHAP_GAP".equals(d.getTrangThaiCanhBao())).count();
        long soSapHet = mapDuDoanMoiNhat.values().stream()
                .filter(d -> "SAP_HET".equals(d.getTrangThaiCanhBao())).count();

        model.addAttribute("dsNguyenLieu", dsNguyenLieu);
        model.addAttribute("mapNguyenLieu", mapNguyenLieu);
        model.addAttribute("mapDuDoan", mapDuDoanMoiNhat);
        model.addAttribute("dsNhapKho", nhapKhoRepository.findAllByOrderByNgayNhapDesc());
        model.addAttribute("dsXuatKho", xuatKhoRepository.findAllByOrderByNgayXuatDesc());
        model.addAttribute("dsDinhLuong", dinhLuongRepository.findAll());
        model.addAttribute("dsMonAn", dsMonAn);
        model.addAttribute("mapMonAn", mapMonAn);
        model.addAttribute("soCanNhapGap", soCanNhapGap);
        model.addAttribute("soSapHet", soSapHet);

        return "admin/tonkho";
    }

    @PostMapping("/predict")
    public String chayDuDoanAI(RedirectAttributes redirectAttributes) {
        randomForestService.chayDuDoanTatCaNguyenLieu();
        redirectAttributes.addFlashAttribute("msgSuccess", "Đã huấn luyện lại mô hình Random Forest và cập nhật dự đoán tồn kho!");
        return "redirect:/admin/tonkho";
    }

    @PostMapping("/nguyenlieu/add")
    public String themNguyenLieu(@RequestParam String tenNguyenLieu,
                                 @RequestParam String donViTinh,
                                 @RequestParam Double soLuongTon,
                                 @RequestParam Double mucTonToiThieu,
                                 @RequestParam BigDecimal donGiaNhap,
                                 RedirectAttributes redirectAttributes) {
        NguyenLieu nl = new NguyenLieu();
        nl.setTenNguyenLieu(tenNguyenLieu);
        nl.setDonViTinh(donViTinh);
        nl.setSoLuongTon(soLuongTon);
        nl.setMucTonToiThieu(mucTonToiThieu);
        nl.setDonGiaNhap(donGiaNhap);
        nguyenLieuRepository.save(nl);

        redirectAttributes.addFlashAttribute("msgSuccess", "Đã thêm nguyên liệu mới: " + tenNguyenLieu);
        return "redirect:/admin/tonkho";
    }

    @PostMapping("/nhap")
    public String nhapKho(@RequestParam Integer nguyenLieuId,
                          @RequestParam Double soLuongNhap,
                          @RequestParam BigDecimal donGiaNhap,
                          @RequestParam(required = false) String nhaCungCap,
                          @RequestParam(required = false) String ghiChu,
                          RedirectAttributes redirectAttributes) {
        NguyenLieu nl = nguyenLieuRepository.findById(nguyenLieuId).orElseThrow();
        nl.setSoLuongTon(nl.getSoLuongTon() + soLuongNhap);
        nl.setDonGiaNhap(donGiaNhap);
        nguyenLieuRepository.save(nl);

        LichSuNhapKho ls = new LichSuNhapKho();
        ls.setNguyenLieuId(nguyenLieuId);
        ls.setSoLuongNhap(soLuongNhap);
        ls.setDonGiaNhap(donGiaNhap);
        ls.setNhaCungCap(nhaCungCap);
        ls.setGhiChu(ghiChu);
        ls.setNgayNhap(LocalDateTime.now());
        nhapKhoRepository.save(ls);

        randomForestService.chayDuDoanTatCaNguyenLieu();

        redirectAttributes.addFlashAttribute("msgSuccess", "Đã nhập +" + soLuongNhap + " " + nl.getDonViTinh() + " " + nl.getTenNguyenLieu() + " vào kho!");
        return "redirect:/admin/tonkho";
    }

    @PostMapping("/xuat")
    public String xuatKho(@RequestParam Integer nguyenLieuId,
                          @RequestParam Double soLuongXuat,
                          @RequestParam String loaiXuat,
                          RedirectAttributes redirectAttributes) {
        NguyenLieu nl = nguyenLieuRepository.findById(nguyenLieuId).orElseThrow();
        if (nl.getSoLuongTon() < soLuongXuat) {
            redirectAttributes.addFlashAttribute("msgError", "Số lượng tồn kho của " + nl.getTenNguyenLieu() + " không đủ để xuất!");
            return "redirect:/admin/tonkho";
        }

        nl.setSoLuongTon(Math.round((nl.getSoLuongTon() - soLuongXuat) * 100.0) / 100.0);
        nguyenLieuRepository.save(nl);

        LichSuXuatKho ls = new LichSuXuatKho();
        ls.setNguyenLieuId(nguyenLieuId);
        ls.setSoLuongXuat(soLuongXuat);
        ls.setLoaiXuat(loaiXuat);
        ls.setNgayXuat(LocalDate.now());
        xuatKhoRepository.save(ls);

        randomForestService.chayDuDoanTatCaNguyenLieu();

        redirectAttributes.addFlashAttribute("msgSuccess", "Đã ghi nhận xuất kho " + soLuongXuat + " " + nl.getDonViTinh() + " " + nl.getTenNguyenLieu());
        return "redirect:/admin/tonkho";
    }

    @PostMapping("/dinhluong/add")
    public String themDinhLuong(@RequestParam Integer monAnId,
                                @RequestParam Integer nguyenLieuId,
                                @RequestParam Double soLuongCan,
                                RedirectAttributes redirectAttributes) {
        DinhLuongMon dl = new DinhLuongMon();
        dl.setMonAnId(monAnId);
        dl.setNguyenLieuId(nguyenLieuId);
        dl.setSoLuongCan(soLuongCan);
        dinhLuongRepository.save(dl);

        redirectAttributes.addFlashAttribute("msgSuccess", "Đã lưu công thức định lượng món ăn!");
        return "redirect:/admin/tonkho";
    }

    @GetMapping("/dinhluong/delete/{id}")
    public String xoaDinhLuong(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        dinhLuongRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("msgSuccess", "Đã xóa định lượng!");
        return "redirect:/admin/tonkho";
    }
}