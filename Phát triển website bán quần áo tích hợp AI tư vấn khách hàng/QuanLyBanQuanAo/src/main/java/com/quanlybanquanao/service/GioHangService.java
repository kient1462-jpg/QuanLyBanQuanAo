package com.quanlybanquanao.service;

import com.quanlybanquanao.dto.*;
import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.entity.Loai.*;
import com.quanlybanquanao.exception.*;
import com.quanlybanquanao.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class GioHangService {
    private final GioHangRepository gioRepo;
    private final ChiTietGioHangRepository ctRepo;
    private final BienTheSanPhamRepository bienTheRepo;
    private final NguoiDungRepository nguoiDungRepo;
    public static final int TOI_DA = 20;

    public List<ChiTietGioHang> danhSach(Integer userId) { return ctRepo.findByGioHang_NguoiDung_IdOrderById(userId); }

    public BigDecimal tongTien(List<ChiTietGioHang> ds) {
        return ds.stream().map(ChiTietGioHang::getThanhTien).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BienTheSanPham kiemTra(Integer bienTheId, int soLuong) {
        BienTheSanPham b = bienTheRepo.findById(bienTheId)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy phân loại sản phẩm"));
        SanPham s = b.getSanPham();
        if (!b.isHoatDong() || !s.isHoatDong() || !s.getDanhMuc().isHoatDong() || !s.getThuongHieu().isHoatDong())
            throw new NghiepVuException("Sản phẩm " + s.getTenSanPham() + " đã ngừng bán");
        if (soLuong < 1 || soLuong > TOI_DA) throw new NghiepVuException("Số lượng phải từ 1 đến " + TOI_DA);
        if (soLuong > b.getSoLuongTon())
            throw new NghiepVuException(s.getTenSanPham() + " chỉ còn " + b.getSoLuongTon() + " sản phẩm");
        return b;
    }

    public void them(Integer userId, Integer bienTheId, int soLuong) {
        if (soLuong < 1) throw new NghiepVuException("Số lượng không hợp lệ");
        GioHang gio = gioRepo.findByNguoiDung_Id(userId).orElseGet(() -> {
            GioHang g = new GioHang();
            g.setNguoiDung(nguoiDungRepo.getReferenceById(userId));
            return gioRepo.save(g);
        });
        ChiTietGioHang ct = ctRepo.findByGioHang_IdAndBienThe_Id(gio.getId(), bienTheId).orElse(null);
        int tong = soLuong + (ct == null ? 0 : ct.getSoLuong());
        BienTheSanPham b = kiemTra(bienTheId, tong);
        if (ct == null) { ct = new ChiTietGioHang(); ct.setGioHang(gio); ct.setBienThe(b); }
        ct.setSoLuong(tong);
        ctRepo.save(ct);
    }

    public void capNhat(Integer userId, Integer ctId, int soLuong) {
        ChiTietGioHang ct = cua(userId, ctId);
        kiemTra(ct.getBienThe().getId(), soLuong);
        ct.setSoLuong(soLuong);
    }

    public void xoa(Integer userId, Integer ctId) { ctRepo.delete(cua(userId, ctId)); }

    private ChiTietGioHang cua(Integer userId, Integer ctId) {
        return ctRepo.findByIdAndGioHang_NguoiDung_Id(ctId, userId)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy sản phẩm trong giỏ"));
    }
}
