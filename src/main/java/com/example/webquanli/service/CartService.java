package com.example.webquanli.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.webquanli.model.DinhLuongMon;
import com.example.webquanli.model.GioHang;
import com.example.webquanli.model.GioHangChiTiet;
import com.example.webquanli.model.LichSuXuatKho;
import com.example.webquanli.model.MonAn;
import com.example.webquanli.model.NguyenLieu;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.DinhLuongMonRepository;
import com.example.webquanli.repository.GioHangChiTietRepository;
import com.example.webquanli.repository.GioHangRepository;
import com.example.webquanli.repository.LichSuXuatKhoRepository;
import com.example.webquanli.repository.MonAnRepository;
import com.example.webquanli.repository.NguyenLieuRepository;

@Service
@Transactional
public class CartService {

    private final GioHangRepository gioHangRepo;
    private final GioHangChiTietRepository itemRepo;
    private final MonAnRepository monAnRepo;
    private final DinhLuongMonRepository dinhLuongRepo;
    private final NguyenLieuRepository nguyenLieuRepo;
    private final LichSuXuatKhoRepository xuatKhoRepo;

    public CartService(GioHangRepository gioHangRepo,
                       GioHangChiTietRepository itemRepo,
                       MonAnRepository monAnRepo,
                       DinhLuongMonRepository dinhLuongRepo,
                       NguyenLieuRepository nguyenLieuRepo,
                       LichSuXuatKhoRepository xuatKhoRepo) {
        this.gioHangRepo = gioHangRepo;
        this.itemRepo = itemRepo;
        this.monAnRepo = monAnRepo;
        this.dinhLuongRepo = dinhLuongRepo;
        this.nguyenLieuRepo = nguyenLieuRepo;
        this.xuatKhoRepo = xuatKhoRepo;
    }

    // =======================================
    // LẤY GIỎ PENDING (không tạo mới)
    // =======================================
    public GioHang getPendingCart(User user) {
        return gioHangRepo.findByUserAndStatus(user, "PENDING")
                .stream()
                .max(Comparator.comparing(GioHang::getLastUpdate))
                .orElse(null);
    }

    // =======================================
    // LẤY HOẶC TẠO GIỎ (chỉ khi thêm món)
    // =======================================
    public GioHang getOrCreateCart(User user) {
        GioHang cart = getPendingCart(user);
        if (cart != null) return cart;

        GioHang g = new GioHang();
        g.setUser(user);
        g.setStatus("PENDING");
        g.setTongTien(0.0);
        g.setLastUpdate(LocalDateTime.now());

        return gioHangRepo.save(g);
    }

    // =======================================
    // THÊM VÀO GIỎ
    // =======================================
    public void addToCart(User user, Integer monAnId, int qty) {

        GioHang cart = getOrCreateCart(user);
        MonAn mon = monAnRepo.findById(monAnId).orElseThrow();

        GioHangChiTiet item = itemRepo.findByGioHangAndMonAn(cart, mon).orElse(null);

        if (item == null) {
            item = new GioHangChiTiet();
            item.setGioHang(cart);
            item.setMonAn(mon);
            item.setSoLuong(qty);
            item.setGiaTaiThoiDiem(mon.getGia());
        } else {
            item.setSoLuong(item.getSoLuong() + qty);
        }

        itemRepo.save(item);
        recalcTotal(cart);
    }

    // =======================================
    // UPDATE SỐ LƯỢNG / XÓA ITEM
    // =======================================
    public void updateQuantity(Integer itemId, String type) {

        GioHangChiTiet item = itemRepo.findById(itemId).orElseThrow();

        if (type.equals("plus")) {
            item.setSoLuong(item.getSoLuong() + 1);

        } else if (type.equals("minus")) {
            item.setSoLuong(item.getSoLuong() - 1);

            if (item.getSoLuong() <= 0) {
                itemRepo.delete(item);
                recalcTotal(item.getGioHang());
                return;
            }

        } else if (type.equals("delete")) {
            GioHang cart = item.getGioHang();
            itemRepo.delete(item);
            recalcTotal(cart);
            return;
        }

        itemRepo.save(item);
        recalcTotal(item.getGioHang());
    }

    // =======================================
    // TÍNH LẠI TỔNG TIỀN
    // =======================================
    private void recalcTotal(GioHang cart) {
        List<GioHangChiTiet> list = itemRepo.findByGioHang(cart);

        double total = list.stream()
                .mapToDouble(i -> i.getGiaTaiThoiDiem() * i.getSoLuong())
                .sum();

        cart.setTongTien(total);
        cart.setLastUpdate(LocalDateTime.now());
        gioHangRepo.save(cart);
    }

    public List<GioHangChiTiet> getItems(GioHang cart) {
        return itemRepo.findByGioHang(cart);
    }

    // =======================================
    // XÁC NHẬN ĐƠN HÀNG + TỰ ĐỘNG TRỪ KHO
    // =======================================
    public void confirmOrder(User user, String address, String phone, String note, String payment) {

        GioHang cart = getPendingCart(user);
        if (cart == null) return;

        // Trừ kho theo định lượng của từng món trong giỏ hàng
        List<GioHangChiTiet> items = itemRepo.findByGioHang(cart);
        for (GioHangChiTiet item : items) {
            if (item.getMonAn() == null) continue;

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
                    xuatKhoRepo.save(xuatKho);
                }
            }
        }

        cart.setStatus("PAID");
        cart.setDiaChi(address);
        cart.setSoDienThoai(phone);
        cart.setGhiChu(note);
        cart.setPhuongThucThanhToan(payment);
        cart.setLastUpdate(LocalDateTime.now());

        gioHangRepo.save(cart);
    }

    // =======================================
    // LẤY GIỎ PAID GẦN NHẤT
    // =======================================
    public GioHang getLatestPaidCart(User user) {
        return gioHangRepo.findByUserAndStatus(user, "PAID")
                .stream()
                .max(Comparator.comparing(GioHang::getLastUpdate))
                .orElse(null);
    }

    // =======================================
    // LẤY TẤT CẢ ĐƠN ĐÃ THANH TOÁN (LỊCH SỬ)
    // =======================================
    public List<GioHang> getPaidOrders(User user) {
        return gioHangRepo.findByUserAndStatus(user, "PAID")
                .stream()
                .sorted(Comparator.comparing(GioHang::getLastUpdate).reversed())
                .toList();
    }

    // =======================================
    // LẤY 1 ĐƠN HÀNG THEO ID (CỦA ĐÚNG NGƯỜI DÙNG)
    // =======================================
    public GioHang getOrderByIdAndUser(Integer id, User user) {
        return gioHangRepo.findById(id)
                .filter(g -> g.getUser().getId().equals(user.getId()))
                .orElse(null);
    }
}