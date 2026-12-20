package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class SanPhamDTO {
    private Integer id;
    @NotBlank(message = "Nhập tên sản phẩm") @Size(max = 200)
    private String tenSanPham;
    @Size(max = 2000)
    private String moTa;
    @NotNull(message = "Chọn danh mục") private Integer danhMucId;
    @NotNull(message = "Chọn thương hiệu") private Integer thuongHieuId;
    @Pattern(regexp = "NAM|NU|UNISEX") private String gioiTinh = "UNISEX";
    @Size(max = 100) private String phongCach;
    @Size(max = 200) private String hoanCanh;
    @Size(max = 100) private String chatLieu;
    @Pattern(regexp = "OM|VUA|RONG") private String formDang = "VUA";
    @NotNull(message = "Nhập giá bán") @Positive(message = "Giá bán phải lớn hơn 0")
    private BigDecimal giaBan;
    @Positive(message = "Giá khuyến mãi phải lớn hơn 0")
    private BigDecimal giaKhuyenMai;
    private boolean noiBat;
    private boolean hoatDong = true;
}
