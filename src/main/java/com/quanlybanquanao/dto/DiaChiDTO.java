package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DiaChiDTO {
    private Integer id;
    @NotBlank(message = "Nhập tên người nhận") @Size(max = 100)
    private String nguoiNhan;
    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 số, bắt đầu bằng 0")
    private String soDienThoai;
    @NotBlank(message = "Nhập số nhà, tên đường") @Size(max = 255)
    private String diaChiChiTiet;
    @NotBlank(message = "Nhập phường/xã") @Size(max = 100)
    private String phuongXa;
    @NotBlank(message = "Nhập tỉnh/thành phố") @Size(max = 100)
    private String tinhThanh;
    private boolean macDinh;
}
