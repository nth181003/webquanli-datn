package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.LichSuXuatKho;

public interface LichSuXuatKhoRepository extends JpaRepository<LichSuXuatKho, Integer> {
    List<LichSuXuatKho> findByNguyenLieuIdOrderByNgayXuatAsc(Integer nguyenLieuId);
    List<LichSuXuatKho> findAllByOrderByNgayXuatDesc();
}