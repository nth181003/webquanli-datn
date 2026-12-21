package com.example.webquanli.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "lich_su_xuat_kho")
public class LichSuXuatKho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nguyen_lieu_id", nullable = false)
    private Integer nguyenLieuId;

    @Column(name = "so_luong_xuat", nullable = false)
    private Double soLuongXuat;

    @Column(name = "loai_xuat", nullable = false)
    private String loaiXuat; // "BAN_HANG" hoặc "XUAT_HUY"

    @Column(name = "ngay_xuat", nullable = false)
    private LocalDate ngayXuat = LocalDate.now();

    @Column(name = "hoa_don_id")
    private Integer hoaDonId;

    // Getters & Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getNguyenLieuId() { return nguyenLieuId; }
    public void setNguyenLieuId(Integer nguyenLieuId) { this.nguyenLieuId = nguyenLieuId; }

    public Double getSoLuongXuat() { return soLuongXuat; }
    public void setSoLuongXuat(Double soLuongXuat) { this.soLuongXuat = soLuongXuat; }

    public String getLoaiXuat() { return loaiXuat; }
    public void setLoaiXuat(String loaiXuat) { this.loaiXuat = loaiXuat; }

    public LocalDate getNgayXuat() { return ngayXuat; }
    public void setNgayXuat(LocalDate ngayXuat) { this.ngayXuat = ngayXuat; }

    public Integer getHoaDonId() { return hoaDonId; }
    public void setHoaDonId(Integer hoaDonId) { this.hoaDonId = hoaDonId; }
}