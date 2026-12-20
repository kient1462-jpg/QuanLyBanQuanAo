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

@Controller @RequiredArgsConstructor @RequestMapping("/nhanvien")
public class NhanVienController {
    private final DonHangRepository donRepo;
    private final DonHangService donService;
    private final BienTheSanPhamRepository bienTheRepo;
    private final LichSuKhoRepository lichSuRepo;
    private final KhoService kho;
    private final YeuCauHoTroRepository hoTroRepo;
    private final HoTroService hoTroService;
    private final TinNhanChatRepository tinRepo;
    private final DoiTraRepository doiTraRepo;
    private final DoiTraService doiTraService;
    private final NguoiDungRepository nguoiDungRepo;
    private final NguoiDungService nguoiDungService;

    @GetMapping
    public String donHang(@RequestParam(required = false) TrangThaiDon trangThai,
                          @RequestParam(defaultValue = "0") int trang, Model m) {
        Pageable p = PageRequest.of(Math.max(0, trang), 20, Sort.by("id").descending());
        m.addAttribute("trangDon", trangThai == null ? donRepo.findAll(p) : donRepo.findByTrangThai(trangThai, p));
        m.addAttribute("dsTrangThai", TrangThaiDon.values());
        m.addAttribute("trangThai", trangThai);
        return "nhanvien/donhang";
    }

    @GetMapping("/donhang/{id}")
    public String chiTiet(@PathVariable Integer id, Model m) {
        m.addAttribute("don", donRepo.findById(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy đơn")));
        return "nhanvien/chitietdon";
    }

    @PostMapping("/donhang/{id}/trangthai")
    public String trangThai(@PathVariable Integer id, @RequestParam TrangThaiDon moi, @RequestParam(required = false) String donVi,
                            @RequestParam(required = false) String maVanDon, @AuthenticationPrincipal TaiKhoan tk, RedirectAttributes ra) {
        donService.doiTrangThai(id, moi, tk.getId(), donVi, maVanDon);
        ra.addFlashAttribute("thanhCong", "Đã cập nhật trạng thái.");
        return "redirect:/nhanvien/donhang/" + id;
    }

    @PostMapping("/donhang/{id}/xacnhantien")
    public String xacNhanTien(@PathVariable Integer id, RedirectAttributes ra) {
        donService.xacNhanTien(id);
        ra.addFlashAttribute("thanhCong", "Đã cập nhật thanh toán.");
        return "redirect:/nhanvien/donhang/" + id;
    }

    @GetMapping("/kho")
    public String kho(@RequestParam(defaultValue = "") String tuKhoa, @RequestParam(defaultValue = "0") int trang, Model m) {
        m.addAttribute("trangKho", bienTheRepo.timKiem(tuKhoa.trim(), PageRequest.of(Math.max(0, trang), 25, Sort.by("id"))));
        m.addAttribute("tuKhoa", tuKhoa);
        m.addAttribute("sapHet", bienTheRepo.sapHet(3));
        m.addAttribute("lichSu", lichSuRepo.findTop50ByOrderByIdDesc());
        return "nhanvien/kho";
    }

    @PostMapping("/kho/{id}") @Transactional
    public String dieuChinh(@PathVariable Integer id, @RequestParam int soLuong, @RequestParam(defaultValue = "") String ghiChu,
                            @AuthenticationPrincipal TaiKhoan tk, RedirectAttributes ra) {
        if (Math.abs((long) soLuong) > 10000 || ghiChu.length() > 300) throw new NghiepVuException("Số lượng hoặc ghi chú không hợp lệ");
        BienTheSanPham b = bienTheRepo.findById(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy phân loại"));
        kho.thayDoi(b, soLuong, soLuong > 0 ? "NHAP" : "XUAT", ghiChu, nguoiDungService.lay(tk.getId()));
        ra.addFlashAttribute("thanhCong", "Đã cập nhật tồn kho.");
        return "redirect:/nhanvien/kho";
    }

    @GetMapping("/hotro")
    public String hoTro(Model m) { m.addAttribute("ds", hoTroRepo.findAllByOrderByIdDesc()); return "nhanvien/hotro"; }

    @GetMapping("/hotro/{id}")
    public String hoiThoai(@PathVariable Integer id, Model m) {
        YeuCauHoTro y = hoTroService.lay(id);
        m.addAttribute("yc", y);
        m.addAttribute("tinNhan", tinRepo.findByPhien_IdOrderById(y.getPhien().getId()));
        return "nhanvien/hoithoai";
    }

    @GetMapping("/hotro/{id}/tinnhan")
    public String tinNhan(@PathVariable Integer id, Model m) {
        YeuCauHoTro y = hoTroService.lay(id);
        m.addAttribute("yc", y);
        m.addAttribute("tinNhan", tinRepo.findByPhien_IdOrderById(y.getPhien().getId()));
        return "nhanvien/hoithoai :: dsTin";
    }

    @PostMapping("/hotro/{id}/tiepnhan")
    public String tiepNhan(@PathVariable Integer id, @AuthenticationPrincipal TaiKhoan tk) {
        hoTroService.tiepNhan(id, tk.getId());
        return "redirect:/nhanvien/hotro/" + id;
    }

    @PostMapping("/hotro/{id}/phanhoi")
    public String phanHoi(@PathVariable Integer id, @RequestParam String noiDung, @AuthenticationPrincipal TaiKhoan tk) {
        hoTroService.phanHoi(id, tk.getId(), noiDung);
        return "redirect:/nhanvien/hotro/" + id;
    }

    @PostMapping("/hotro/{id}/dong")
    public String dong(@PathVariable Integer id, @AuthenticationPrincipal TaiKhoan tk, RedirectAttributes ra) {
        hoTroService.dong(id, tk.getId());
        ra.addFlashAttribute("thanhCong", "Đã đóng yêu cầu hỗ trợ.");
        return "redirect:/nhanvien/hotro";
    }

    @GetMapping("/doitra")
    public String doiTra(Model m) { m.addAttribute("ds", doiTraRepo.findAllByOrderByIdDesc()); return "nhanvien/doitra"; }

    @PostMapping("/doitra/{id}")
    public String xuLyDoiTra(@PathVariable Integer id, @RequestParam TrangThaiDoiTra moi,
                             @RequestParam(defaultValue = "") String phanHoi, @AuthenticationPrincipal TaiKhoan tk, RedirectAttributes ra) {
        doiTraService.xuLy(id, moi, phanHoi, tk.getId());
        ra.addFlashAttribute("thanhCong", "Đã xử lý yêu cầu.");
        return "redirect:/nhanvien/doitra";
    }

    @GetMapping("/khachhang")
    public String khachHang(Model m) {
        m.addAttribute("ds", nguoiDungRepo.findByVaiTro_MaVaiTroInOrderByIdDesc(List.of("KHACHHANG")));
        return "nhanvien/khachhang";
    }

    @PostMapping("/khachhang/{id}") @Transactional
    public String suaKhach(@PathVariable Integer id, @Valid HoSoDTO d, BindingResult br, RedirectAttributes ra) {
        NguoiDung n = nguoiDungService.lay(id);
        if (!"KHACHHANG".equals(n.getVaiTro().getMaVaiTro())) throw new NghiepVuException("Chỉ được sửa tài khoản khách hàng");
        if (br.hasErrors()) throw new NghiepVuException(br.getAllErrors().get(0).getDefaultMessage());
        n.setHoTen(d.getHoTen()); n.setSoDienThoai(d.getSoDienThoai());
        ra.addFlashAttribute("thanhCong", "Đã cập nhật khách hàng.");
        return "redirect:/nhanvien/khachhang";
    }
}
