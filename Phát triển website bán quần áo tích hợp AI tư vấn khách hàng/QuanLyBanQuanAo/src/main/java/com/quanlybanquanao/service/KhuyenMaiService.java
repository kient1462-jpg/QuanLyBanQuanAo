package com.quanlybanquanao.service;

import com.quanlybanquanao.dto.*;
import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.entity.Loai.*;
import com.quanlybanquanao.exception.*;
import com.quanlybanquanao.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class KhuyenMaiService {
    private final KhuyenMaiRepository repo;

    public KhuyenMai kiemTra(String ma, BigDecimal tienHang) {
        KhuyenMai k = repo.findByMaCodeIgnoreCase(ma.trim())
                .orElseThrow(() -> new NghiepVuException("Mã giảm giá không tồn tại"));
        LocalDateTime nay = LocalDateTime.now();
        if (!k.isHoatDong() || nay.isBefore(k.getNgayBatDau()) || nay.isAfter(k.getNgayKetThuc()))
            throw new NghiepVuException("Mã giảm giá đã hết hạn hoặc chưa áp dụng");
        if (k.getDaDung() >= k.getSoLuong()) throw new NghiepVuException("Mã giảm giá đã hết lượt");
        if (tienHang.compareTo(k.getDonToiThieu()) < 0)
            throw new NghiepVuException("Đơn hàng chưa đạt giá trị tối thiểu để dùng mã");
        return k;
    }

    public BigDecimal tinhGiam(KhuyenMai k, BigDecimal tienHang) {
        BigDecimal giam = "PHANTRAM".equals(k.getLoaiGiam())
                ? tienHang.multiply(k.getGiaTri()).divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN)
                : k.getGiaTri();
        if (k.getGiamToiDa() != null && k.getGiamToiDa().signum() > 0) giam = giam.min(k.getGiamToiDa());
        return giam.min(tienHang);
    }
}
