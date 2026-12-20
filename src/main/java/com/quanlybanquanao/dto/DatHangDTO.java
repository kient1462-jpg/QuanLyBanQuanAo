package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DatHangDTO {
    @NotBlank(message = "Nhập tên người nhận") @Size(max = 100)
    private String nguoiNhan;
    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 số, bắt đầu bằng 0")
    private String soDienThoai;
    @Email(message = "Email không hợp lệ") @Size(max = 150)
    private String email;
    @NotBlank(message = "Nhập địa chỉ giao hàng") @Size(max = 500)
    private String diaChiGiao;
    @Size(max = 500)
    private String ghiChu;
    @Size(max = 30)
    private String maGiamGia;
    @NotNull(message = "Chọn phương thức thanh toán") @Pattern(regexp = "COD|CHUYEN_KHOAN")
    private String phuongThuc = "COD";

    private Integer bienTheId;
    private Integer soLuong;
}
