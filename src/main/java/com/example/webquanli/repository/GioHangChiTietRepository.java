package com.example.webquanli.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.GioHang;
import com.example.webquanli.model.GioHangChiTiet;
import com.example.webquanli.model.MonAn;

public interface GioHangChiTietRepository extends JpaRepository<GioHangChiTiet, Integer> {

    Optional<GioHangChiTiet> findByGioHangAndMonAn(GioHang gioHang, MonAn monAn);

    List<GioHangChiTiet> findByGioHang(GioHang gioHang);
}
