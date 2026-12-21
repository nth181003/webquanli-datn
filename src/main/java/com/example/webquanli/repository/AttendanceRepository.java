package com.example.webquanli.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {

    List<Attendance> findByUserId(Integer userId);

    Attendance findByUserIdAndNgay(Integer userId, LocalDate ngay);
}
