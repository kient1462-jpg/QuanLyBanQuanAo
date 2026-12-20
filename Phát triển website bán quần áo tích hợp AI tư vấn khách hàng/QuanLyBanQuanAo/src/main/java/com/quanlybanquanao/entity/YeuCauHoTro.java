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
public class YeuCauHoTro extends ThucThe {
    @ManyToOne @JoinColumn(name = "MaPhienTroChuyen")
    private PhienTroChuyen phien;
    @ManyToOne @JoinColumn(name = "MaNhanVien")
    private NguoiDung nhanVien;
    @Column(length = 2000)
    private String tomTat;
    private String mucDoUuTien = "THUONG";
    @Enumerated(EnumType.STRING)
    private Loai.TrangThaiHoTro trangThai = Loai.TrangThaiHoTro.MOI;
    private LocalDateTime ngayTao = LocalDateTime.now();
    private LocalDateTime ngayCapNhat = LocalDateTime.now();
}
