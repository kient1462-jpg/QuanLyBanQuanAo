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
public class NguoiDung extends ThucThe {
    @ManyToOne @JoinColumn(name = "MaVaiTro")
    private VaiTro vaiTro;
    private String hoTen;
    private String email;
    private String soDienThoai;
    private String matKhau;
    private String gioiTinh;
    private boolean hoatDong = true;
    private boolean xemBaoCao;
    private boolean quanLyKhachHang;

    @Column(length = 64)
    private String maDatLai;
    private LocalDateTime hanDatLai;
    @Column(updatable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();
}
