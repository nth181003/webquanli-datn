package com.example.webquanli.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.webquanli.model.DinhLuongMon;
import com.example.webquanli.model.GioHang;
import com.example.webquanli.model.GioHangChiTiet;
import com.example.webquanli.model.LichSuXuatKho;
import com.example.webquanli.model.NguyenLieu;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.DinhLuongMonRepository;
import com.example.webquanli.repository.LichSuXuatKhoRepository;
import com.example.webquanli.repository.NguyenLieuRepository;
import com.example.webquanli.service.CartService;

import jakarta.servlet.http.HttpSession;

@Controller
public class CartController {

    private final CartService cartService;

    @Autowired
    private DinhLuongMonRepository dinhLuongMonRepository;

    @Autowired
    private NguyenLieuRepository nguyenLieuRepository;

    @Autowired
    private LichSuXuatKhoRepository lichSuXuatKhoRepository;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ==============================
    // HIỂN THỊ GIỎ HÀNG
    // ==============================
    @GetMapping("/gio-hang")
    public String viewCart(HttpSession session, Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        GioHang cart = cartService.getPendingCart(user);

        if (cart == null) {
            model.addAttribute("items", List.of());
            model.addAttribute("cart", null);
            return "cart/view";
        }

        List<GioHangChiTiet> items = cartService.getItems(cart);

        model.addAttribute("cart", cart);
        model.addAttribute("items", items);
        model.addAttribute("user", user);

        return "cart/view";
    }

    // ==============================
    // THÊM VÀO GIỎ
    // ==============================
    @PostMapping("/gio-hang/add")
    public String addToCart(@RequestParam("id") Integer monAnId,
                            @RequestParam(defaultValue = "1") int qty,
                            HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        cartService.addToCart(user, monAnId, qty);

        return "redirect:/gio-hang";
    }

    // ==============================
    // UPDATE SỐ LƯỢNG
    // ==============================
    @PostMapping("/gio-hang/update")
    public String updateQty(@RequestParam("itemId") Integer itemId,
                            @RequestParam("type") String type,
                            HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        cartService.updateQuantity(itemId, type);

        return "redirect:/gio-hang";
    }

    // ==============================
    // MỞ TRANG THANH TOÁN
    // ==============================
    @GetMapping("/gio-hang/thanh-toan")
    public String showCheckoutPage(HttpSession session, Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        GioHang cart = cartService.getPendingCart(user);
        List<GioHangChiTiet> items = cart != null ? cartService.getItems(cart) : List.of();

        model.addAttribute("cart", cart);
        model.addAttribute("items", items);

        return "cart/checkout";
    }

    // ==============================
    // XÁC NHẬN ĐƠN HÀNG + TỰ ĐỘNG TRỪ KHO
    // ==============================
    @PostMapping("/gio-hang/xac-nhan")
    public String confirmOrder(HttpSession session,
                               @RequestParam String address,
                               @RequestParam String phone,
                               @RequestParam String payment,
                               @RequestParam(required = false) String note,
                               Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        cartService.confirmOrder(user, address, phone, note, payment);

        GioHang paidCart = cartService.getLatestPaidCart(user);
        List<GioHangChiTiet> items = cartService.getItems(paidCart);

        // Tự động trừ nguyên liệu trong kho theo định lượng từng món đã đặt
        truKhoTheoDonHang(items);

        model.addAttribute("cart", paidCart);
        model.addAttribute("items", items);

        return "cart/success";
    }

    private void truKhoTheoDonHang(List<GioHangChiTiet> items) {
        if (items == null) return;

        for (GioHangChiTiet item : items) {
            if (item.getMonAn() == null) continue;

            Integer monAnId = item.getMonAn().getId();
            int soLuongMon = item.getSoLuong();

            List<DinhLuongMon> congThucList = dinhLuongMonRepository.findByMonAnId(monAnId);
            for (DinhLuongMon dl : congThucList) {
                NguyenLieu nl = nguyenLieuRepository.findById(dl.getNguyenLieuId()).orElse(null);
                if (nl != null) {
                    double luongTieuHao = Math.round((dl.getSoLuongCan() * soLuongMon) * 100.0) / 100.0;

                    // 1. Trừ tồn kho hiện tại
                    double tonMoi = Math.max(0.0, Math.round((nl.getSoLuongTon() - luongTieuHao) * 100.0) / 100.0);
                    nl.setSoLuongTon(tonMoi);
                    nguyenLieuRepository.save(nl);

                    // 2. Ghi nhận lịch sử xuất kho để mô hình Random Forest học
                    LichSuXuatKho xuatKho = new LichSuXuatKho();
                    xuatKho.setNguyenLieuId(nl.getId());
                    xuatKho.setSoLuongXuat(luongTieuHao);
                    xuatKho.setLoaiXuat("BAN_HANG");
                    xuatKho.setNgayXuat(LocalDate.now());
                    lichSuXuatKhoRepository.save(xuatKho);
                }
            }
        }
    }

    // ==============================
    // LỊCH SỬ ĐƠN HÀNG
    // ==============================
    @GetMapping("/lich-su-don")
    public String history(HttpSession session, Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        List<GioHang> list = cartService.getPaidOrders(user);

        model.addAttribute("orders", list);

        return "cart/history";
    }

    // ==============================
    // CHI TIẾT 1 ĐƠN HÀNG TRONG LỊCH SỬ
    // ==============================
    @GetMapping("/lich-su-don/{id}")
    public String viewHistoryDetail(@PathVariable Integer id,
                                    HttpSession session,
                                    Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        GioHang order = cartService.getOrderByIdAndUser(id, user);
        if (order == null) return "redirect:/lich-su-don";

        List<GioHangChiTiet> items = cartService.getItems(order);

        model.addAttribute("order", order);
        model.addAttribute("items", items);

        return "cart/history-detail";
    }
}