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
public class DonHangService {
    private final DonHangRepository repo;
    private final GioHangService gioService;
    private final KhoService kho;
    private final KhuyenMaiService khuyenMaiService;
    private final KhuyenMaiRepository khuyenMaiRepo;
    private final SanPhamRepository sanPhamRepo;
    private final NguoiDungRepository nguoiDungRepo;
    private final ThongBaoService thongBao;
    private final LuuTruAnhService luuAnh;

    @Value("${app.phi-van-chuyen}") private long phiShip;
    @Value("${app.mien-phi-van-chuyen-tu}") private long mienPhiTu;

    public BigDecimal phiVanChuyen(BigDecimal tienHang) {
        return tienHang.compareTo(BigDecimal.valueOf(mienPhiTu)) >= 0 ? BigDecimal.ZERO : BigDecimal.valueOf(phiShip);
    }

    public DonHang datHang(Integer userId, DatHangDTO d, List<DongMua> dong, boolean tuGioHang) {
        if (dong.isEmpty()) throw new NghiepVuException("Giỏ hàng đang trống");
        NguoiDung nd = userId == null ? null : nguoiDungRepo.findById(userId).orElseThrow();
        DonHang don = new DonHang();
        don.setMaDon(taoMaDon());
        don.setNguoiDung(nd);
        don.setNguoiNhan(d.getNguoiNhan().trim()); don.setSoDienThoai(d.getSoDienThoai());
        don.setEmail(d.getEmail()); don.setDiaChiGiao(d.getDiaChiGiao()); don.setGhiChu(d.getGhiChu());

        BigDecimal tienHang = BigDecimal.ZERO;

        for (DongMua m : dong.stream().sorted(Comparator.comparing(DongMua::bienTheId)).toList()) {
            BienTheSanPham b = gioService.kiemTra(m.bienTheId(), m.soLuong());
            kho.thayDoi(b, -m.soLuong(), "BAN", "Đơn " + don.getMaDon(), nd);
            ChiTietDonHang ct = new ChiTietDonHang();
            ct.setDonHang(don); ct.setBienThe(b);
            ct.setTenSanPham(b.getSanPham().getTenSanPham());
            ct.setTenKichThuoc(b.getKichThuoc().getTenKichThuoc());
            ct.setTenMau(b.getMauSac().getTenMau());
            ct.setDonGia(b.getSanPham().getGiaThucTe());
            ct.setSoLuong(m.soLuong());
            ct.setThanhTien(ct.getDonGia().multiply(BigDecimal.valueOf(m.soLuong())));
            tienHang = tienHang.add(ct.getThanhTien());
            don.getChiTiet().add(ct);
        }
        BigDecimal giam = BigDecimal.ZERO;
        if (d.getMaGiamGia() != null && !d.getMaGiamGia().isBlank()) {
            if (nd == null) throw new NghiepVuException("Vui lòng đăng nhập để dùng mã giảm giá");
            KhuyenMai k = khuyenMaiService.kiemTra(d.getMaGiamGia(), tienHang);
            if (khuyenMaiRepo.suDung(k.getId()) == 0) throw new NghiepVuException("Mã giảm giá đã hết lượt");
            giam = khuyenMaiService.tinhGiam(k, tienHang);
            don.setKhuyenMai(k);
        }
        don.setTongTienHang(tienHang);
        don.setPhiVanChuyen(phiVanChuyen(tienHang));
        don.setTienGiam(giam);
        don.setTongThanhToan(tienHang.add(don.getPhiVanChuyen()).subtract(giam));

        ThanhToan tt = new ThanhToan();
        tt.setDonHang(don); tt.setPhuongThuc(PhuongThucTT.valueOf(d.getPhuongThuc())); tt.setSoTien(don.getTongThanhToan());
        don.setThanhToan(tt);
        VanChuyen vc = new VanChuyen();
        vc.setDonHang(don);
        don.setVanChuyen(vc);
        repo.save(don);

        if (tuGioHang && userId != null) {
            Set<Integer> daMua = new HashSet<>(dong.stream().map(DongMua::bienTheId).toList());
            gioService.danhSach(userId).stream().filter(c -> daMua.contains(c.getBienThe().getId()))
                    .toList().forEach(c -> gioService.xoa(userId, c.getId()));
        }
        thongBao.gui(nd, "Đặt hàng thành công", "Đơn " + don.getMaDon() + " đang chờ xác nhận.", "/donmua/" + don.getId());
        return don;
    }

