package com.quanlybanquanao.dto;

import com.quanlybanquanao.entity.SanPham;
import java.math.BigDecimal;

public record TheSanPham(Integer id, String ten, BigDecimal gia, BigDecimal giaGoc, String anh, String duongDan) {
    public static TheSanPham tu(SanPham s) {
        return new TheSanPham(s.getId(), s.getTenSanPham(), s.getGiaThucTe(), s.getGiaBan(),
                s.getAnhChinh(), "/sanpham/" + s.getId());
    }
}
