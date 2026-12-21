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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.webquanli.model.Attendance;
import com.example.webquanli.model.DatBan;
import com.example.webquanli.model.DinhLuongMon;
import com.example.webquanli.model.GioHang;
import com.example.webquanli.model.GioHangChiTiet;
import com.example.webquanli.model.HoaDon;
import com.example.webquanli.model.HoaDonChiTiet;
import com.example.webquanli.model.LichSuXuatKho;
import com.example.webquanli.model.NguyenLieu;
import com.example.webquanli.model.Shift;
import com.example.webquanli.model.ShiftAssignment;
import com.example.webquanli.model.User;
import com.example.webquanli.repository.AttendanceRepository;
import com.example.webquanli.repository.DatBanRepository;
import com.example.webquanli.repository.DinhLuongMonRepository;
import com.example.webquanli.repository.GioHangChiTietRepository;
import com.example.webquanli.repository.GioHangRepository;
import com.example.webquanli.repository.HoaDonChiTietRepository;
import com.example.webquanli.repository.HoaDonRepository;
import com.example.webquanli.repository.LichSuXuatKhoRepository;
import com.example.webquanli.repository.NguyenLieuRepository;
import com.example.webquanli.repository.ShiftAssignmentRepository;
import com.example.webquanli.repository.ShiftRepository;
import com.example.webquanli.service.RandomForestService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/nhanvien")
public class EmployeeController {

    @Autowired
    private AttendanceRepository attendanceRepo;

    @Autowired
    private ShiftAssignmentRepository shiftAssignmentRepo;

    @Autowired
    private ShiftRepository shiftRepo;

    @Autowired
    private DatBanRepository datBanRepo;

    @Autowired
    private GioHangRepository cartRepo;

    @Autowired
    private GioHangChiTietRepository ghctRepo;

    @Autowired
    private HoaDonRepository hdRepo;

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

    // Hàm phụ kiểm tra quyền nhân viên
    private boolean isEmployee(User u) {
        if (u == null || u.getRole() == null) return false;
        String r = u.getRole();
        return "EMPLOYEE".equalsIgnoreCase(r) || "STAFF".equalsIgnoreCase(r);
    }

    // Hàm phụ kiểm tra nhân viên đã check-in hôm nay (và chưa check-out)
    private boolean hasCheckedIn(User nv) {
        Attendance att = attendanceRepo.findByUserIdAndNgay(nv.getId(), LocalDate.now());
        return att != null && "DA_CHECKIN".equals(att.getTrangThai());
    }

