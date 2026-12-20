package com.quanlybanquanao.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public final class ChatDTO {
    private ChatDTO() {}
    public record GuiTin(@NotBlank @Size(max = 1000) String noiDung, Integer sanPhamId) {}
    public record YeuCauSize(@NotNull @Min(100) @Max(220) Integer chieuCao, @NotNull @Min(25) @Max(200) Integer canNang,
                             @Min(50) @Max(200) Integer vongNguc, @Min(40) @Max(200) Integer vongEo,
                             @Min(50) @Max(200) Integer vongMong,
                             @Pattern(regexp = "OM|VUA|RONG") String kieuMac,
                             @Pattern(regexp = "AO|QUAN|VAY|KHOAC") String loai, Integer sanPhamId) {}
    public record TinNhan(Integer id, String nguoiGui, String noiDung, String gio, List<TheSanPham> sanPham) {}
    public record HoiThoai(String maPhien, String trangThai, List<TinNhan> tinNhan) {}
}
