package com.example.webquanli.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dinh_luong_mon")
public class DinhLuongMon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "mon_an_id", nullable = false)
    private Integer monAnId;

    @Column(name = "nguyen_lieu_id", nullable = false)
    private Integer nguyenLieuId;

    @Column(name = "so_luong_can", nullable = false)
    private Double soLuongCan;

    // Getters & Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getMonAnId() { return monAnId; }
    public void setMonAnId(Integer monAnId) { this.monAnId = monAnId; }

    public Integer getNguyenLieuId() { return nguyenLieuId; }
    public void setNguyenLieuId(Integer nguyenLieuId) { this.nguyenLieuId = nguyenLieuId; }

    public Double getSoLuongCan() { return soLuongCan; }
    public void setSoLuongCan(Double soLuongCan) { this.soLuongCan = soLuongCan; }
}