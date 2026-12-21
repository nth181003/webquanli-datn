package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.DuDoanTonKho;

public interface DuDoanTonKhoRepository extends JpaRepository<DuDoanTonKho, Integer> {
    List<DuDoanTonKho> findAllByOrderByNgayDuDoanDescIdDesc();
}