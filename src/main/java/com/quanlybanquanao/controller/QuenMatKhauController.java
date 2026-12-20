package com.quanlybanquanao.controller;

import com.quanlybanquanao.exception.NghiepVuException;
import com.quanlybanquanao.service.QuenMatKhauService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller @RequiredArgsConstructor
public class QuenMatKhauController {
    private final QuenMatKhauService service;

    @Value("${app.dev.hien-lien-ket:false}") private boolean hienLienKet;
    @Value("${app.base-url:http://localhost:8080}") private String diaChiWeb;

    @GetMapping("/quenmatkhau")
    public String form() { return "quenmatkhau"; }

    @PostMapping("/quenmatkhau")
    public String guiYeuCau(@RequestParam String email, RedirectAttributes ra) {
        String ma = service.yeuCau(email);
        if (hienLienKet && ma != null)
            ra.addFlashAttribute("lienKetThu", diaChiWeb.replaceAll("/+$", "") + "/quenmatkhau/datlai?token=" + ma);
        ra.addFlashAttribute("thanhCong",
                "Nếu email này đã đăng ký, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu. Liên kết có hiệu lực 30 phút.");
        return "redirect:/quenmatkhau";
    }

    @GetMapping("/quenmatkhau/datlai")
    public String formDatLai(@RequestParam(required = false) String token, HttpServletResponse res, Model m) {
        res.setHeader("Referrer-Policy", "no-referrer");
        if (service.hopLe(token) == null) {
            m.addAttribute("loi", "Liên kết không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu lại.");
            return "quenmatkhau";
        }
        m.addAttribute("token", token);
        return "datlaimatkhau";
    }

    @PostMapping("/quenmatkhau/datlai")
    public String datLai(@RequestParam String token, @RequestParam String matKhauMoi, @RequestParam String nhapLai,
                         HttpServletResponse res, Model m) {
        res.setHeader("Referrer-Policy", "no-referrer");
        try {
            service.datLai(token, matKhauMoi, nhapLai);
        } catch (NghiepVuException e) {
            m.addAttribute("loi", e.getMessage());
            if (service.hopLe(token) == null) return "quenmatkhau";
            m.addAttribute("token", token);
            return "datlaimatkhau";
        }
        return "redirect:/dangnhap?doimatkhau";
    }
}
