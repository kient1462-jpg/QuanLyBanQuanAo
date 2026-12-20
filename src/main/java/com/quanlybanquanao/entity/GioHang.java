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
public class GioHang extends ThucThe {
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;
}
