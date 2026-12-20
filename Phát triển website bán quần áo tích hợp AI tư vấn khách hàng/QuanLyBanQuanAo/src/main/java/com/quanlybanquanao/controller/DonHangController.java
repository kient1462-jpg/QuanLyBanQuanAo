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
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.*;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
public class DonHangController {
    private final DonHangService service;
    private final GioHangService gioService;
    private final NguoiDungService nguoiDungService;
    private final DoiTraService doiTraService;
    private final DonHangRepository donRepo;
    private final DoiTraRepository doiTraRepo;
    private final LuuTruAnhService luuAnh;

    public record DongXem(String ten, String phanLoai, java.math.BigDecimal donGia, int soLuong, java.math.BigDecimal thanhTien) {}

    @GetMapping("/dathang")
    public String form(@AuthenticationPrincipal TaiKhoan tk, @RequestParam(required = false) Integer bienTheId,
                       @RequestParam(required = false) Integer soLuong, Model m) {
        DatHangDTO d = new DatHangDTO();
        d.setBienTheId(bienTheId); d.setSoLuong(soLuong);
        if (tk != null) {
            NguoiDung n = nguoiDungService.lay(tk.getId());
            d.setEmail(n.getEmail()); d.setNguoiNhan(n.getHoTen()); d.setSoDienThoai(n.getSoDienThoai());
            nguoiDungService.diaChi(tk.getId()).stream().findFirst().ifPresent(a -> {
                d.setNguoiNhan(a.getNguoiNhan()); d.setSoDienThoai(a.getSoDienThoai()); d.setDiaChiGiao(a.getDayDu());
            });
        } else if (bienTheId == null) return "redirect:/dangnhap";
        m.addAttribute("don", d);
        return hienForm(tk, d, m);
    }

    private List<DongMua> dongMua(TaiKhoan tk, DatHangDTO d) {
        if (d.getBienTheId() != null)
            return List.of(new DongMua(d.getBienTheId(), d.getSoLuong() == null ? 1 : d.getSoLuong()));
        if (tk == null) throw new NghiepVuException("Vui lòng đăng nhập để đặt hàng từ giỏ");
        return gioService.danhSach(tk.getId()).stream()
                .map(c -> new DongMua(c.getBienThe().getId(), c.getSoLuong())).toList();
    }

    private String hienForm(TaiKhoan tk, DatHangDTO d, Model m) {
        List<DongMua> dong = dongMua(tk, d);
        if (dong.isEmpty()) return "redirect:/giohang";
        List<DongXem> xem = new ArrayList<>();
        var tong = java.math.BigDecimal.ZERO;
        for (DongMua x : dong) {
            BienTheSanPham b = gioService.kiemTra(x.bienTheId(), x.soLuong());
            var gia = b.getSanPham().getGiaThucTe();
            var tt = gia.multiply(java.math.BigDecimal.valueOf(x.soLuong()));
            tong = tong.add(tt);
            xem.add(new DongXem(b.getSanPham().getTenSanPham(),
                    b.getMauSac().getTenMau() + " / " + b.getKichThuoc().getTenKichThuoc(), gia, x.soLuong(), tt));
        }
        m.addAttribute("dong", xem);
        m.addAttribute("tienHang", tong);
        m.addAttribute("phiShip", service.phiVanChuyen(tong));
        m.addAttribute("dsDiaChi", tk == null ? List.of() : nguoiDungService.diaChi(tk.getId()));
        return "dathang";
    }

    @PostMapping("/dathang")
    @SuppressWarnings("unchecked")
    public String datHang(@AuthenticationPrincipal TaiKhoan tk, @Valid @ModelAttribute("don") DatHangDTO d,
                          BindingResult br, Model m, HttpSession session) {
        if (br.hasErrors()) return hienForm(tk, d, m);
        DonHang don;
        try {
            don = service.datHang(tk == null ? null : tk.getId(), d, dongMua(tk, d), d.getBienTheId() == null);
        } catch (NghiepVuException e) {
            m.addAttribute("loi", e.getMessage());
            return hienForm(tk, d, m);
        }
        Set<String> cuaToi = (Set<String>) session.getAttribute("donVuaDat");
        if (cuaToi == null) cuaToi = new HashSet<>();
        cuaToi.add(don.getMaDon());
        session.setAttribute("donVuaDat", cuaToi);
        return "redirect:/dathang/thanhcong/" + don.getMaDon();
    }

    @GetMapping("/dathang/thanhcong/{maDon}")
    public String thanhCong(@PathVariable String maDon, HttpSession session, Model m) {
        if (!(session.getAttribute("donVuaDat") instanceof Set<?> s) || !s.contains(maDon))
            throw new KhongTimThayException("Không tìm thấy đơn hàng");
        m.addAttribute("don", donRepo.findByMaDonIgnoreCase(maDon).orElseThrow());
        return "dathangthanhcong";
    }

