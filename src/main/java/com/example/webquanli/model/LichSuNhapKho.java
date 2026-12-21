package com.example.webquanli.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "lich_su_nhap_kho")
public class LichSuNhapKho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nguyen_lieu_id", nullable = false)
    private Integer nguyenLieuId;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "so_luong_nhap", nullable = false)
    private Double soLuongNhap;

    @Column(name = "don_gia_nhap", nullable = false)
    private BigDecimal donGiaNhap;

    @Column(name = "nha_cung_cap")
    private String nhaCungCap;

    @Column(name = "ngay_nhap")
    private LocalDateTime ngayNhap = LocalDateTime.now();

    @Column(name = "ghi_chu")
    private String ghiChu;

    // Getters & Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getNguyenLieuId() { return nguyenLieuId; }
    public void setNguyenLieuId(Integer nguyenLieuId) { this.nguyenLieuId = nguyenLieuId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Double getSoLuongNhap() { return soLuongNhap; }
    public void setSoLuongNhap(Double soLuongNhap) { this.soLuongNhap = soLuongNhap; }

    public BigDecimal getDonGiaNhap() { return donGiaNhap; }
    public void setDonGiaNhap(BigDecimal donGiaNhap) { this.donGiaNhap = donGiaNhap; }

    public String getNhaCungCap() { return nhaCungCap; }
    public void setNhaCungCap(String nhaCungCap) { this.nhaCungCap = nhaCungCap; }

    public LocalDateTime getNgayNhap() { return ngayNhap; }
    public void setNgayNhap(LocalDateTime ngayNhap) { this.ngayNhap = ngayNhap; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}