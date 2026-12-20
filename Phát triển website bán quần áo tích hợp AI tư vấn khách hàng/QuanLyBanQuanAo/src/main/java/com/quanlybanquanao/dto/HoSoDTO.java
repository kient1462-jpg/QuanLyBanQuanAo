package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class HoSoDTO {
    @NotBlank(message = "Vui lòng nhập họ tên") @Size(max = 100)
    private String hoTen;
    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 số, bắt đầu bằng 0")
    private String soDienThoai;
    @Pattern(regexp = "NAM|NU|KHAC|")
    private String gioiTinh;
}
