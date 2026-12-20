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
public class NguoiDungService {
    private final NguoiDungRepository repo;
    private final VaiTroRepository vaiTroRepo;
    private final DiaChiRepository diaChiRepo;
    private final org.springframework.security.crypto.password.PasswordEncoder maHoa;

    public NguoiDung lay(Integer id) {
        return repo.findById(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy người dùng"));
    }

    public NguoiDung dangKy(DangKyDTO d) {
        if (!d.getMatKhau().equals(d.getNhapLaiMatKhau())) throw new NghiepVuException("Mật khẩu nhập lại không khớp");
        return tao(d.getHoTen(), d.getEmail(), d.getSoDienThoai(), d.getMatKhau(), "KHACHHANG");
    }

    public NguoiDung tao(String hoTen, String email, String sdt, String matKhau, String maVaiTro) {
        if (hoTen == null || hoTen.isBlank() || email == null || !email.contains("@"))
            throw new NghiepVuException("Họ tên hoặc email không hợp lệ");
        kiemTraMatKhau(matKhau);
        String e = email.trim().toLowerCase(Locale.ROOT);
        if (repo.existsByEmailIgnoreCase(e)) throw new NghiepVuException("Email đã được sử dụng");
        NguoiDung n = new NguoiDung();
        n.setHoTen(hoTen.trim()); n.setEmail(e); n.setSoDienThoai(sdt);
        n.setMatKhau(maHoa.encode(matKhau));
        n.setVaiTro(vaiTro(maVaiTro));
        return repo.save(n);
    }

    private VaiTro vaiTro(String ma) {
        return vaiTroRepo.findByMaVaiTro(ma).orElseThrow(() -> new NghiepVuException("Vai trò không hợp lệ"));
    }

    private void kiemTraMatKhau(String mk) {
        if (mk == null || mk.length() < 8 || mk.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new NghiepVuException("Mật khẩu từ 8 ký tự và không quá 72 byte");
    }

    public void capNhatHoSo(Integer id, HoSoDTO d) {
        NguoiDung n = lay(id);
        n.setHoTen(d.getHoTen().trim()); n.setSoDienThoai(d.getSoDienThoai());
        n.setGioiTinh(d.getGioiTinh() == null || d.getGioiTinh().isBlank() ? null : d.getGioiTinh());
    }

    public void doiMatKhau(Integer id, DoiMatKhauDTO d) {
        NguoiDung n = lay(id);
        if (!maHoa.matches(d.getMatKhauCu(), n.getMatKhau())) throw new NghiepVuException("Mật khẩu hiện tại không đúng");
        if (!d.getMatKhauMoi().equals(d.getNhapLai())) throw new NghiepVuException("Mật khẩu nhập lại không khớp");
        kiemTraMatKhau(d.getMatKhauMoi());
        n.setMatKhau(maHoa.encode(d.getMatKhauMoi()));
    }

    public void quanTriCapNhat(Integer adminId, Integer id, String maVaiTro, boolean hoatDong,
                               boolean quanLyKhach, String matKhauMoi) {
        NguoiDung n = lay(id);
        if (adminId.equals(id) && (!hoatDong || !"ADMIN".equals(maVaiTro)))
            throw new NghiepVuException("Bạn không thể tự khóa hoặc hạ quyền tài khoản của mình");
        n.setVaiTro(vaiTro(maVaiTro));
        n.setHoatDong(hoatDong); n.setQuanLyKhachHang(quanLyKhach);
        if (matKhauMoi != null && !matKhauMoi.isBlank()) { kiemTraMatKhau(matKhauMoi); n.setMatKhau(maHoa.encode(matKhauMoi)); }
    }

    public List<DiaChi> diaChi(Integer userId) { return diaChiRepo.findByNguoiDung_IdOrderByMacDinhDescIdDesc(userId); }

    public DiaChi layDiaChi(Integer userId, Integer id) {
        return diaChiRepo.findByIdAndNguoiDung_Id(id, userId)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy địa chỉ"));
    }

    public void luuDiaChi(Integer userId, DiaChiDTO d) {
        DiaChi dc = d.getId() == null ? new DiaChi() : layDiaChi(userId, d.getId());
        if (d.getId() == null) dc.setNguoiDung(lay(userId));
        boolean dauTien = diaChi(userId).isEmpty();
        if (d.isMacDinh()) diaChi(userId).forEach(x -> x.setMacDinh(false));
        dc.setNguoiNhan(d.getNguoiNhan()); dc.setSoDienThoai(d.getSoDienThoai());
        dc.setDiaChiChiTiet(d.getDiaChiChiTiet()); dc.setPhuongXa(d.getPhuongXa()); dc.setTinhThanh(d.getTinhThanh());
        dc.setMacDinh(d.isMacDinh() || dauTien);
        diaChiRepo.save(dc);
    }

    public void xoaDiaChi(Integer userId, Integer id) { diaChiRepo.delete(layDiaChi(userId, id)); }
}
