package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DangKyDTO {
    @NotBlank(message = "Vui lòng nhập họ tên") @Size(max = 100)
    private String hoTen;
    @NotBlank(message = "Vui lòng nhập email") @Email(message = "Email không hợp lệ") @Size(max = 150)
    private String email;
    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 số, bắt đầu bằng 0")
    private String soDienThoai;
    @Size(min = 8, max = 60, message = "Mật khẩu từ 8 đến 60 ký tự") @NotNull
    private String matKhau;
    private String nhapLaiMatKhau;
}
