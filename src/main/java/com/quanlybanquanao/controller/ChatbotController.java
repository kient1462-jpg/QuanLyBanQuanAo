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

@RestController @RequiredArgsConstructor @RequestMapping("/api/chatbot")
public class ChatbotController {
    private final ChatbotService service;

    private Integer id(TaiKhoan tk) { return tk == null ? null : tk.getId(); }

    @GetMapping("/lichsu")
    public ChatDTO.HoiThoai lichSu(HttpSession s, @AuthenticationPrincipal TaiKhoan tk) { return service.lichSu(s, id(tk)); }

    @PostMapping("/gui")
    public ChatDTO.HoiThoai gui(@Valid @RequestBody ChatDTO.GuiTin y, HttpSession s, @AuthenticationPrincipal TaiKhoan tk) {
        service.gioiHanTanSuat(s);
        service.xuLy(s, id(tk), y.noiDung(), y.sanPhamId());
        return service.lichSu(s, id(tk));
    }

    @PostMapping("/tuvansize")
    public ChatDTO.HoiThoai tuVanSize(@Valid @RequestBody ChatDTO.YeuCauSize y, HttpSession s, @AuthenticationPrincipal TaiKhoan tk) {
        service.gioiHanTanSuat(s);
        service.tuVanSizeTheoForm(s, id(tk), y);
        return service.lichSu(s, id(tk));
    }

    @PostMapping("/timanh")
    public ChatDTO.HoiThoai timAnh(@RequestParam("anh") MultipartFile anh, @RequestParam(required = false) String loai,
                                   HttpSession s, @AuthenticationPrincipal TaiKhoan tk) {
        service.gioiHanTanSuat(s);
        service.timBangAnh(s, id(tk), anh, loai);
        return service.lichSu(s, id(tk));
    }

    @PostMapping("/chuyennhanvien")
    public ChatDTO.HoiThoai chuyen(HttpSession s, @AuthenticationPrincipal TaiKhoan tk) {
        service.gioiHanTanSuat(s);
        service.yeuCauNhanVien(s, id(tk));
        return service.lichSu(s, id(tk));
    }

    @PostMapping("/moi")
    public ChatDTO.HoiThoai moi(HttpSession s, @AuthenticationPrincipal TaiKhoan tk) {
        service.phienMoi(s, id(tk));
        return service.lichSu(s, id(tk));
    }
}
