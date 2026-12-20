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

@Controller @RequiredArgsConstructor @RequestMapping("/giohang")
public class GioHangController {
    private final GioHangService service;
    private final DonHangService donHangService;

    @GetMapping
    public String xem(@AuthenticationPrincipal TaiKhoan tk, Model m) {
        var ds = service.danhSach(tk.getId());
        var tong = service.tongTien(ds);
        m.addAttribute("ds", ds);
        m.addAttribute("tong", tong);
        m.addAttribute("phiShip", donHangService.phiVanChuyen(tong));
        return "giohang";
    }

    @PostMapping("/them")
    public String them(@AuthenticationPrincipal TaiKhoan tk, @RequestParam Integer bienTheId,
                       @RequestParam int soLuong, RedirectAttributes ra) {
        service.them(tk.getId(), bienTheId, soLuong);
        ra.addFlashAttribute("thanhCong", "Đã thêm vào giỏ hàng.");
        return "redirect:/giohang";
    }

    @PostMapping("/{id}/capnhat")
    public String capNhat(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id, @RequestParam int soLuong, RedirectAttributes ra) {
        service.capNhat(tk.getId(), id, soLuong);
        ra.addFlashAttribute("thanhCong", "Đã cập nhật số lượng.");
        return "redirect:/giohang";
    }

    @PostMapping("/{id}/xoa")
    public String xoa(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id, RedirectAttributes ra) {
        service.xoa(tk.getId(), id);
        ra.addFlashAttribute("thanhCong", "Đã xóa khỏi giỏ hàng.");
        return "redirect:/giohang";
    }
}
