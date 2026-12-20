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
public class KichThuoc extends ThucThe {
    @NotBlank @Size(max = 10)
    private String tenKichThuoc;
    @Pattern(regexp = "AO|QUAN|VAY|KHOAC")
    private String loaiTrangPhuc = "AO";
    private int thuTu;
    @Min(50) @Max(250) private int chieuCaoTu;
    @Min(50) @Max(250) private int chieuCaoDen;
    @Min(10) @Max(250) private int canNangTu;
    @Min(10) @Max(250) private int canNangDen;
    private Integer vongNguc;
    private Integer vongEo;
    private Integer vongMong;
}
