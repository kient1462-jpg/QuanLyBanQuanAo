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
public class DoiTra extends ThucThe {
    @ManyToOne @JoinColumn(name = "MaDonHang")
    private DonHang donHang;
    @ManyToOne @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;
    private String loaiYeuCau;
    private String lyDo;
    @Enumerated(EnumType.STRING)
    private Loai.TrangThaiDoiTra trangThai = Loai.TrangThaiDoiTra.CHO_XU_LY;
    private String phanHoi;
    private LocalDateTime ngayTao = LocalDateTime.now();
}
