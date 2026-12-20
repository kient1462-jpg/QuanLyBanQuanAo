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
public class DanhMuc extends ThucThe {
    @NotBlank @Size(max = 100)
    private String tenDanhMuc;
    @Size(max = 500)
    private String moTa;
    @Pattern(regexp = "AO|QUAN|VAY|KHOAC")
    private String loaiTrangPhuc = "AO";
    private boolean hoatDong = true;
}
