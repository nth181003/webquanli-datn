package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.MonAn;

public interface MonAnRepository extends JpaRepository<MonAn, Integer> {

    // Lọc món theo loại
    List<MonAn> findByLoai(String loai);
}
