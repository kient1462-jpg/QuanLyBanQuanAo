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
public class DonHang extends ThucThe {
    private String maDon;
    @ManyToOne @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;
    private String nguoiNhan;
    private String soDienThoai;
    private String email;
    private String diaChiGiao;
    private String ghiChu;
    private BigDecimal tongTienHang;
    private BigDecimal phiVanChuyen;
    private BigDecimal tienGiam = BigDecimal.ZERO;
    private BigDecimal tongThanhToan;
    @ManyToOne @JoinColumn(name = "MaKhuyenMai")
    private KhuyenMai khuyenMai;
    @Enumerated(EnumType.STRING)
    private Loai.TrangThaiDon trangThai = Loai.TrangThaiDon.CHO_XAC_NHAN;
    private LocalDateTime ngayDat = LocalDateTime.now();
    private LocalDateTime ngayCapNhat = LocalDateTime.now();

    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL)
    private List<ChiTietDonHang> chiTiet = new ArrayList<>();
    @OneToOne(mappedBy = "donHang", cascade = CascadeType.ALL)
    private ThanhToan thanhToan;
    @OneToOne(mappedBy = "donHang", cascade = CascadeType.ALL)
    private VanChuyen vanChuyen;
}