    @PostMapping("/dathang/thanhcong/{maDon}/chungtu")
    public String guiChungTuSauDat(@PathVariable String maDon, @RequestParam(required = false) String maGiaoDich,
                                   @RequestParam("anh") MultipartFile anh, HttpSession session, RedirectAttributes ra) {
        if (!(session.getAttribute("donVuaDat") instanceof Set<?> s) || !s.contains(maDon))
            throw new KhongTimThayException("Không tìm thấy đơn hàng");
        service.guiChungTuTheoMa(maDon, maGiaoDich, anh);
        ra.addFlashAttribute("thanhCong", "Đã gửi ảnh chuyển khoản, vui lòng chờ nhân viên xác nhận.");
        return "redirect:/dathang/thanhcong/" + maDon;
    }

    @GetMapping("/tracuudon")
    public String traCuu() { return "tracuudon"; }

    @PostMapping("/tracuudon/chungtu")
    public String guiChungTuTraCuu(@RequestParam String maDon, @RequestParam String soDienThoai,
                                   @RequestParam(required = false) String maGiaoDich,
                                   @RequestParam("anh") MultipartFile anh, HttpSession session, Model m) {
        int sai = Optional.ofNullable((Integer) session.getAttribute("traCuuSai")).orElse(0);
        if (sai >= 5) throw new NghiepVuException("Bạn đã tra cứu sai quá nhiều lần, vui lòng thử lại sau.");
        if (service.traCuu(maDon, soDienThoai).isEmpty()) {
            session.setAttribute("traCuuSai", sai + 1);
            m.addAttribute("loi", "Không tìm thấy đơn hàng khớp thông tin.");
            return "tracuudon";
        }
        service.guiChungTuTheoMa(maDon, maGiaoDich, anh);
        m.addAttribute("thanhCong", "Đã gửi ảnh chuyển khoản, vui lòng chờ nhân viên xác nhận.");
        service.traCuu(maDon, soDienThoai).ifPresent(d -> m.addAttribute("don", d));
        return "tracuudon";
    }

    @GetMapping("/chungtu/{id}")
    public ResponseEntity<Resource> chungTu(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id, HttpSession session) {
        DonHang d = donRepo.findById(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy ảnh"));
        boolean nhanVien = tk != null && tk.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_NHANVIEN"));
        boolean chuDon = tk != null && d.getNguoiDung() != null && d.getNguoiDung().getId().equals(tk.getId());
        boolean vuaDat = session.getAttribute("donVuaDat") instanceof Set<?> s && s.contains(d.getMaDon());
        if (!(nhanVien || chuDon || vuaDat) || d.getThanhToan() == null)
            throw new KhongTimThayException("Không tìm thấy ảnh");
        var file = luuAnh.duongDanChungTu(d.getThanhToan().getAnhChungTu());
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .body(new FileSystemResource(file));
    }

    @PostMapping("/tracuudon")
    public String traCuu(@RequestParam String maDon, @RequestParam String soDienThoai, HttpSession session, Model m) {
        int sai = Optional.ofNullable((Integer) session.getAttribute("traCuuSai")).orElse(0);
        if (sai >= 5) throw new NghiepVuException("Bạn đã tra cứu sai quá nhiều lần, vui lòng thử lại sau.");
        var d = service.traCuu(maDon, soDienThoai);
        if (d.isPresent()) m.addAttribute("don", d.get());
        else { session.setAttribute("traCuuSai", sai + 1); m.addAttribute("loi", "Không tìm thấy đơn hàng khớp thông tin."); }
        return "tracuudon";
    }

    @GetMapping("/donmua")
    public String donMua(@AuthenticationPrincipal TaiKhoan tk, Model m) {
        m.addAttribute("ds", donRepo.findByNguoiDung_IdOrderByIdDesc(tk.getId()));
        m.addAttribute("dsDoiTra", doiTraRepo.findByNguoiDung_IdOrderByIdDesc(tk.getId()));
        return "khachhang/donmua";
    }

    @GetMapping("/donmua/{id}")
    public String chiTiet(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id, Model m) {
        DonHang d = service.cuaKhach(tk.getId(), id);
        m.addAttribute("don", d);
        m.addAttribute("duocDoiTra", doiTraService.coTheYeuCau(d));
        return "khachhang/chitietdon";
    }

    @PostMapping("/donmua/{id}/huy")
    public String huy(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id, RedirectAttributes ra) {
        service.khachHuy(tk.getId(), id);
        ra.addFlashAttribute("thanhCong", "Đã hủy đơn hàng.");
        return "redirect:/donmua/" + id;
    }

    @PostMapping("/donmua/{id}/thanhtoan")
    public String thanhToan(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id,
                            @RequestParam(required = false) String maGiaoDich, @RequestParam("anh") MultipartFile anh, RedirectAttributes ra) {
        service.guiChungTu(tk.getId(), id, maGiaoDich, anh);
        ra.addFlashAttribute("thanhCong", "Đã gửi ảnh chuyển khoản, chờ nhân viên xác nhận.");
        return "redirect:/donmua/" + id;
    }

    @PostMapping("/donmua/{id}/doitra")
    public String doiTra(@AuthenticationPrincipal TaiKhoan tk, @PathVariable Integer id, @RequestParam String loaiYeuCau,
                         @RequestParam String lyDo, RedirectAttributes ra) {
        doiTraService.tao(tk.getId(), id, loaiYeuCau, lyDo);
        ra.addFlashAttribute("thanhCong", "Đã gửi yêu cầu đổi trả.");
        return "redirect:/donmua/" + id;
    }
}
