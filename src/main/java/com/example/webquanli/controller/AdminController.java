package com.example.webquanli.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.webquanli.model.DatBan;
import com.example.webquanli.model.DinhLuongMon;
import com.example.webquanli.model.GioHang;
import com.example.webquanli.model.GioHangChiTiet;
import com.example.webquanli.model.HoaDon;
import com.example.webquanli.model.HoaDonChiTiet;
import com.example.webquanli.model.LichSuXuatKho;
import com.example.webquanli.model.MonAn;
import com.example.webquanli.model.NguyenLieu;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.DatBanRepository;
import com.example.webquanli.repository.DinhLuongMonRepository;
import com.example.webquanli.repository.GioHangChiTietRepository;
import com.example.webquanli.repository.GioHangRepository;
import com.example.webquanli.repository.HoaDonChiTietRepository;
import com.example.webquanli.repository.HoaDonRepository;
import com.example.webquanli.repository.LichSuXuatKhoRepository;
import com.example.webquanli.repository.MonAnRepository;
import com.example.webquanli.repository.NguyenLieuRepository;
import com.example.webquanli.repository.UserRepository;
import com.example.webquanli.service.RandomForestService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private MonAnRepository monAnRepo;

    @Autowired
    private DatBanRepository datBanRepo;

    @Autowired
    private GioHangRepository cartRepo;

    @Autowired
    private GioHangChiTietRepository ghctRepo;

    @Autowired
    private HoaDonRepository hoaDonRepo;

    @Autowired
    private HoaDonChiTietRepository hdctRepo;

    @Autowired
    private DinhLuongMonRepository dinhLuongRepo;

    @Autowired
    private NguyenLieuRepository nguyenLieuRepo;

    @Autowired
    private LichSuXuatKhoRepository xuatKhoRepo;

    @Autowired
    private RandomForestService randomForestService;


    // ===========================
    // DASHBOARD
    // ===========================
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long khachHang = userRepo.countByRole("USER");
        long sanPham = monAnRepo.count();
        double doanhThu = cartRepo.findAll().stream()
                .filter(c -> "PAID".equals(c.getStatus()))
                .mapToDouble(c -> c.getTongTien() == null ? 0 : c.getTongTien())
                .sum();

        model.addAttribute("khachhang", khachHang);
        model.addAttribute("sanpham", sanPham);
        model.addAttribute("doanhthu", doanhThu);

        return "admin/dashboard";
    }


    // ===========================
    // TRẢ BÀN / HOÀN THÀNH ĐẶT BÀN
    // ===========================
    @GetMapping("/datban/hoanthanh/{id}")
    public String hoanThanhDatBan(@PathVariable Integer id) {
        DatBan d = datBanRepo.findById(id).orElse(null);
        if (d != null) {
            d.setTrangThai("HOAN_THANH");
            datBanRepo.save(d);
        }
        return "redirect:/admin/datban";
    }


    // ===========================
    // QUẢN LÝ MÓN ĂN (CRUD)
    // ===========================
    @GetMapping("/monan")
    public String listMonAn(Model model) {
        model.addAttribute("list", monAnRepo.findAll());
        return "admin/monan-list";
    }

    @GetMapping("/monan/new")
    public String newMonAn(Model model) {
        model.addAttribute("mon", new MonAn());
        return "admin/monan-form";
    }

    @PostMapping("/monan/save")
    public String saveMonAn(@ModelAttribute("mon") MonAn mon) {
        monAnRepo.save(mon);
        return "redirect:/admin/monan";
    }

    @GetMapping("/monan/edit/{id}")
    public String editMonAn(@PathVariable Integer id, Model model) {
        model.addAttribute("mon", monAnRepo.findById(id).orElseThrow());
        return "admin/monan-form";
    }

    @GetMapping("/monan/delete/{id}")
    public String deleteMonAn(@PathVariable Integer id) {
        monAnRepo.deleteById(id);
        return "redirect:/admin/monan";
    }


    // ===========================
    // QUẢN LÝ KHÁCH HÀNG
    // ===========================
    @GetMapping("/khach-hang")
    public String listKhachHang(Model model) {
        model.addAttribute("users", userRepo.findByRole("USER"));
        return "admin/khachhang/list";
    }

    @GetMapping("/khach-hang/add")
    public String addKhachHang(Model model) {
        model.addAttribute("user", new User());
        return "admin/khachhang/form";
    }

    @PostMapping("/khach-hang/add")
    public String saveKhachHang(@ModelAttribute User user) {
        user.setRole("USER");
        userRepo.save(user);
        return "redirect:/admin/khach-hang";
    }

    @GetMapping("/khach-hang/edit/{id}")
    public String editKhachHang(@PathVariable Integer id, Model model) {
        model.addAttribute("user", userRepo.findById(id).orElseThrow());
        return "admin/khachhang/form";
    }

    @PostMapping("/khach-hang/edit")
    public String updateKhachHang(@ModelAttribute User user) {
        user.setRole("USER");
        userRepo.save(user);
        return "redirect:/admin/khach-hang";
    }

    @GetMapping("/khach-hang/delete/{id}")
    public String deleteKhachHang(@PathVariable Integer id) {
        userRepo.deleteById(id);
        return "redirect:/admin/khach-hang";
    }


    // ===========================
    // QUẢN LÝ ĐƠN HÀNG
    // ===========================
    @GetMapping("/donhang")
    public String listDonHang(Model model) {
        model.addAttribute("orders", cartRepo.findAll());
        return "admin/donhang/list";
    }

    @GetMapping("/donhang/view/{id}")
    public String viewDonHang(@PathVariable Integer id, Model model) {
        GioHang order = cartRepo.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/admin/donhang";
        }
        model.addAttribute("order", order);
        model.addAttribute("items", ghctRepo.findByGioHang(order));
        return "admin/donhang/detail";
    }

    @GetMapping("/donhang/delete/{id}")
    public String deleteDonHang(@PathVariable Integer id) {
        cartRepo.deleteById(id);
        return "redirect:/admin/donhang";
    }


    // ===========================
    // XÁC NHẬN ĐƠN → HIỆN FORM TẠO HÓA ĐƠN
    // ===========================
    @GetMapping("/donhang/confirm/{id}")
    public String showConfirmForm(@PathVariable Integer id, Model model) {

        GioHang order = cartRepo.findById(id).orElse(null);

        if (order == null) {
            return "redirect:/admin/donhang";
        }

        model.addAttribute("order", order);
        model.addAttribute("hoadon", new HoaDon());

        return "admin/donhang/confirm";
    }


    // ===========================
    // TẠO HÓA ĐƠN + COPY MÓN ĂN + TRỪ KHO
    // ===========================
    @PostMapping("/donhang/confirm")
    public String createInvoice(
            @ModelAttribute("hoadon") HoaDon hoadon,
            @RequestParam("orderId") Integer orderId) {

        GioHang order = cartRepo.findById(orderId).orElseThrow();
        boolean chuaTruKho = !"PAID".equals(order.getStatus());

        // 1. Cập nhật trạng thái đơn hàng + thời gian duyệt
        order.setStatus("PAID");
        order.setLastUpdate(LocalDateTime.now());
        cartRepo.save(order);

        // 2. Tạo hóa đơn
        hoadon.setGioHang(order);
        hoadon.setUser(order.getUser());
        hoadon.setTongTien(order.getTongTien());
        hoadon.setPhuongThucTt(order.getPhuongThucThanhToan());
        hoadon.setNgayTao(LocalDateTime.now());

        HoaDon savedInvoice = hoaDonRepo.save(hoadon);

        // 3. Copy các món từ giỏ hàng → hóa đơn chi tiết & trừ kho nếu chưa trừ
        List<GioHangChiTiet> items = ghctRepo.findByGioHang(order);

        for (GioHangChiTiet item : items) {
            HoaDonChiTiet ct = new HoaDonChiTiet();
            ct.setHoaDon(savedInvoice);
            ct.setMonAn(item.getMonAn());
            ct.setSoLuong(item.getSoLuong());
            ct.setGia(item.getGiaTaiThoiDiem());
            hdctRepo.save(ct);

            if (chuaTruKho && item.getMonAn() != null) {
                List<DinhLuongMon> congThucList = dinhLuongRepo.findByMonAnId(item.getMonAn().getId());
                for (DinhLuongMon dl : congThucList) {
                    NguyenLieu nl = nguyenLieuRepo.findById(dl.getNguyenLieuId()).orElse(null);
                    if (nl != null) {
                        double luongTieuHao = Math.round((dl.getSoLuongCan() * item.getSoLuong()) * 100.0) / 100.0;

                        double tonMoi = Math.max(0.0, Math.round((nl.getSoLuongTon() - luongTieuHao) * 100.0) / 100.0);
                        nl.setSoLuongTon(tonMoi);
                        nguyenLieuRepo.save(nl);

                        LichSuXuatKho xuatKho = new LichSuXuatKho();
                        xuatKho.setNguyenLieuId(nl.getId());
                        xuatKho.setSoLuongXuat(luongTieuHao);
                        xuatKho.setLoaiXuat("BAN_HANG");
                        xuatKho.setNgayXuat(LocalDate.now());
                        xuatKho.setHoaDonId(savedInvoice.getId());
                        xuatKhoRepo.save(xuatKho);
                    }
                }
            }
        }

        // Cập nhật lại dự đoán AI sau khi xuất kho bán hàng
        randomForestService.chayDuDoanTatCaNguyenLieu();

        return "redirect:/admin/hoadon";
    }


    // ===========================
    // THỐNG KÊ
    // ===========================
    @GetMapping("/thongke")
    public String thongKe(Model model) {

        double tongDoanhThu = cartRepo.findAll().stream()
                .filter(c -> "PAID".equals(c.getStatus()))
                .mapToDouble(c -> c.getTongTien() == null ? 0 : c.getTongTien())
                .sum();

        long soDonThanhToan = cartRepo.findAll().stream()
                .filter(c -> "PAID".equals(c.getStatus()))
                .count();

        model.addAttribute("doanhthu", tongDoanhThu);
        model.addAttribute("sodon", soDonThanhToan);

        return "admin/thongke/index";
    }


    // ===========================
    // QUẢN LÝ ADMIN
    // ===========================
    @GetMapping("/admins")
    public String listAdmins(Model model) {
        model.addAttribute("admins", userRepo.findByRole("ADMIN"));
        return "admin/admins/list";
    }

    @GetMapping("/admins/add")
    public String addAdmin(Model model) {
        User admin = new User();
        admin.setRole("ADMIN");
        model.addAttribute("admin", admin);
        return "admin/admins/form";
    }

    @PostMapping("/admins/add")
    public String saveAdmin(@ModelAttribute User admin) {
        admin.setRole("ADMIN");
        userRepo.save(admin);
        return "redirect:/admin/admins";
    }

    @GetMapping("/admins/edit/{id}")
    public String editAdmin(@PathVariable Integer id, Model model) {
        model.addAttribute("admin", userRepo.findById(id).orElseThrow());
        return "admin/admins/form";
    }

    @PostMapping("/admins/edit")
    public String updateAdmin(@ModelAttribute User admin) {
        admin.setRole("ADMIN");
        userRepo.save(admin);
        return "redirect:/admin/admins";
    }

    @GetMapping("/admins/delete/{id}")
    public String deleteAdmin(@PathVariable Integer id) {
        userRepo.deleteById(id);
        return "redirect:/admin/admins";
    }
}