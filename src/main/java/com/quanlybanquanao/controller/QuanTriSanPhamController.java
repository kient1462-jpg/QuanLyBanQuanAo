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

@Controller @RequiredArgsConstructor @RequestMapping("/quantri/sanpham")
public class QuanTriSanPhamController {
    private final SanPhamService service;
    private final SanPhamRepository repo;
    private final DanhMucRepository danhMucRepo;
    private final ThuongHieuRepository thuongHieuRepo;
    private final KichThuocRepository kichThuocRepo;
    private final MauSacRepository mauRepo;
    private final BienTheSanPhamRepository bienTheRepo;
    private final HinhAnhSanPhamRepository anhRepo;
    private final NguoiDungService nguoiDungService;

    @GetMapping
    public String danhSach(Model m) {
        m.addAttribute("ds", repo.findAll(Sort.by("id").descending()));
        return "quantri/sanpham";
    }

    @GetMapping({"/them", "/{id}"})
    public String form(@PathVariable(required = false) Integer id, Model m) {
        SanPhamDTO d = new SanPhamDTO();
        if (id != null) {
            SanPham s = service.lay(id);
            d.setId(id); d.setTenSanPham(s.getTenSanPham()); d.setMoTa(s.getMoTa());
            d.setDanhMucId(s.getDanhMuc().getId()); d.setThuongHieuId(s.getThuongHieu().getId());
            d.setGioiTinh(s.getGioiTinh()); d.setPhongCach(s.getPhongCach()); d.setHoanCanh(s.getHoanCanh());
            d.setChatLieu(s.getChatLieu()); d.setFormDang(s.getFormDang()); d.setGiaBan(s.getGiaBan());
            d.setGiaKhuyenMai(s.getGiaKhuyenMai()); d.setNoiBat(s.isNoiBat()); d.setHoatDong(s.isHoatDong());
        }
        m.addAttribute("form", d);
        return hienForm(d, m);
    }

    private String hienForm(SanPhamDTO d, Model m) {
        m.addAttribute("dsDanhMuc", danhMucRepo.findAll());
        m.addAttribute("dsThuongHieu", thuongHieuRepo.findAll());
        if (d.getId() != null) {
            SanPham s = service.lay(d.getId());
            m.addAttribute("dsAnh", anhRepo.findBySanPham_IdOrderByThuTuAscIdAsc(d.getId()));
            m.addAttribute("dsBienThe", bienTheRepo.theoSanPham(d.getId()));
            m.addAttribute("dsSize", kichThuocRepo.findByLoaiTrangPhucOrderByThuTu(s.getDanhMuc().getLoaiTrangPhuc()));
            m.addAttribute("dsMau", mauRepo.findAll());
        }
        return "quantri/formsanpham";
    }

    @PostMapping
    public String luu(@Valid @ModelAttribute("form") SanPhamDTO d, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) return hienForm(d, m);
        SanPham s = service.luu(d);
        ra.addFlashAttribute("thanhCong", "Đã lưu sản phẩm. Hãy thêm ảnh và phân loại nếu chưa có.");
        return "redirect:/quantri/sanpham/" + s.getId();
    }

    @PostMapping("/{id}/hienthi")
    public String hienThi(@PathVariable Integer id, RedirectAttributes ra) {
        service.doiHienThi(id);
        ra.addFlashAttribute("thanhCong", "Đã đổi trạng thái bán.");
        return "redirect:/quantri/sanpham";
    }

    @PostMapping("/{id}/xoa")
    public String xoa(@PathVariable Integer id, RedirectAttributes ra) {
        repo.delete(service.lay(id));
        ra.addFlashAttribute("thanhCong", "Đã xóa sản phẩm.");
        return "redirect:/quantri/sanpham";
    }

    @PostMapping("/{id}/anh")
    public String themAnh(@PathVariable Integer id, @RequestParam("anh") MultipartFile anh) {
        service.themAnh(id, anh);
        return "redirect:/quantri/sanpham/" + id;
    }

    @PostMapping("/{id}/anh/{anhId}/{lenh}")
    public String suaAnh(@PathVariable Integer id, @PathVariable Integer anhId, @PathVariable String lenh) {
        if ("xoa".equals(lenh)) service.xoaAnh(id, anhId); else service.anhChinh(id, anhId);
        return "redirect:/quantri/sanpham/" + id;
    }

    @PostMapping("/{id}/bienthe")
    public String themBienThe(@PathVariable Integer id, @RequestParam Integer kichThuocId, @RequestParam Integer mauId,
                              @RequestParam int tonDau, @AuthenticationPrincipal TaiKhoan tk) {
        service.themBienThe(id, kichThuocId, mauId, tonDau, nguoiDungService.lay(tk.getId()));
        return "redirect:/quantri/sanpham/" + id;
    }

    @PostMapping("/{id}/bienthe/{btId}")
    public String doiBienThe(@PathVariable Integer id, @PathVariable Integer btId) {
        service.doiTrangThaiBienThe(id, btId);
        return "redirect:/quantri/sanpham/" + id;
    }
}
