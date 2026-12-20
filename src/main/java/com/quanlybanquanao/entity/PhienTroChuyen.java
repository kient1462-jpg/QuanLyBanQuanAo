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
public class PhienTroChuyen extends ThucThe {
    private String maPhien;
    @ManyToOne @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;
    @Enumerated(EnumType.STRING)
    private Loai.TrangThaiPhien trangThai = Loai.TrangThaiPhien.AI;
    private LocalDateTime ngayTao = LocalDateTime.now();
    private LocalDateTime ngayCapNhat = LocalDateTime.now();
}
