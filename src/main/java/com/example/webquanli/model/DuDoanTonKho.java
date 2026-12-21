package com.example.webquanli.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "du_doan_ton_kho")
public class DuDoanTonKho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nguyen_lieu_id", nullable = false)
    private Integer nguyenLieuId;

    @Column(name = "ngay_du_doan", nullable = false)
    private LocalDate ngayDuDoan = LocalDate.now();

    @Column(name = "nhu_cau_du_doan", nullable = false)
    private Double nhuCauDuDoan;

    @Column(name = "de_xuat_nhap", nullable = false)
    private Double deXuatNhap;

    @Column(name = "trang_thai_canh_bao", nullable = false)
    private String trangThaiCanhBao; // AN_TOAN, SAP_HET, CAN_NHAP_GAP

    @Column(name = "do_tin_cay")
    private Double doTinCay = 0.88;

    // Getters & Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getNguyenLieuId() { return nguyenLieuId; }
    public void setNguyenLieuId(Integer nguyenLieuId) { this.nguyenLieuId = nguyenLieuId; }

    public LocalDate getNgayDuDoan() { return ngayDuDoan; }
    public void setNgayDuDoan(LocalDate ngayDuDoan) { this.ngayDuDoan = ngayDuDoan; }

    public Double getNhuCauDuDoan() { return nhuCauDuDoan; }
    public void setNhuCauDuDoan(Double nhuCauDuDoan) { this.nhuCauDuDoan = nhuCauDuDoan; }

    public Double getDeXuatNhap() { return deXuatNhap; }
    public void setDeXuatNhap(Double deXuatNhap) { this.deXuatNhap = deXuatNhap; }

    public String getTrangThaiCanhBao() { return trangThaiCanhBao; }
    public void setTrangThaiCanhBao(String trangThaiCanhBao) { this.trangThaiCanhBao = trangThaiCanhBao; }

    public Double getDoTinCay() { return doTinCay; }
    public void setDoTinCay(Double doTinCay) { this.doTinCay = doTinCay; }
}