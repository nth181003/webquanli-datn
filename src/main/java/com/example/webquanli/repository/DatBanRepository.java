package com.example.webquanli.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.webquanli.model.DatBan;

public interface DatBanRepository extends JpaRepository<DatBan, Integer> {

    List<DatBan> findByUserId(Integer userId);

    List<DatBan> findByNgayDat(LocalDate ngayDat);

    // Đếm các đơn đặt bàn trong cùng ngày có khung giờ giao nhau với [minStart, endTime]
    @Query("SELECT d FROM DatBan d " +
           "WHERE d.ngayDat = :ngayDat " +
           "AND d.trangThai <> 'DA_HUY' " +
           "AND d.trangThai <> 'HOAN_THANH' " +
           "AND d.gioDat > :minStart " +
           "AND d.gioDat < :endTime")
    List<DatBan> findConflictingBookings(
            @Param("ngayDat") LocalDate ngayDat,
            @Param("minStart") LocalTime minStart,
            @Param("endTime") LocalTime endTime
    );

    // Lấy danh sách số bàn đang được sử dụng trong khung giờ giao nhau
    @Query("SELECT d.soBan FROM DatBan d " +
           "WHERE d.ngayDat = :ngayDat " +
           "AND d.trangThai <> 'DA_HUY' " +
           "AND d.trangThai <> 'HOAN_THANH' " +
           "AND d.soBan IS NOT NULL " +
           "AND d.gioDat > :minStart " +
           "AND d.gioDat < :endTime")
    List<Integer> findBookedTableNumbers(
            @Param("ngayDat") LocalDate ngayDat,
            @Param("minStart") LocalTime minStart,
            @Param("endTime") LocalTime endTime
    );
}