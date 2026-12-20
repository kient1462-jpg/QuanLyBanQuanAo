package com.quanlybanquanao.service;

import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.entity.Loai.*;
import com.quanlybanquanao.exception.*;
import com.quanlybanquanao.repository.*;
import com.quanlybanquanao.util.VanBanUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class HoTroService {
    private final YeuCauHoTroRepository repo;
    private final PhienTroChuyenRepository phienRepo;
    private final TinNhanChatRepository tinRepo;
    private final NguoiDungRepository nguoiDungRepo;
    private final ThongBaoService thongBao;

    public void luuTin(PhienTroChuyen p, NguoiGui ai, String noiDung, String sanPham) {
        TinNhanChat t = new TinNhanChat();
        t.setPhien(p); t.setNguoiGui(ai); t.setNoiDung(noiDung); t.setDanhSachSanPham(sanPham);
        tinRepo.save(t);
    }

    public void doiTrangThaiPhien(Integer phienId, TrangThaiPhien tt) {
        PhienTroChuyen p = phienRepo.findById(phienId).orElseThrow();
        p.setTrangThai(tt); p.setNgayCapNhat(LocalDateTime.now());
    }

    public void taoYeuCau(Integer phienId, String tomTat, boolean uuTienCao) {
        PhienTroChuyen p = phienRepo.findById(phienId).orElseThrow();
        if (repo.findTopByPhien_IdAndTrangThaiNot(phienId, TrangThaiHoTro.DA_XONG).isEmpty()) {
            YeuCauHoTro y = new YeuCauHoTro();
            y.setPhien(p); y.setTomTat(VanBanUtil.catNgan(tomTat, 2000));
            y.setMucDoUuTien(uuTienCao ? "CAO" : "THUONG");
            repo.save(y);
        }
        p.setTrangThai(TrangThaiPhien.CHO_NHAN_VIEN); p.setNgayCapNhat(LocalDateTime.now());
    }

    public YeuCauHoTro lay(Integer id) {
        return repo.findById(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy yêu cầu hỗ trợ"));
    }

    public void tiepNhan(Integer id, Integer nvId) {
        YeuCauHoTro y = lay(id);
        if (y.getTrangThai() != TrangThaiHoTro.MOI) throw new NghiepVuException("Yêu cầu đã được tiếp nhận hoặc đã đóng");
        NguoiDung nv = nguoiDungRepo.findById(nvId).orElseThrow();
        y.setNhanVien(nv); y.setTrangThai(TrangThaiHoTro.DANG_XU_LY); y.setNgayCapNhat(LocalDateTime.now());
        y.getPhien().setTrangThai(TrangThaiPhien.NHAN_VIEN_HO_TRO);
        luuTin(y.getPhien(), NguoiGui.HETHONG, "Nhân viên " + nv.getHoTen() + " đã tham gia hỗ trợ.", null);
    }

    private YeuCauHoTro cuaToi(Integer id, Integer nvId) {
        YeuCauHoTro y = lay(id);
        if (y.getTrangThai() != TrangThaiHoTro.DANG_XU_LY || y.getNhanVien() == null || !y.getNhanVien().getId().equals(nvId))
            throw new NghiepVuException("Bạn cần tiếp nhận yêu cầu này trước (hoặc yêu cầu thuộc nhân viên khác)");
        return y;
    }

    public void phanHoi(Integer id, Integer nvId, String noiDung) {
        if (noiDung == null || noiDung.isBlank() || noiDung.length() > 2000) throw new NghiepVuException("Nội dung từ 1 đến 2000 ký tự");
        YeuCauHoTro y = cuaToi(id, nvId);
        luuTin(y.getPhien(), NguoiGui.NHANVIEN, noiDung.trim(), null);
        y.setNgayCapNhat(LocalDateTime.now());
        thongBao.gui(y.getPhien().getNguoiDung(), "Nhân viên đã phản hồi", "Mở khung chat để xem phản hồi.", null);
    }

    public void dong(Integer id, Integer nvId) {
        YeuCauHoTro y = cuaToi(id, nvId);
        y.setTrangThai(TrangThaiHoTro.DA_XONG); y.setNgayCapNhat(LocalDateTime.now());
        y.getPhien().setTrangThai(TrangThaiPhien.AI);
        luuTin(y.getPhien(), NguoiGui.HETHONG, "Phiên hỗ trợ đã kết thúc. Trợ lý AI tiếp tục hỗ trợ bạn.", null);
    }
}
