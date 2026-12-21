package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.LichSuNhapKho;

public interface LichSuNhapKhoRepository extends JpaRepository<LichSuNhapKho, Integer> {
    List<LichSuNhapKho> findAllByOrderByNgayNhapDesc();
}