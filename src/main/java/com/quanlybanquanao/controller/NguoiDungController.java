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

@Controller @RequiredArgsConstructor
public class NguoiDungController {
    private final NguoiDungService service;
    private final ThongBaoRepository thongBaoRepo;

    @GetMapping("/dangky")
    public String formDangKy(Model m) { m.addAttribute("dangKy", new DangKyDTO()); return "dangky"; }

    @PostMapping("/dangky")
    public String dangKy(@Valid @ModelAttribute("dangKy") DangKyDTO d, BindingResult br, Model m, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                service.dangKy(d);
                ra.addFlashAttribute("thanhCong", "Đăng ký thành công, mời bạn đăng nhập.");
                return "redirect:/dangnhap";
            } catch (NghiepVuException e) { m.addAttribute("loi", e.getMessage()); }
        }
        return "dangky";
    }

    @GetMapping("/taikhoan")
    public String taiKhoan(@AuthenticationPrincipal TaiKhoan tk, @RequestParam(required = false) Integer suaDiaChi, Model m) {
        NguoiDung n = service.lay(tk.getId());
        DiaChiDTO dc = new DiaChiDTO();
        if (suaDiaChi != null) {
            DiaChi x = service.layDiaChi(tk.getId(), suaDiaChi);
            dc.setId(x.getId()); dc.setNguoiNhan(x.getNguoiNhan()); dc.setSoDienThoai(x.getSoDienThoai());
            dc.setDiaChiChiTiet(x.getDiaChiChiTiet()); dc.setPhuongXa(x.getPhuongXa()); dc.setTinhThanh(x.getTinhThanh());
            dc.setMacDinh(x.isMacDinh());
        }
        m.addAttribute("nd", n);
        m.addAttribute("dsDiaChi", service.diaChi(tk.getId()));
        m.addAttribute("dc", dc);
        return "khachhang/taikhoan";
    }

    @PostMapping("/taikhoan/hoso")
    public String hoSo(@AuthenticationPrincipal TaiKhoan tk, @Valid HoSoDTO d, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);
        service.capNhatHoSo(tk.getId(), d);
        ra.addFlashAttribute("thanhCong", "Đã cập nhật thông tin.");
        return "redirect:/taikhoan";
    }

    @PostMapping("/taikhoan/matkhau")
    public String matKhau(@AuthenticationPrincipal TaiKhoan tk, @Valid DoiMatKhauDTO d, BindingResult br,
                          HttpServletRequest req) throws jakarta.servlet.ServletException {
        kiemTra(br);
        service.doiMatKhau(tk.getId(), d);
        req.logout();
        return "redirect:/dangnhap?doimatkhau";
    }

    @PostMapping("/taikhoan/diachi")
    public String diaChi(@AuthenticationPrincipal TaiKhoan tk, @Valid DiaChiDTO d, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);
        service.luuDiaChi(tk.getId(), d);
        ra.addFlashAttribute("thanhCong", "Đã lưu địa chỉ.");
        return "redirect:/taikhoan";
    }

    @PostMapping("/taikhoan/diachi/{id}/xoa")
    public String xoaDiaChi(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id, RedirectAttributes ra) {
        service.xoaDiaChi(tk.getId(), id);
        ra.addFlashAttribute("thanhCong", "Đã xóa địa chỉ.");
        return "redirect:/taikhoan";
    }

    @GetMapping("/thongbao")
    public String thongBao(@AuthenticationPrincipal TaiKhoan tk, Model m) {
        m.addAttribute("ds", thongBaoRepo.findTop50ByNguoiDung_IdOrderByIdDesc(tk.getId()));
        return "khachhang/thongbao";
    }

    @PostMapping("/thongbao/doc") @Transactional
    public String daDoc(@AuthenticationPrincipal TaiKhoan tk) {
        thongBaoRepo.docTatCa(tk.getId());
        return "redirect:/thongbao";
    }

    private void kiemTra(BindingResult br) {
        if (br.hasErrors()) throw new NghiepVuException(br.getAllErrors().get(0).getDefaultMessage());
    }
}
