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
public class TinNhanChat extends ThucThe {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaPhienTroChuyen")
    private PhienTroChuyen phien;
    @Enumerated(EnumType.STRING)
    private Loai.NguoiGui nguoiGui;
    @Column(length = 8000)
    private String noiDung;

    private String danhSachSanPham;
    private LocalDateTime ngayGui = LocalDateTime.now();
}
