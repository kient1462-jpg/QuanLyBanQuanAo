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
public class DiaChi extends ThucThe {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;
    private String nguoiNhan;
    private String soDienThoai;
    private String diaChiChiTiet;
    private String phuongXa;
    private String tinhThanh;
    private boolean macDinh;

    public String getDayDu() { return diaChiChiTiet + ", " + phuongXa + ", " + tinhThanh; }
}
