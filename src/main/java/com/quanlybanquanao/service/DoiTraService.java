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
public class DoiTraService {
    private final DoiTraRepository repo;
    private final DonHangRepository donRepo;
    private final NguoiDungRepository nguoiDungRepo;
    private final SanPhamRepository sanPhamRepo;
    private final KhoService kho;
    private final ThongBaoService thongBao;

    @Value("${app.so-ngay-doi-tra}") private int soNgay;

    public boolean coTheYeuCau(DonHang d) {
        return d.getTrangThai() == TrangThaiDon.DA_GIAO && d.getVanChuyen() != null
                && d.getVanChuyen().getNgayGiaoThucTe() != null
                && d.getVanChuyen().getNgayGiaoThucTe().isAfter(LocalDateTime.now().minusDays(soNgay))
                && !repo.existsByDonHang_IdAndTrangThaiIn(d.getId(),
                    List.of(TrangThaiDoiTra.CHO_XU_LY, TrangThaiDoiTra.DA_DUYET, TrangThaiDoiTra.HOAN_TAT));
    }

    public void tao(Integer userId, Integer donId, String loai, String lyDo) {
        DonHang d = donRepo.khoaTheoId(donId)
                .filter(x -> x.getNguoiDung() != null && x.getNguoiDung().getId().equals(userId))
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy đơn hàng"));
        if (!coTheYeuCau(d)) throw new NghiepVuException("Đơn hàng không đủ điều kiện đổi trả");
        if (!List.of("DOI", "TRA").contains(loai) || lyDo == null || lyDo.isBlank() || lyDo.length() > 1000)
            throw new NghiepVuException("Vui lòng chọn loại yêu cầu và nhập lý do");
        DoiTra y = new DoiTra();
        y.setDonHang(d); y.setNguoiDung(d.getNguoiDung()); y.setLoaiYeuCau(loai); y.setLyDo(lyDo.trim());
        repo.save(y);
    }

    public void xuLy(Integer id, TrangThaiDoiTra moi, String phanHoi, Integer nhanVienId) {
        Integer donId = repo.findById(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy yêu cầu"))
                .getDonHang().getId();
        DonHang d = donRepo.khoaTheoId(donId).orElseThrow();
        DoiTra y = repo.findById(id).orElseThrow();
        boolean hopLe = (y.getTrangThai() == TrangThaiDoiTra.CHO_XU_LY && (moi == TrangThaiDoiTra.DA_DUYET || moi == TrangThaiDoiTra.TU_CHOI))
                || (y.getTrangThai() == TrangThaiDoiTra.DA_DUYET && moi == TrangThaiDoiTra.HOAN_TAT);
        if (!hopLe) throw new NghiepVuException("Trạng thái xử lý không hợp lệ");
        if (moi == TrangThaiDoiTra.HOAN_TAT && "TRA".equals(y.getLoaiYeuCau())) {
            NguoiDung nv = nguoiDungRepo.findById(nhanVienId).orElseThrow();
            d.getChiTiet().forEach(c -> {
                kho.thayDoi(c.getBienThe(), c.getSoLuong(), "HOANKHO", "Trả hàng đơn " + d.getMaDon(), nv);
                sanPhamRepo.congDaBan(c.getBienThe().getSanPham().getId(), -c.getSoLuong());
            });
            d.setTrangThai(TrangThaiDon.DA_TRA_HANG);
            d.setNgayCapNhat(LocalDateTime.now());
            d.getThanhToan().setTrangThai(TrangThaiTT.CHO_HOAN_TIEN);
        }
        y.setTrangThai(moi);
        y.setPhanHoi(phanHoi);
        thongBao.gui(y.getNguoiDung(), "Yêu cầu đổi trả", "Đơn " + d.getMaDon() + ": " + moi.getNhan()
                + (phanHoi == null || phanHoi.isBlank() ? "" : " - " + phanHoi), "/donmua/" + d.getId());
    }
}
