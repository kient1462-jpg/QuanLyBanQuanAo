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
public class BienTheSanPham extends ThucThe {
    @ManyToOne @JoinColumn(name = "MaSanPham")
    private SanPham sanPham;
    @ManyToOne @JoinColumn(name = "MaKichThuoc")
    private KichThuoc kichThuoc;
    @ManyToOne @JoinColumn(name = "MaMauSac")
    private MauSac mauSac;
    private String maSKU;

    @Column(updatable = false)
    private int soLuongTon;
    private boolean hoatDong = true;
}
