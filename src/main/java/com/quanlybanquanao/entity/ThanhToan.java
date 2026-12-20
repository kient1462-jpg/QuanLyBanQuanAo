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
public class ThanhToan extends ThucThe {
    @OneToOne @JoinColumn(name = "MaDonHang")
    private DonHang donHang;
    @Enumerated(EnumType.STRING)
    private Loai.PhuongThucTT phuongThuc;
    @Enumerated(EnumType.STRING)
    private Loai.TrangThaiTT trangThai = Loai.TrangThaiTT.CHUA_THANH_TOAN;
    private BigDecimal soTien;
    private String maGiaoDich;

    private String anhChungTu;
    private LocalDateTime ngayThanhToan;
}
