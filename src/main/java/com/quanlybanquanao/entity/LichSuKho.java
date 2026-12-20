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
public class LichSuKho extends ThucThe {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaBienThe")
    private BienTheSanPham bienThe;
    private String loaiGiaoDich;
    private int soLuongThayDoi;
    private int tonSauThayDoi;
    private String ghiChu;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaNguoiThucHien")
    private NguoiDung nguoiThucHien;
    private LocalDateTime ngayTao = LocalDateTime.now();
}
