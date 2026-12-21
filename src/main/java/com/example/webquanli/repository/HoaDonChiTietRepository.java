package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.webquanli.model.HoaDon;
import com.example.webquanli.model.HoaDonChiTiet;

import jakarta.transaction.Transactional;

public interface HoaDonChiTietRepository extends JpaRepository<HoaDonChiTiet, Integer> {

    // Lấy danh sách món theo hóa đơn
    List<HoaDonChiTiet> findByHoaDon(HoaDon hoaDon);

    // Xóa chi tiết hóa đơn theo ID hóa đơn (tránh lỗi FK)
    @Transactional
    @Modifying
    @Query("DELETE FROM HoaDonChiTiet c WHERE c.hoaDon.id = :id")
    void deleteByHoaDonId(@Param("id") Integer id);
}
