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
public class DanhGia extends ThucThe {
    @ManyToOne @JoinColumn(name = "MaSanPham")
    private SanPham sanPham;
    @ManyToOne @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;
    private int soSao;
    private String noiDung;
    private boolean hienThi = true;
    private LocalDateTime ngayTao = LocalDateTime.now();
}
