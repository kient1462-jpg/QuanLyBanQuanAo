package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DoiMatKhauDTO {
    @NotBlank(message = "Nhập mật khẩu hiện tại")
    private String matKhauCu;
    @NotNull @Size(min = 8, max = 60, message = "Mật khẩu mới từ 8 đến 60 ký tự")
    private String matKhauMoi;
    private String nhapLai;
}
