package com.example.webquanli.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.ShiftAssignment;

public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, Integer> {

    // lấy nhiều bản ghi
    List<ShiftAssignment> findByUserIdAndNgay(Integer userId, LocalDate ngay);

    // chỉ lấy 1 bản ghi duy nhất
    ShiftAssignment findFirstByUserIdAndNgay(Integer userId, LocalDate ngay);
}
