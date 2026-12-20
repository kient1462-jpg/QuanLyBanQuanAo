package com.quanlybanquanao.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Getter @Setter
public class ChiTietDonHang extends ThucThe {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaDonHang")
    private DonHang donHang;
    @ManyToOne @JoinColumn(name = "MaBienThe")
    private BienTheSanPham bienThe;
    private String tenSanPham;
    private String tenKichThuoc;
    private String tenMau;
    private BigDecimal donGia;
    private int soLuong;
    private BigDecimal thanhTien;
}
