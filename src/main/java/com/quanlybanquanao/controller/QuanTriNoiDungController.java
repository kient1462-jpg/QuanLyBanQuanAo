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
public class QuanTriNoiDungController {
    private final DanhMucRepository danhMucRepo;
    private final ThuongHieuRepository thuongHieuRepo;
    private final MauSacRepository mauRepo;
    private final KichThuocRepository kichThuocRepo;
    private final KhuyenMaiRepository khuyenMaiRepo;
    private final DanhGiaRepository danhGiaRepo;
    private final DuLieuTriThucRepository triThucRepo;

    @GetMapping("/danhmuc")
    public String danhMuc(Model m) {
        m.addAttribute("dsDanhMuc", danhMucRepo.findAll(Sort.by("id")));
        m.addAttribute("dsThuongHieu", thuongHieuRepo.findAll(Sort.by("id")));
        m.addAttribute("dsMau", mauRepo.findAll(Sort.by("id")));
        m.addAttribute("dsSize", kichThuocRepo.findAllByOrderByLoaiTrangPhucAscThuTuAsc());
        return "quantri/danhmuc";
    }

    @PostMapping("/danhmuc")
    public String luuDanhMuc(@Valid DanhMuc x, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);

        danhMucRepo.save(x);
        return xong(ra, "danhmuc");
    }

    @PostMapping("/danhmuc/{ma}/xoa")
    public String xoaDanhMuc(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        danhMucRepo.deleteById(ma);
        return xong(ra, "danhmuc");
    }
    @PostMapping("/thuonghieu")
    public String luuThuongHieu(@Valid ThuongHieu x, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);

        thuongHieuRepo.save(x);
        return xong(ra, "danhmuc");
    }

    @PostMapping("/thuonghieu/{ma}/xoa")
    public String xoaThuongHieu(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        thuongHieuRepo.deleteById(ma);
        return xong(ra, "danhmuc");
    }
    @PostMapping("/mausac")
    public String luuMauSac(@Valid MauSac x, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);

        mauRepo.save(x);
        return xong(ra, "danhmuc");
    }

    @PostMapping("/mausac/{ma}/xoa")
    public String xoaMauSac(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        mauRepo.deleteById(ma);
        return xong(ra, "danhmuc");
    }
    @PostMapping("/kichthuoc")
    public String luuKichThuoc(@Valid KichThuoc x, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);
        if (x.getChieuCaoTu() > x.getChieuCaoDen() || x.getCanNangTu() > x.getCanNangDen())
            throw new NghiepVuException("Khoảng chiều cao/cân nặng không hợp lệ");
        kichThuocRepo.save(x);
        return xong(ra, "danhmuc");
    }

    @PostMapping("/kichthuoc/{ma}/xoa")
    public String xoaKichThuoc(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        kichThuocRepo.deleteById(ma);
        return xong(ra, "danhmuc");
    }
    @GetMapping("/khuyenmai")
    public String khuyenMai(@RequestParam(required = false) Integer sua, Model m) {
        m.addAttribute("ds", khuyenMaiRepo.findAll(Sort.by("id").descending()));
        KhuyenMai k = sua == null ? new KhuyenMai() : khuyenMaiRepo.findById(sua).orElseThrow();
        if (sua == null) { k.setNgayBatDau(java.time.LocalDate.now().atStartOfDay()); k.setNgayKetThuc(k.getNgayBatDau().plusMonths(1)); }
        m.addAttribute("km", k);
        return "quantri/khuyenmai";
    }

    @PostMapping("/khuyenmai")
    public String luuKhuyenMai(@Valid KhuyenMai x, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);
        x.setMaCode(x.getMaCode().toUpperCase(Locale.ROOT));
        if (!x.getNgayKetThuc().isAfter(x.getNgayBatDau())) throw new NghiepVuException("Ngày kết thúc phải sau ngày bắt đầu");
        if ("PHANTRAM".equals(x.getLoaiGiam()) && x.getGiaTri().intValue() > 100) throw new NghiepVuException("Phần trăm giảm tối đa 100");
        khuyenMaiRepo.save(x);
        return xong(ra, "khuyenmai");
    }

    @PostMapping("/khuyenmai/{ma}/xoa")
    public String xoaKhuyenMai(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        khuyenMaiRepo.deleteById(ma);
        return xong(ra, "khuyenmai");
    }
    @GetMapping("/trithuc")
    public String triThuc(@RequestParam(required = false) Integer sua, Model m) {
        m.addAttribute("ds", triThucRepo.findAll(Sort.by("loaiDuLieu", "id")));
        m.addAttribute("tt", sua == null ? new DuLieuTriThuc() : triThucRepo.findById(sua).orElseThrow());
        return "quantri/trithuc";
    }

    @PostMapping("/trithuc")
    public String luuDuLieuTriThuc(@Valid DuLieuTriThuc x, BindingResult br, RedirectAttributes ra) {
        kiemTra(br);
        x.setNgayCapNhat(java.time.LocalDateTime.now());
        triThucRepo.save(x);
        return xong(ra, "trithuc");
    }

    @PostMapping("/trithuc/{ma}/xoa")
    public String xoaDuLieuTriThuc(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        triThucRepo.deleteById(ma);
        return xong(ra, "trithuc");
    }
    @GetMapping("/danhgia")
    public String danhGia(Model m) { m.addAttribute("ds", danhGiaRepo.findAllByOrderByIdDesc()); return "quantri/danhgia"; }

    @PostMapping("/danhgia/{ma}/hienthi") @Transactional
    public String anHien(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        DanhGia d = danhGiaRepo.findById(ma).orElseThrow();
        d.setHienThi(!d.isHienThi());
        return xong(ra, "danhgia");
    }

    @PostMapping("/danhgia/{ma}/xoa")
    public String xoaDanhGia(@PathVariable("ma") Integer ma, RedirectAttributes ra) {
        danhGiaRepo.deleteById(ma);
        return xong(ra, "danhgia");
    }

    private void kiemTra(BindingResult br) {
        if (br.hasErrors()) {
            var e = br.getFieldErrors().get(0);
            throw new NghiepVuException("Trường " + e.getField() + " không hợp lệ");
        }
    }

    private String xong(RedirectAttributes ra, String trang) {
        ra.addFlashAttribute("thanhCong", "Thao tác thành công.");
        return "redirect:/quantri/" + trang;
    }
}
