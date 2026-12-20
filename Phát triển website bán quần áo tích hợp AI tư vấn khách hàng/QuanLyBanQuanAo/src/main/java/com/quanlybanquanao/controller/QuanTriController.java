package com.quanlybanquanao.controller;

import com.quanlybanquanao.config.TaiKhoan;
import com.quanlybanquanao.dto.*;
import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.entity.Loai.*;
import com.quanlybanquanao.exception.*;
import com.quanlybanquanao.repository.*;
import com.quanlybanquanao.service.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;

@Controller @RequiredArgsConstructor @RequestMapping("/quantri")
public class QuanTriController {
    private final BaoCaoService baoCaoService;
    private final NguoiDungRepository repo;
    private final NguoiDungService service;

    @GetMapping
    public String dashboard(@RequestParam(required = false) String nhom, @RequestParam(required = false) String tuNgay,
                            @RequestParam(required = false) String denNgay, Model m) {
        BaoCaoService.BaoCao bc;
        try {
            bc = baoCaoService.lapBaoCao(nhom, tuNgay, denNgay);
        } catch (NghiepVuException e) {
            m.addAttribute("loi", e.getMessage());
            bc = baoCaoService.lapBaoCao(null, null, null);
        }
        m.addAttribute("bc", bc);
        return "quantri/dashboard";
    }

    @GetMapping("/taikhoan")
    public String taiKhoan(@RequestParam(defaultValue = "tatca") String loai, Model m) {
        List<String> vt = switch (loai) {
            case "nhanvien" -> List.of("NHANVIEN");
            case "khachhang" -> List.of("KHACHHANG");
            default -> List.of("ADMIN", "NHANVIEN", "KHACHHANG");
        };
        m.addAttribute("ds", repo.findByVaiTro_MaVaiTroInOrderByIdDesc(vt));
        m.addAttribute("loai", loai);
        return "quantri/taikhoan";
    }

    @PostMapping("/taikhoan")
    public String tao(@RequestParam String hoTen, @RequestParam String email, @RequestParam String soDienThoai,
                      @RequestParam String matKhau, @RequestParam String vaiTro, RedirectAttributes ra) {
        service.tao(hoTen, email, soDienThoai, matKhau, vaiTro);
        ra.addFlashAttribute("thanhCong", "Đã tạo tài khoản.");
        return "redirect:/quantri/taikhoan";
    }

    @PostMapping("/taikhoan/{id}")
    public String capNhat(@PathVariable Integer id, @RequestParam String vaiTro,
                          @RequestParam(defaultValue = "false") boolean hoatDong,
                          @RequestParam(defaultValue = "false") boolean quanLyKhachHang,
                          @RequestParam(defaultValue = "") String matKhauMoi,
                          @AuthenticationPrincipal TaiKhoan tk, RedirectAttributes ra) {
        service.quanTriCapNhat(tk.getId(), id, vaiTro, hoatDong, quanLyKhachHang, matKhauMoi);
        ra.addFlashAttribute("thanhCong", "Đã cập nhật tài khoản.");
        return "redirect:/quantri/taikhoan";
    }
}
