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
public class SanPham extends ThucThe {
    @ManyToOne @JoinColumn(name = "MaDanhMuc")
    private DanhMuc danhMuc;
    @ManyToOne @JoinColumn(name = "MaThuongHieu")
    private ThuongHieu thuongHieu;
    private String tenSanPham;
    private String moTa;
    private String gioiTinh;
    private String phongCach;
    private String hoanCanh;
    private String chatLieu;
    private String formDang = "VUA";
    private BigDecimal giaBan;
    private BigDecimal giaKhuyenMai;
    private boolean noiBat;
    @Column(updatable = false)
    private int daBan;
    private boolean hoatDong = true;
    @Column(updatable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();

    @OneToMany(mappedBy = "sanPham") @OrderBy("thuTu, id")
    private List<HinhAnhSanPham> hinhAnh = new ArrayList<>();
    @OneToMany(mappedBy = "sanPham")
    private List<BienTheSanPham> bienThe = new ArrayList<>();

    public BigDecimal getGiaThucTe() { return giaKhuyenMai != null ? giaKhuyenMai : giaBan; }

    public String getAnhChinh() {
        return hinhAnh.stream().filter(HinhAnhSanPham::isLaAnhChinh).findFirst()
                .or(() -> hinhAnh.stream().findFirst())
                .map(HinhAnhSanPham::getDuongDan).orElse("/images/khong-co-anh.svg");
    }
}
