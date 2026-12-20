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
public class VanChuyen extends ThucThe {
    @OneToOne @JoinColumn(name = "MaDonHang")
    private DonHang donHang;
    private String donViVanChuyen;
    private String maVanDon;
    private String trangThai = "CHO_LAY_HANG";
    private LocalDateTime ngayGui;
    private LocalDateTime ngayGiaoDuKien;
    private LocalDateTime ngayGiaoThucTe;
}
