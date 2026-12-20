package com.quanlybanquanao.config;

import com.quanlybanquanao.entity.DanhMuc;
import com.quanlybanquanao.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice(basePackages = "com.quanlybanquanao.controller") @RequiredArgsConstructor
public class ThuocTinhChung {
    private final DanhMucRepository danhMucRepo;
    private final ThongBaoRepository thongBaoRepo;
    private final ChiTietGioHangRepository gioRepo;

    @ModelAttribute
    public void them(Model m, @AuthenticationPrincipal TaiKhoan tk, HttpServletRequest req) {
        if (req.getRequestURI().startsWith(req.getContextPath() + "/api/")) return;
        m.addAttribute("menuDanhMuc", danhMucRepo.findByHoatDongTrueOrderById());
        m.addAttribute("duongDanHienTai", req.getRequestURI());
        if (tk != null) {
            m.addAttribute("soThongBao", thongBaoRepo.countByNguoiDung_IdAndDaDocFalse(tk.getId()));
            m.addAttribute("soTrongGio", gioRepo.findByGioHang_NguoiDung_IdOrderById(tk.getId()).size());
        }
    }
}
