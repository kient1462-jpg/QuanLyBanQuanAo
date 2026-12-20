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
public class ChiTietGioHang extends ThucThe {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaGioHang")
    private GioHang gioHang;
    @ManyToOne @JoinColumn(name = "MaBienThe")
    private BienTheSanPham bienThe;
    private int soLuong;

    public BigDecimal getThanhTien() {
        return bienThe.getSanPham().getGiaThucTe().multiply(BigDecimal.valueOf(soLuong));
    }
}
