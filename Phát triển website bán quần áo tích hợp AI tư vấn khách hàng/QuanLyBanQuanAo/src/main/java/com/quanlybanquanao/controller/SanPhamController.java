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
public class SanPhamController {
    private final SanPhamService service;
    private final MauSacRepository mauRepo;
    private final KichThuocRepository kichThuocRepo;
    private final BienTheSanPhamRepository bienTheRepo;
    private final DanhGiaRepository danhGiaRepo;
    private final ChiTietDonHangRepository ctdhRepo;
    private final NguoiDungRepository nguoiDungRepo;

    @GetMapping("/sanpham")
    public String danhSach(@ModelAttribute("loc") BoLocDTO loc, @RequestParam(defaultValue = "0") int trang, Model m) {
        m.addAttribute("trangSp", service.timKiem(loc, trang));
        m.addAttribute("dsMau", mauRepo.findAll());
        m.addAttribute("dsSize", kichThuocRepo.findAllByOrderByLoaiTrangPhucAscThuTuAsc().stream()
                .sorted(Comparator.comparingInt(KichThuoc::getThuTu)).map(KichThuoc::getTenKichThuoc).distinct().toList());
        return "sanpham/danhsach";
    }

    public record BienTheView(Integer id, Integer mauId, String size, int ton) {}

    @GetMapping("/sanpham/{id}")
    public String chiTiet(@PathVariable Integer id, @AuthenticationPrincipal TaiKhoan tk, Model m) {
        SanPham s = service.layDangBan(id);
        List<BienTheSanPham> bt = bienTheRepo.theoSanPham(id).stream().filter(BienTheSanPham::isHoatDong).toList();
        List<DanhGia> dg = danhGiaRepo.findBySanPham_IdAndHienThiTrueOrderByIdDesc(id);
        m.addAttribute("sp", s);
        m.addAttribute("dsBienThe", bt.stream().map(b -> new BienTheView(b.getId(), b.getMauSac().getId(),
                b.getKichThuoc().getTenKichThuoc(), b.getSoLuongTon())).toList());
        m.addAttribute("dsMau", bt.stream().map(BienTheSanPham::getMauSac).distinct().toList());
        m.addAttribute("bangSize", bt.stream().map(BienTheSanPham::getKichThuoc).distinct()
                .sorted(Comparator.comparingInt(KichThuoc::getThuTu)).toList());
        m.addAttribute("dsDanhGia", dg);
        m.addAttribute("saoTb", dg.stream().mapToInt(DanhGia::getSoSao).average().orElse(0));
        m.addAttribute("duocDanhGia", tk != null && ctdhRepo.demDaMua(tk.getId(), id) > 0);
        return "sanpham/chitiet";
    }

    @PostMapping("/danhgia/{spId}") @Transactional
    public String danhGia(@PathVariable Integer spId, @AuthenticationPrincipal TaiKhoan tk, @RequestParam int soSao,
                          @RequestParam(defaultValue = "") String noiDung, RedirectAttributes ra) {
        if (ctdhRepo.demDaMua(tk.getId(), spId) == 0) throw new NghiepVuException("Bạn chỉ được đánh giá sản phẩm đã nhận hàng");
        if (soSao < 1 || soSao > 5 || noiDung.length() > 1000) throw new NghiepVuException("Đánh giá không hợp lệ");
        DanhGia d = danhGiaRepo.findBySanPham_IdAndNguoiDung_Id(spId, tk.getId()).orElseGet(DanhGia::new);
        d.setSanPham(service.lay(spId)); d.setNguoiDung(nguoiDungRepo.getReferenceById(tk.getId()));
        d.setSoSao(soSao); d.setNoiDung(noiDung.trim());
        danhGiaRepo.save(d);
        ra.addFlashAttribute("thanhCong", "Cảm ơn bạn đã đánh giá!");
        return "redirect:/sanpham/" + spId;
    }
}
