package com.example.webquanli.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.webquanli.model.GioHang;
import com.example.webquanli.model.GioHangChiTiet;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.GioHangRepository;
import com.example.webquanli.service.CartService;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserOrderController {

    private final GioHangRepository cartRepo;
    private final CartService cartService;

    public UserOrderController(GioHangRepository cartRepo, CartService cartService) {
        this.cartRepo = cartRepo;
        this.cartService = cartService;
    }

    // ============================
    // LỊCH SỬ ĐƠN HÀNG CỦA USER
    // ============================
    @GetMapping("/don-hang-cua-toi")
    public String myOrders(HttpSession session, Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        List<GioHang> orders = cartRepo.findByUserAndStatus(user, "PAID");

        model.addAttribute("orders", orders);
        return "cart/my-orders";  // giao diện khách xem
    }

    // ============================
    // CHI TIẾT ĐƠN HÀNG USER
    // ============================
    @GetMapping("/don-hang-cua-toi/{id}")
    public String orderDetail(@PathVariable Integer id, HttpSession session, Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/dang-nhap";

        GioHang order = cartRepo.findById(id)
                .filter(c -> c.getUser().getId().equals(user.getId())) // chặn xem đơn người khác
                .orElse(null);

        if (order == null)
            return "redirect:/don-hang-cua-toi";

        List<GioHangChiTiet> items = cartService.getItems(order);

        model.addAttribute("order", order);
        model.addAttribute("items", items);

        return "cart/my-order-detail";
    }
}
