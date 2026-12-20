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
public class TrangChuController {
    private final SanPhamRepository sanPhamRepo;

    @GetMapping("/")
    public String trangChu(Model m) {
        List<SanPham> ds = sanPhamRepo.dangBan();
        m.addAttribute("noiBat", ds.stream().filter(SanPham::isNoiBat).limit(8).toList());
        m.addAttribute("moiNhat", ds.stream().sorted(Comparator.comparing(SanPham::getNgayTao).reversed()).limit(8).toList());
        m.addAttribute("banChay", ds.stream().filter(s -> s.getDaBan() > 0)
                .sorted(Comparator.comparingInt(SanPham::getDaBan).reversed()).limit(8).toList());
        return "trangchu";
    }

    @GetMapping("/dangnhap")
    public String dangNhap() { return "dangnhap"; }

    @RequestMapping("/khongcoquyen")
    public String khongCoQuyen(Model m, HttpServletResponse res) {
        res.setStatus(403);
        m.addAttribute("thongBaoLoi", "Bạn không có quyền thực hiện thao tác này (hoặc trang đã hết hạn, hãy tải lại).");
        return "loi";
    }
}
