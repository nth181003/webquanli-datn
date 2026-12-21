package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.GioHang;
import com.example.webquanli.model.User;

public interface GioHangRepository extends JpaRepository<GioHang, Integer> {

    // return nhiều giỏ hàng
    List<GioHang> findByUserAndStatus(User user, String status);

}
