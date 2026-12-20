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
public class DuLieuTriThuc extends ThucThe {
    @Pattern(regexp = "FAQ|CHINH_SACH|TU_VAN")
    private String loaiDuLieu = "FAQ";
    @NotBlank @Size(max = 200)
    private String tieuDe;
    @NotBlank @Size(max = 4000) @Column(length = 4000)
    private String noiDung;
    @NotBlank @Size(max = 500)
    private String tuKhoa;
    private boolean hoatDong = true;
    private LocalDateTime ngayCapNhat = LocalDateTime.now();
}
