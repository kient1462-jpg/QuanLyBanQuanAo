package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BoLocDTO {
    private String tuKhoa;
    private Integer danhMuc;
    private Long giaTu;
    private Long giaDen;
    private Integer mau;
    private String kichThuoc;
    private String gioiTinh;
    private String sapXep = "moi";
}
