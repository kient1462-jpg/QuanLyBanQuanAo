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

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class BaoCaoService {
    private final DonHangRepository donRepo;
    private final SanPhamRepository sanPhamRepo;
    private final NguoiDungRepository nguoiDungRepo;
    private final YeuCauHoTroRepository hoTroRepo;

    public record BaoCao(BigDecimal tongDoanhThu, long donChoXacNhan, long soKhach, long hoTroMoi,
                         Map<String, Long> theoTrangThai, List<SanPham> banChay, LocDoanhThu.KetQua loc) {}

    public BaoCao lapBaoCao(String nhom, String tuNgay, String denNgay) {
        var khoang = LocDoanhThu.xacDinh(nhom, tuNgay, denNgay, LocalDate.now());
        List<DonHang> daGiao = donRepo.findByTrangThaiKemVanChuyen(TrangThaiDon.DA_GIAO);
        BigDecimal tong = BigDecimal.ZERO;
        List<LocDoanhThu.GiaoDich> gd = new ArrayList<>();
        for (DonHang d : daGiao) {
            tong = tong.add(d.getTongThanhToan());
            LocalDateTime luc = d.getVanChuyen() != null && d.getVanChuyen().getNgayGiaoThucTe() != null
                    ? d.getVanChuyen().getNgayGiaoThucTe() : d.getNgayCapNhat();
            gd.add(new LocDoanhThu.GiaoDich(luc, d.getTongThanhToan()));
        }
        Map<String, Long> tt = new LinkedHashMap<>();
        for (TrangThaiDon t : TrangThaiDon.values()) tt.put(t.getNhan(), donRepo.countByTrangThai(t));
        return new BaoCao(tong, donRepo.countByTrangThai(TrangThaiDon.CHO_XAC_NHAN),
                nguoiDungRepo.countByVaiTro_MaVaiTro("KHACHHANG"), hoTroRepo.countByTrangThai(TrangThaiHoTro.MOI), tt,
                sanPhamRepo.findAll().stream().filter(s -> s.getDaBan() > 0)
                        .sorted(Comparator.comparingInt(SanPham::getDaBan).reversed()).limit(5).toList(),
                LocDoanhThu.tinh(khoang, gd));
    }
}