    private String taoMaDon() {
        String chu = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        var r = new java.security.SecureRandom();
        StringBuilder sb = new StringBuilder("DH").append(LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyMMdd"))).append("-");
        for (int i = 0; i < 6; i++) sb.append(chu.charAt(r.nextInt(chu.length())));
        return sb.toString();
    }

    private DonHang khoa(Integer id) {
        return repo.khoaTheoId(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy đơn hàng"));
    }

    @Transactional(readOnly = true)
    public DonHang cuaKhach(Integer userId, Integer id) {
        return repo.findById(id).filter(d -> d.getNguoiDung() != null && d.getNguoiDung().getId().equals(userId))
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy đơn hàng"));
    }

    @Transactional(readOnly = true)
    public Optional<DonHang> traCuu(String maDon, String sdt) {
        if (maDon == null || sdt == null) return Optional.empty();
        return repo.findByMaDonIgnoreCase(maDon.trim()).filter(d -> d.getSoDienThoai().equals(sdt.trim()));
    }

    public void doiTrangThai(Integer id, TrangThaiDon moi, Integer nhanVienId, String donVi, String maVanDon) {
        DonHang d = khoa(id);
        chuyen(d, moi, nguoiDungRepo.findById(nhanVienId).orElseThrow(), donVi, maVanDon);
    }

    public void khachHuy(Integer userId, Integer id) {
        DonHang d = khoa(id);
        if (d.getNguoiDung() == null || !d.getNguoiDung().getId().equals(userId))
            throw new KhongTimThayException("Không tìm thấy đơn hàng");
        if (d.getTrangThai() != TrangThaiDon.CHO_XAC_NHAN)
            throw new NghiepVuException("Chỉ hủy được đơn đang chờ xác nhận");
        chuyen(d, TrangThaiDon.DA_HUY, d.getNguoiDung(), null, null);
    }

    private void chuyen(DonHang d, TrangThaiDon moi, NguoiDung nguoi, String donVi, String maVanDon) {
        boolean quayLai = moi == d.getTrangThai().truoc();
        if (!quayLai && !d.getTrangThai().tiepTheo().contains(moi))
            throw new NghiepVuException("Không thể chuyển từ \"" + d.getTrangThai().getNhan() + "\" sang \"" + moi.getNhan() + "\"");
        ThanhToan tt = d.getThanhToan();
        VanChuyen vc = d.getVanChuyen();
        LocalDateTime nay = LocalDateTime.now();
        if (quayLai) {
            if (d.getTrangThai() == TrangThaiDon.DANG_GIAO) {
                vc.setTrangThai("CHO_LAY_HANG"); vc.setNgayGui(null); vc.setNgayGiaoDuKien(null);
                vc.setDonViVanChuyen(null); vc.setMaVanDon(null);
            }
        } else if (moi == TrangThaiDon.DANG_GIAO) {
            if (tt.getPhuongThuc() == PhuongThucTT.CHUYEN_KHOAN && tt.getTrangThai() != TrangThaiTT.DA_THANH_TOAN)
                throw new NghiepVuException("Đơn chuyển khoản phải được xác nhận đã nhận tiền trước khi giao");
            vc.setTrangThai("DANG_GIAO"); vc.setNgayGui(nay); vc.setNgayGiaoDuKien(nay.plusDays(3));
            vc.setDonViVanChuyen(donVi == null || donVi.isBlank() ? "Giao hàng nội bộ" : donVi);
            vc.setMaVanDon(maVanDon);
        } else if (moi == TrangThaiDon.DA_GIAO) {
            vc.setTrangThai("DA_GIAO"); vc.setNgayGiaoThucTe(nay);
            if (tt.getTrangThai() != TrangThaiTT.DA_THANH_TOAN) { tt.setTrangThai(TrangThaiTT.DA_THANH_TOAN); tt.setNgayThanhToan(nay); }
            d.getChiTiet().forEach(c -> sanPhamRepo.congDaBan(c.getBienThe().getSanPham().getId(), c.getSoLuong()));
        } else if (moi == TrangThaiDon.DA_HUY) {
            d.getChiTiet().forEach(c -> kho.thayDoi(c.getBienThe(), c.getSoLuong(), "HOANKHO", "Hủy đơn " + d.getMaDon(), nguoi));
            if (d.getKhuyenMai() != null) khuyenMaiRepo.hoanLai(d.getKhuyenMai().getId());
            boolean daTra = tt.getTrangThai() == TrangThaiTT.DA_THANH_TOAN;
            tt.setTrangThai(daTra ? TrangThaiTT.CHO_HOAN_TIEN : TrangThaiTT.DA_HUY);
            vc.setTrangThai("DA_HUY");
        }
        d.setTrangThai(moi);
        d.setNgayCapNhat(nay);
        thongBao.gui(d.getNguoiDung(), "Cập nhật đơn hàng", "Đơn " + d.getMaDon() + (quayLai ? " được đưa về: " : ": ") + moi.getNhan(), "/donmua/" + d.getId());
    }

    public void guiChungTu(Integer userId, Integer id, String ma, org.springframework.web.multipart.MultipartFile anh) {
        DonHang d = khoa(id);
        if (d.getNguoiDung() == null || !d.getNguoiDung().getId().equals(userId))
            throw new KhongTimThayException("Không tìm thấy đơn hàng");
        ghiChungTu(d, ma, anh);
    }

    public void guiChungTuTheoMa(String maDon, String ma, org.springframework.web.multipart.MultipartFile anh) {
        Integer id = repo.findByMaDonIgnoreCase(maDon == null ? "" : maDon.trim())
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy đơn hàng")).getId();
        ghiChungTu(khoa(id), ma, anh);
    }

    private void ghiChungTu(DonHang d, String ma, org.springframework.web.multipart.MultipartFile anh) {
        ThanhToan tt = d.getThanhToan();
        if (d.getTrangThai() == TrangThaiDon.DA_HUY || tt.getPhuongThuc() != PhuongThucTT.CHUYEN_KHOAN
                || (tt.getTrangThai() != TrangThaiTT.CHUA_THANH_TOAN && tt.getTrangThai() != TrangThaiTT.CHO_XAC_NHAN))
            throw new NghiepVuException("Đơn hàng không ở trạng thái chờ chuyển khoản");
        if (ma != null && ma.length() > 100) throw new NghiepVuException("Mã giao dịch tối đa 100 ký tự");
        String moi = luuAnh.luuChungTu(anh);
        String cu = tt.getAnhChungTu();
        tt.setAnhChungTu(moi);
        if (ma != null && !ma.isBlank()) tt.setMaGiaoDich(ma.trim());
        tt.setTrangThai(TrangThaiTT.CHO_XAC_NHAN);
        if (cu != null) luuAnh.xoaChungTu(cu);
    }

    public void xacNhanTien(Integer id) {
        DonHang d = khoa(id);
        ThanhToan tt = d.getThanhToan();
        if (tt.getTrangThai() == TrangThaiTT.CHO_HOAN_TIEN) tt.setTrangThai(TrangThaiTT.DA_HOAN_TIEN);
        else if (tt.getPhuongThuc() == PhuongThucTT.CHUYEN_KHOAN && d.getTrangThai() != TrangThaiDon.DA_HUY
                && (tt.getTrangThai() == TrangThaiTT.CHUA_THANH_TOAN || tt.getTrangThai() == TrangThaiTT.CHO_XAC_NHAN)) {
            tt.setTrangThai(TrangThaiTT.DA_THANH_TOAN); tt.setNgayThanhToan(LocalDateTime.now());
        } else throw new NghiepVuException("Không có khoản tiền cần xác nhận");
        thongBao.gui(d.getNguoiDung(), "Cập nhật thanh toán", "Đơn " + d.getMaDon() + ": " + tt.getTrangThai().getNhan(), "/donmua/" + d.getId());
    }
}