    // ============================================================
    // TRANG HOME NHÂN VIÊN (LỊCH CA & CHẤM CÔNG)
    // ============================================================
    @GetMapping("/home")
    public String home(HttpSession session, Model model) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) {
            return "redirect:/dang-nhap";
        }

        model.addAttribute("nv", nv);
        LocalDate today = LocalDate.now();

        ShiftAssignment pc = shiftAssignmentRepo.findFirstByUserIdAndNgay(nv.getId(), today);

        if (pc == null) {
            model.addAttribute("ca", "Chưa được phân ca");
            model.addAttribute("trangThai", "NO_SHIFT");
            return "nhanvien/home";
        }

        Shift ca = shiftRepo.findById(pc.getShiftId()).orElse(null);
        model.addAttribute("ca", ca != null ? ca.getTenCa() : "Không xác định");

        Attendance att = attendanceRepo.findByUserIdAndNgay(nv.getId(), today);

        if (att == null) {
            model.addAttribute("trangThai", "CHUA_CHECKIN");
        } else {
            model.addAttribute("trangThai", att.getTrangThai());
        }

        return "nhanvien/home";
    }

    // ============================================================
    // XEM CHI TIẾT CA LÀM
    // ============================================================
    @GetMapping("/calam")
    public String xemCa(HttpSession session, Model model) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) {
            return "redirect:/dang-nhap";
        }

        LocalDate today = LocalDate.now();

        ShiftAssignment pc = shiftAssignmentRepo.findFirstByUserIdAndNgay(nv.getId(), today);
        if (pc != null) {
            Shift ca = shiftRepo.findById(pc.getShiftId()).orElse(null);
            pc.setShift(ca);
        }

        model.addAttribute("pc", pc);
        model.addAttribute("today", today);

        return "nhanvien/calam";
    }

    // ============================================================
    // CHECK-IN
    // ============================================================
    @GetMapping("/checkin")
    public String showCheckin(Model model, HttpSession session) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) {
            return "redirect:/dang-nhap";
        }

        LocalDate today = LocalDate.now();

        ShiftAssignment pc = shiftAssignmentRepo.findFirstByUserIdAndNgay(nv.getId(), today);
        if (pc == null) {
            model.addAttribute("error", "Hôm nay bạn chưa được phân ca. Không thể check-in!");
            return "nhanvien/checkin";
        }

        model.addAttribute("gio", LocalTime.now());
        return "nhanvien/checkin";
    }

    @PostMapping("/checkin")
    public String doCheckin(HttpSession session) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        LocalDate today = LocalDate.now();

        Attendance existed = attendanceRepo.findByUserIdAndNgay(nv.getId(), today);
        if (existed != null) return "redirect:/nhanvien/home";

        ShiftAssignment pc = shiftAssignmentRepo.findFirstByUserIdAndNgay(nv.getId(), today);
        if (pc == null) return "redirect:/nhanvien/home";

        Shift ca = shiftRepo.findById(pc.getShiftId()).orElse(null);

        Attendance a = new Attendance();
        a.setUserId(nv.getId());
        a.setNgay(today);
        a.setCheckIn(LocalDateTime.now());
        a.setTrangThai("DA_CHECKIN");
        a.setCaLam(ca != null ? ca.getTenCa() : "Không xác định");

        attendanceRepo.save(a);

        return "redirect:/nhanvien/home";
    }

    // ============================================================
    // CHECK-OUT
    // ============================================================
    @GetMapping("/checkout")
    public String showCheckout(Model model, HttpSession session) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) {
            return "redirect:/dang-nhap";
        }

        model.addAttribute("gio", LocalTime.now());
        return "nhanvien/checkout";
    }

    @PostMapping("/checkout")
    public String doCheckout(HttpSession session) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        LocalDate today = LocalDate.now();

        Attendance todayAtt = attendanceRepo.findByUserIdAndNgay(nv.getId(), today);

        if (todayAtt != null && "DA_CHECKIN".equals(todayAtt.getTrangThai())) {
            todayAtt.setCheckOut(LocalDateTime.now());
            todayAtt.setTrangThai("DA_CHECKOUT");
            attendanceRepo.save(todayAtt);
        }

        return "redirect:/nhanvien/home";
    }

    // ============================================================
    // LỊCH SỬ CHẤM CÔNG
    // ============================================================
    @GetMapping("/lichsu")
    public String lichSu(HttpSession session, Model model) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) {
            return "redirect:/dang-nhap";
        }

        model.addAttribute("list", attendanceRepo.findByUserId(nv.getId()));
        return "nhanvien/lichsu";
    }

    // ============================================================
    // 1. QUẢN LÝ ĐẶT BÀN (Xác nhận / Hủy / Trả bàn — không có Xóa)
    // ============================================================
    @GetMapping("/datban")
    public String datBan(HttpSession session, Model model, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi xử lý đặt bàn!");
            return "redirect:/nhanvien/home";
        }

        model.addAttribute("list", datBanRepo.findAll());
        return "nhanvien/datban";
    }

    @GetMapping("/datban/confirm/{id}")
    public String xacNhanDatBan(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi xác nhận đặt bàn!");
            return "redirect:/nhanvien/home";
        }

        DatBan d = datBanRepo.findById(id).orElse(null);
        if (d != null) {
            d.setTrangThai("DA_XAC_NHAN");
            datBanRepo.save(d);
        }
        return "redirect:/nhanvien/datban";
    }

    @GetMapping("/datban/huy/{id}")
    public String huyDatBan(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi hủy đặt bàn!");
            return "redirect:/nhanvien/home";
        }

        DatBan d = datBanRepo.findById(id).orElse(null);
        if (d != null) {
            d.setTrangThai("DA_HUY");
            datBanRepo.save(d);
        }
        return "redirect:/nhanvien/datban";
    }

    @GetMapping("/datban/hoanthanh/{id}")
    public String hoanThanhDatBan(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi trả bàn!");
            return "redirect:/nhanvien/home";
        }

        DatBan d = datBanRepo.findById(id).orElse(null);
        if (d != null) {
            d.setTrangThai("HOAN_THANH");
            datBanRepo.save(d);
        }
        return "redirect:/nhanvien/datban";
    }

    // ============================================================
    // 2. QUẢN LÝ & DUYỆT ĐƠN ĐẶT MÓN (KHÔNG có quyền Xóa)
    // ============================================================
    @GetMapping("/donhang")
    public String listDonHang(HttpSession session, Model model, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi duyệt đơn hàng!");
            return "redirect:/nhanvien/home";
        }

        model.addAttribute("orders", cartRepo.findAll());
        return "nhanvien/donhang";
    }

    @GetMapping("/donhang/view/{id}")
    public String viewDonHang(@PathVariable Integer id, HttpSession session, Model model, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi xem đơn hàng!");
            return "redirect:/nhanvien/home";
        }

        GioHang order = cartRepo.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/nhanvien/donhang";
        }

        model.addAttribute("order", order);
        model.addAttribute("items", ghctRepo.findByGioHang(order));
        return "nhanvien/donhang-detail";
    }

    @GetMapping("/donhang/confirm/{id}")
    public String showConfirmForm(@PathVariable Integer id, HttpSession session, Model model, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi duyệt đơn hàng!");
            return "redirect:/nhanvien/home";
        }

        GioHang order = cartRepo.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/nhanvien/donhang";
        }

        model.addAttribute("order", order);
        model.addAttribute("hoadon", new HoaDon());
        return "nhanvien/donhang-confirm";
    }

    @PostMapping("/donhang/confirm")
    public String createInvoice(
            @ModelAttribute("hoadon") HoaDon hoadon,
            @RequestParam("orderId") Integer orderId,
            HttpSession session,
            RedirectAttributes ra) {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi duyệt đơn hàng!");
            return "redirect:/nhanvien/home";
        }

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

        HoaDon savedInvoice = hdRepo.save(hoadon);

        // 3. Copy món từ giỏ hàng sang hóa đơn chi tiết & trừ kho nếu chưa trừ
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

        return "redirect:/nhanvien/hoadon";
    }

    // ============================================================
    // 3. HÓA ĐƠN & XUẤT PDF (KHÔNG có quyền Xóa)
    // ============================================================
    @GetMapping("/hoadon")
    public String hoaDon(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,
            HttpSession session,
            Model model,
            RedirectAttributes ra
    ) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi xem hóa đơn!");
            return "redirect:/nhanvien/home";
        }

        List<HoaDon> list;
        if (fromDate != null && toDate != null) {
            LocalDateTime from = fromDate.atStartOfDay();
            LocalDateTime to = toDate.atTime(23, 59, 59);
            list = hdRepo.findByNgayTaoBetween(from, to);
        } else {
            list = hdRepo.findAll();
        }

        model.addAttribute("list", list);
        return "nhanvien/hoadon";
    }

    @GetMapping("/hoadon/{id}")
    public String hoaDonDetail(@PathVariable Integer id, HttpSession session, Model model, RedirectAttributes ra) {
        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) return "redirect:/dang-nhap";

        if (!hasCheckedIn(nv)) {
            ra.addFlashAttribute("shiftError", "Bạn cần Check-in ca làm hôm nay trước khi xem hóa đơn!");
            return "redirect:/nhanvien/home";
        }

        HoaDon hd = hdRepo.findById(id).orElse(null);
        if (hd == null) return "redirect:/nhanvien/hoadon";

        List<HoaDonChiTiet> items = hdctRepo.findByHoaDon(hd);
        model.addAttribute("hd", hd);
        model.addAttribute("items", items);
        return "nhanvien/hoadon-detail";
    }

    @GetMapping("/hoadon/pdf/{id}")
    public void exportPdf(@PathVariable Integer id,
                          HttpSession session,
                          HttpServletResponse response) throws Exception {

        User nv = (User) session.getAttribute("currentUser");
        if (!isEmployee(nv)) {
            response.sendRedirect("/dang-nhap");
            return;
        }

        if (!hasCheckedIn(nv)) {
            response.sendRedirect("/nhanvien/home");
            return;
        }

        HoaDon hd = hdRepo.findById(id).orElse(null);
        if (hd == null) return;

        List<HoaDonChiTiet> items = hdctRepo.findByHoaDon(hd);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=hoadon_" + id + ".pdf");

        com.lowagie.text.Document pdf =
                new com.lowagie.text.Document(
                        com.lowagie.text.PageSize.A4, 40, 40, 50, 40);

        com.lowagie.text.pdf.PdfWriter.getInstance(
                pdf, response.getOutputStream());

        pdf.open();

        com.lowagie.text.pdf.BaseFont bf =
                com.lowagie.text.pdf.BaseFont.createFont(
                        "C:/Windows/Fonts/arial.ttf",
                        com.lowagie.text.pdf.BaseFont.IDENTITY_H,
                        com.lowagie.text.pdf.BaseFont.EMBEDDED
                );

        com.lowagie.text.Font titleFont =
                new com.lowagie.text.Font(bf, 20, com.lowagie.text.Font.BOLD);
        com.lowagie.text.Font normalFont =
                new com.lowagie.text.Font(bf, 12);
        com.lowagie.text.Font boldFont =
                new com.lowagie.text.Font(bf, 12, com.lowagie.text.Font.BOLD);

        com.lowagie.text.Paragraph title =
                new com.lowagie.text.Paragraph("HÓA ĐƠN THANH TOÁN", titleFont);
        title.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        pdf.add(title);

        com.lowagie.text.pdf.PdfPTable info =
                new com.lowagie.text.pdf.PdfPTable(2);
        info.setWidthPercentage(100);
        info.setWidths(new float[]{2, 5});
        info.setSpacingAfter(10);

        addInfo(info, "Mã hóa đơn:", hd.getId().toString(), boldFont, normalFont);
        addInfo(info, "Khách hàng:", hd.getUser().getUsername(), boldFont, normalFont);
        addInfo(info, "Ngày tạo:", hd.getNgayTao().toString(), boldFont, normalFont);
        addInfo(info, "Thanh toán:", hd.getPhuongThucTt(), boldFont, normalFont);

        pdf.add(info);

        com.lowagie.text.pdf.PdfPTable table =
                new com.lowagie.text.pdf.PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4, 2, 1, 2});
        table.setSpacingBefore(15);

        addHeader(table, "Món ăn", boldFont);
        addHeader(table, "Giá", boldFont);
        addHeader(table, "SL", boldFont);
        addHeader(table, "T.tiền", boldFont);

        double tong = 0;

        for (HoaDonChiTiet c : items) {
            double gia = c.getGia();
            int sl = c.getSoLuong();
            double tt = gia * sl;
            tong += tt;

            addCell(table, c.getMonAn().getTenMon(), normalFont,
                    com.lowagie.text.Element.ALIGN_LEFT);
            addCell(table, format(gia), normalFont,
                    com.lowagie.text.Element.ALIGN_RIGHT);
            addCell(table, String.valueOf(sl), normalFont,
                    com.lowagie.text.Element.ALIGN_CENTER);
            addCell(table, format(tt), normalFont,
                    com.lowagie.text.Element.ALIGN_RIGHT);
        }

        pdf.add(table);

        com.lowagie.text.Font totalFont =
                new com.lowagie.text.Font(
                        bf, 16, com.lowagie.text.Font.BOLD,
                        new java.awt.Color(200, 0, 0));

        com.lowagie.text.Paragraph total =
                new com.lowagie.text.Paragraph(
                        "TỔNG CỘNG: " + format(tong) + " đ", totalFont);

        total.setAlignment(com.lowagie.text.Element.ALIGN_RIGHT);
        total.setSpacingBefore(20);

        pdf.add(total);
        pdf.close();
    }

    // ===========================
    // HÀM PHỤ XUẤT PDF
    // ===========================
    private void addInfo(com.lowagie.text.pdf.PdfPTable t,
                         String label, String value,
                         com.lowagie.text.Font bold,
                         com.lowagie.text.Font normal) {

        com.lowagie.text.pdf.PdfPCell c1 =
                new com.lowagie.text.pdf.PdfPCell(
                        new com.lowagie.text.Phrase(label, bold));
        c1.setBorder(com.lowagie.text.Rectangle.NO_BORDER);

        com.lowagie.text.pdf.PdfPCell c2 =
                new com.lowagie.text.pdf.PdfPCell(
                        new com.lowagie.text.Phrase(value, normal));
        c2.setBorder(com.lowagie.text.Rectangle.NO_BORDER);

        t.addCell(c1);
        t.addCell(c2);
    }

    private void addHeader(com.lowagie.text.pdf.PdfPTable t,
                           String text,
                           com.lowagie.text.Font font) {

        com.lowagie.text.pdf.PdfPCell cell =
                new com.lowagie.text.pdf.PdfPCell(
                        new com.lowagie.text.Phrase(text, font));
        cell.setHorizontalAlignment(
                com.lowagie.text.Element.ALIGN_CENTER);
        cell.setBackgroundColor(new java.awt.Color(255, 230, 214));
        cell.setPadding(6);
        t.addCell(cell);
    }

    private void addCell(com.lowagie.text.pdf.PdfPTable t,
                         String text,
                         com.lowagie.text.Font font,
                         int align) {

        com.lowagie.text.pdf.PdfPCell cell =
                new com.lowagie.text.pdf.PdfPCell(
                        new com.lowagie.text.Phrase(text, font));
        cell.setHorizontalAlignment(align);
        cell.setPadding(6);
        t.addCell(cell);
    }

    private String format(double value) {
        java.text.NumberFormat nf =
                java.text.NumberFormat.getInstance(
                        new java.util.Locale("vi", "VN"));
        nf.setMaximumFractionDigits(0);
        return nf.format(value);
    }
}