package com.example.webquanli.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.webquanli.model.HoaDon;

public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {

    @Query("SELECT h FROM HoaDon h " +
           "WHERE h.ngayTao BETWEEN :from AND :to")
    List<HoaDon> findByNgayTaoBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}
