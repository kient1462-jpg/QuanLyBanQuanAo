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
public class KhuyenMai extends ThucThe {
    @NotBlank @Size(max = 30) @Pattern(regexp = "[A-Za-z0-9]+", message = "Mã chỉ gồm chữ và số")
    private String maCode;
    @Size(max = 300)
    private String moTa;
    @Pattern(regexp = "PHANTRAM|SOTIEN")
    private String loaiGiam = "PHANTRAM";
    @NotNull @Positive private BigDecimal giaTri;
    @PositiveOrZero private BigDecimal giamToiDa;
    @NotNull @PositiveOrZero private BigDecimal donToiThieu = BigDecimal.ZERO;
    @Min(0) private int soLuong;
    @Column(updatable = false)
    private int daDung;
    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) private LocalDateTime ngayBatDau;
    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) private LocalDateTime ngayKetThuc;
    private boolean hoatDong = true;
}
