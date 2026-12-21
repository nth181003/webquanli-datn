package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.DinhLuongMon;

public interface DinhLuongMonRepository extends JpaRepository<DinhLuongMon, Integer> {
    List<DinhLuongMon> findByMonAnId(Integer monAnId);
}