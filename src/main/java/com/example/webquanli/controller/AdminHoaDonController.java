package com.example.webquanli.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.webquanli.model.HoaDon;
import com.example.webquanli.model.HoaDonChiTiet;
import com.example.webquanli.repository.HoaDonChiTietRepository;
import com.example.webquanli.repository.HoaDonRepository;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Controller
public class AdminHoaDonController {

    @Autowired
    private HoaDonRepository hdRepo;

    @Autowired
    private HoaDonChiTietRepository hdctRepo;

    // ===========================
    // DANH SÁCH + LỌC THEO NGÀY
    // ===========================
    @GetMapping("/admin/hoadon")
    public String list(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            Model model
    ) {

        List<HoaDon> list;

        if (fromDate != null && toDate != null) {
            // BAO TRÙM CẢ NGÀY
            LocalDateTime from = fromDate.atStartOfDay();   // 00:00:00
            LocalDateTime to = toDate.atTime(23, 59, 59);   // 23:59:59

            list = hdRepo.findByNgayTaoBetween(from, to);
        } else {
            list = hdRepo.findAll();
        }

        model.addAttribute("list", list);
        return "admin/hoadon/list";
    }

    // ===========================
    // XEM CHI TIẾT HÓA ĐƠN
    // ===========================
    @GetMapping("/admin/hoadon/{id}")
    public String detail(@PathVariable Integer id, Model model) {

        HoaDon hd = hdRepo.findById(id).orElse(null);
        if (hd == null) return "redirect:/admin/hoadon";

        List<HoaDonChiTiet> items = hdctRepo.findByHoaDon(hd);

        model.addAttribute("hd", hd);
        model.addAttribute("items", items);

        return "admin/hoadon/detail";
    }

    // ===========================
    // XÓA HÓA ĐƠN
    // ===========================
    @Transactional
    @GetMapping("/admin/hoadon/delete/{id}")
    public String delete(@PathVariable Integer id) {

        hdctRepo.deleteByHoaDonId(id);
        hdRepo.deleteById(id);

        return "redirect:/admin/hoadon";
    }

    // ===========================
    // XUẤT PDF HÓA ĐƠN
    // ===========================
    @GetMapping("/admin/hoadon/pdf/{id}")
    public void exportPdf(@PathVariable Integer id,
                          HttpServletResponse response) throws Exception {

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

        // FONT TIẾNG VIỆT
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

        // TITLE
        com.lowagie.text.Paragraph title =
                new com.lowagie.text.Paragraph("HÓA ĐƠN THANH TOÁN", titleFont);
        title.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        pdf.add(title);

        // THÔNG TIN HÓA ĐƠN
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

        // BẢNG CHI TIẾT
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

        // TỔNG TIỀN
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
    // HÀM PHỤ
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
