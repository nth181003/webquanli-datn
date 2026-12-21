package com.example.webquanli.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "nguyen_lieu")
public class NguyenLieu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ten_nguyen_lieu", nullable = false)
    private String tenNguyenLieu;

    @Column(name = "don_vi_tinh", nullable = false)
    private String donViTinh;

    @Column(name = "so_luong_ton", nullable = false)
    private Double soLuongTon = 0.0;

    @Column(name = "muc_ton_toi_thieu", nullable = false)
    private Double mucTonToiThieu = 5.0;

    @Column(name = "don_gia_nhap")
    private BigDecimal donGiaNhap = BigDecimal.ZERO;

    // Getters & Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTenNguyenLieu() { return tenNguyenLieu; }
    public void setTenNguyenLieu(String tenNguyenLieu) { this.tenNguyenLieu = tenNguyenLieu; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public Double getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(Double soLuongTon) { this.soLuongTon = soLuongTon; }

    public Double getMucTonToiThieu() { return mucTonToiThieu; }
    public void setMucTonToiThieu(Double mucTonToiThieu) { this.mucTonToiThieu = mucTonToiThieu; }

    public BigDecimal getDonGiaNhap() { return donGiaNhap; }
    public void setDonGiaNhap(BigDecimal donGiaNhap) { this.donGiaNhap = donGiaNhap; }
}