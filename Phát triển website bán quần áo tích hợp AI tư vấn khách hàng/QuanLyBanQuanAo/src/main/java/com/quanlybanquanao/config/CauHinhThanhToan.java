package com.quanlybanquanao.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("cauHinhThanhToan") @Getter
public class CauHinhThanhToan {
    @Value("${app.thanh-toan.qr}") private String qr;
    @Value("${app.thanh-toan.ngan-hang}") private String nganHang;
    @Value("${app.thanh-toan.so-tai-khoan}") private String soTaiKhoan;
    @Value("${app.thanh-toan.chu-tai-khoan}") private String chuTaiKhoan;
}
