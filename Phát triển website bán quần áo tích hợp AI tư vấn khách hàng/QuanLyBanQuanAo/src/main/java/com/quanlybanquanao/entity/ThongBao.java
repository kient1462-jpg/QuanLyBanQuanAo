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
public class ThongBao extends ThucThe {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;
    private String tieuDe;
    private String noiDung;
    private String duongDan;
    private boolean daDoc;
    private LocalDateTime ngayTao = LocalDateTime.now();
}
