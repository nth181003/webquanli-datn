package com.example.webquanli.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.webquanli.model.DuDoanTonKho;
import com.example.webquanli.model.LichSuXuatKho;
import com.example.webquanli.model.NguyenLieu;
import com.example.webquanli.repository.DuDoanTonKhoRepository;
import com.example.webquanli.repository.LichSuXuatKhoRepository;
import com.example.webquanli.repository.NguyenLieuRepository;

import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.DoubleVector;
import smile.regression.RandomForest;

@Service
public class RandomForestService {

    @Autowired
    private NguyenLieuRepository nguyenLieuRepository;

    @Autowired
    private LichSuXuatKhoRepository lichSuXuatKhoRepository;

    @Autowired
    private DuDoanTonKhoRepository duDoanTonKhoRepository;

    public List<DuDoanTonKho> chayDuDoanTatCaNguyenLieu() {
        List<NguyenLieu> danhSachNguyenLieu = nguyenLieuRepository.findAll();
        List<DuDoanTonKho> ketQuaList = new ArrayList<>();

        LocalDate homNay = LocalDate.now();
        List<DuDoanTonKho> duDoanCu = duDoanTonKhoRepository.findAll().stream()
                .filter(d -> homNay.equals(d.getNgayDuDoan()))
                .collect(Collectors.toList());
        duDoanTonKhoRepository.deleteAll(duDoanCu);

        for (NguyenLieu nl : danhSachNguyenLieu) {
            DuDoanTonKho duDoan = duDoanChoMotNguyenLieu(nl);
            ketQuaList.add(duDoanTonKhoRepository.save(duDoan));
        }
        return ketQuaList;
    }

    private DuDoanTonKho duDoanChoMotNguyenLieu(NguyenLieu nl) {
        List<LichSuXuatKho> lichSu = lichSuXuatKhoRepository.findByNguyenLieuIdOrderByNgayXuatAsc(nl.getId());

        Map<LocalDate, Double> xuatTheoNgay = new TreeMap<>();
        for (LichSuXuatKho ls : lichSu) {
            xuatTheoNgay.merge(ls.getNgayXuat(), ls.getSoLuongXuat(), Double::sum);
        }

        List<LocalDate> danhSachNgay = new ArrayList<>(xuatTheoNgay.keySet());
        List<Double> luongXuat = new ArrayList<>(xuatTheoNgay.values());

        double nhuCauDuDoanNgayMai;
        double doTinCay;

        if (danhSachNgay.size() >= 7) {
            int n = danhSachNgay.size() - 3;
            double[] thuTrongTuan = new double[n];
            double[] laCuoiTuan = new double[n];
            double[] tb3NgayTruoc = new double[n];
            double[] ngayHomTruoc = new double[n];
            double[] target = new double[n];

            for (int i = 3; i < danhSachNgay.size(); i++) {
                int idx = i - 3;
                LocalDate ngay = danhSachNgay.get(i);
                int dayOfWeek = ngay.getDayOfWeek().getValue();

                thuTrongTuan[idx] = dayOfWeek;
                laCuoiTuan[idx] = (dayOfWeek == 6 || dayOfWeek == 7) ? 1.0 : 0.0;
                tb3NgayTruoc[idx] = (luongXuat.get(i - 1) + luongXuat.get(i - 2) + luongXuat.get(i - 3)) / 3.0;
                ngayHomTruoc[idx] = luongXuat.get(i - 1);
                target[idx] = luongXuat.get(i);
            }

            DataFrame trainDf = DataFrame.of(
                    DoubleVector.of("thu", thuTrongTuan),
                    DoubleVector.of("cuoiTuan", laCuoiTuan),
                    DoubleVector.of("tb3Ngay", tb3NgayTruoc),
                    DoubleVector.of("homTruoc", ngayHomTruoc),
                    DoubleVector.of("nhuCau", target)
            );

            RandomForest rf = RandomForest.fit(Formula.lhs("nhuCau"), trainDf);

            LocalDate ngayMai = LocalDate.now().plusDays(1);
            int dowMai = ngayMai.getDayOfWeek().getValue();
            int size = luongXuat.size();
            double tb3GanNhat = (luongXuat.get(size - 1) + luongXuat.get(size - 2) + luongXuat.get(size - 3)) / 3.0;

            DataFrame predictDf = DataFrame.of(
                    DoubleVector.of("thu", new double[]{dowMai}),
                    DoubleVector.of("cuoiTuan", new double[]{(dowMai == 6 || dowMai == 7) ? 1.0 : 0.0}),
                    DoubleVector.of("tb3Ngay", new double[]{tb3GanNhat}),
                    DoubleVector.of("homTruoc", new double[]{luongXuat.get(size - 1)})
            );

            double[] ketQuaDuDoan = rf.predict(predictDf);
            nhuCauDuDoanNgayMai = Math.round(ketQuaDuDoan[0] * 10.0) / 10.0;

            // Tính độ tin cậy từ sai số RMSE (Out-Of-Bag) của Smile 2.6.0
            double rmse = rf.metrics().rmse;
            double tbTieuThu = Arrays.stream(target).average().orElse(1.0);
            double tyLeChinhXac = Double.isNaN(rmse) || tbTieuThu == 0 ? 0.86 : (1.0 - (rmse / (tbTieuThu * 2.0)));
            doTinCay = Math.max(0.75, Math.min(0.96, Math.round(tyLeChinhXac * 100.0) / 100.0));
        } else {
            nhuCauDuDoanNgayMai = luongXuat.isEmpty() ? nl.getMucTonToiThieu()
                    : Math.round(luongXuat.stream().mapToDouble(Double::doubleValue).average().orElse(5.0) * 10.0) / 10.0;
            doTinCay = 0.72;
        }

        double mucCanCo = nhuCauDuDoanNgayMai + nl.getMucTonToiThieu();
        double deXuatNhap = Math.max(0.0, Math.round((mucCanCo - nl.getSoLuongTon()) * 10.0) / 10.0);

        String trangThai;
        if (nl.getSoLuongTon() < nhuCauDuDoanNgayMai) {
            trangThai = "CAN_NHAP_GAP";
        } else if (nl.getSoLuongTon() < mucCanCo) {
            trangThai = "SAP_HET";
        } else {
            trangThai = "AN_TOAN";
        }

        DuDoanTonKho kq = new DuDoanTonKho();
        kq.setNguyenLieuId(nl.getId());
        kq.setNgayDuDoan(LocalDate.now());
        kq.setNhuCauDuDoan(nhuCauDuDoanNgayMai);
        kq.setDeXuatNhap(deXuatNhap);
        kq.setTrangThaiCanhBao(trangThai);
        kq.setDoTinCay(doTinCay);
        return kq;
    }
}