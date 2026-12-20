package com.quanlybanquanao.service;

import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.repository.*;
import com.quanlybanquanao.util.VanBanUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service @RequiredArgsConstructor
public class GoiYSanPhamService {
    private final SanPhamRepository sanPhamRepo;
    private final MauSacRepository mauRepo;

    public record YeuCau(String gioiTinh, Long nganSach, String loai, String tenDanhMuc, String mau, String cau) {}
    public record KetQua(List<SanPham> sanPham, long tongTien) {}

    public YeuCau phanTich(String cauHoi) {
        String coDau = VanBanUtil.tachTu(cauHoi);
        String kd = VanBanUtil.tachTu(VanBanUtil.boDau(cauHoi));
        String gt = null;
        if (VanBanUtil.coTu(coDau, "nữ", "nu", "con gái", "bạn gái", "phụ nữ")) gt = "NU";
        else if (VanBanUtil.coTu(coDau, "nam", "con trai", "bạn trai", "đàn ông")) gt = "NAM";
        String loai = null;
        if (VanBanUtil.coTu(kd, "ao khoac", "blazer")) loai = "KHOAC";
        else if (VanBanUtil.coTu(coDau, "váy", "đầm", "chân váy")) loai = "VAY";
        else if (VanBanUtil.coTu(coDau, "quần", "quan jean", "quan short")) loai = "QUAN";
        else if (VanBanUtil.coTu(coDau, "áo")) loai = "AO";
        String dm = null;
        for (String t : new String[]{"ao so mi", "ao thun", "quan short"}) if (kd.contains(" " + t + " ")) dm = t;
        String mau = null;
        for (MauSac m : mauRepo.findAll()) {
            String ten = m.getTenMau().toLowerCase(Locale.ROOT);
            if (VanBanUtil.coTu(coDau, "màu " + ten) || (ten.contains(" ") && VanBanUtil.coTu(coDau, ten))
                    || (List.of("đen", "trắng", "đỏ", "hồng", "xám", "nâu").contains(ten) && VanBanUtil.coTu(coDau, ten)))
                mau = m.getTenMau();
        }
        return new YeuCau(gt, VanBanUtil.docNganSach(cauHoi), loai, dm, mau, cauHoi);
    }

    private List<SanPham> ungVien(YeuCau y) {
        return sanPhamRepo.dangBan().stream()
                .filter(s -> y.gioiTinh() == null || s.getGioiTinh().equals(y.gioiTinh()) || s.getGioiTinh().equals("UNISEX"))
                .filter(s -> conHang(s, y.mau()))
                .sorted(Comparator.<SanPham>comparingInt(s -> diem(s, y)).reversed()
                        .thenComparing(Comparator.comparingInt(SanPham::getDaBan).reversed()))
                .toList();
    }

    private boolean conHang(SanPham s, String mau) {
        return s.getBienThe().stream().anyMatch(b -> b.isHoatDong() && b.getSoLuongTon() > 0
                && (mau == null || b.getMauSac().getTenMau().equals(mau)));
    }

    private int diem(SanPham s, YeuCau y) {
        String q = VanBanUtil.tachTu(VanBanUtil.boDau(y.cau()));
        int d = 0;
        for (String nguon : new String[]{s.getHoanCanh(), s.getPhongCach()}) {
            if (nguon == null) continue;
            for (String t : nguon.split(",")) if (q.contains(VanBanUtil.tachTu(VanBanUtil.boDau(t)))) d += 3;
        }
        if (y.gioiTinh() != null && s.getGioiTinh().equals(y.gioiTinh())) d += 1;
        return d;
    }

    public KetQua timSanPham(YeuCau y) {
        String q = VanBanUtil.tachTu(VanBanUtil.boDau(y.cau()));
        List<SanPham> ds = ungVien(y).stream()
                .filter(s -> y.loai() == null || s.getDanhMuc().getLoaiTrangPhuc().equals(y.loai()))
                .filter(s -> y.tenDanhMuc() == null || VanBanUtil.boDau(s.getDanhMuc().getTenDanhMuc()).equals(y.tenDanhMuc()))
                .filter(s -> y.nganSach() == null || s.getGiaThucTe().longValue() <= y.nganSach())
                .filter(s -> y.loai() != null || y.mau() != null || y.nganSach() != null || y.gioiTinh() != null
                        || diem(s, y) > 0 || q.contains(VanBanUtil.tachTu(VanBanUtil.boDau(s.getTenSanPham()))))
                .limit(4).toList();
        return new KetQua(ds, ds.stream().mapToLong(s -> s.getGiaThucTe().longValue()).sum());
    }

    public KetQua phoiDo(YeuCau y) {
        List<SanPham> uv = ungVien(new YeuCau(y.gioiTinh(), y.nganSach(), null, null, null, y.cau()));
        long toiDa = y.nganSach() == null ? Long.MAX_VALUE : y.nganSach();
        List<SanPham> ao = uv.stream().filter(s -> loai(s).equals("AO")).limit(6).toList();
        List<SanPham> duoi = uv.stream().filter(s -> loai(s).equals("QUAN") || laChanVay(s))
                .filter(s -> !("NAM".equals(y.gioiTinh()) && laChanVay(s))).limit(6).toList();
        List<List<SanPham>> bo = new ArrayList<>();
        for (SanPham a : ao) for (SanPham d : duoi)
            if (hopGioiTinh(a, d)) bo.add(List.of(a, d));
        if (!"NAM".equals(y.gioiTinh()))
            uv.stream().filter(s -> loai(s).equals("VAY") && !laChanVay(s)).limit(4).forEach(s -> bo.add(List.of(s)));

        Optional<List<SanPham>> tot = bo.stream().filter(b -> tong(b) <= toiDa)
                .max(Comparator.comparingDouble((List<SanPham> b) -> b.stream().mapToInt(s -> diem(s, y)
                        + (y.mau() != null && conHang(s, y.mau()) ? 2 : 0)).average().orElse(0))
                        .thenComparingInt(List::size));
        if (tot.isEmpty()) return new KetQua(List.of(), 0);
        List<SanPham> kq = new ArrayList<>(tot.get());
        uv.stream().filter(s -> loai(s).equals("KHOAC") && diem(s, y) >= 3 && tong(kq) + s.getGiaThucTe().longValue() <= toiDa)
                .filter(s -> kq.stream().allMatch(x -> hopGioiTinh(x, s))).findFirst().ifPresent(kq::add);
        return new KetQua(kq, tong(kq));
    }

    private boolean hopGioiTinh(SanPham a, SanPham b) {
        return a.getGioiTinh().equals("UNISEX") || b.getGioiTinh().equals("UNISEX") || a.getGioiTinh().equals(b.getGioiTinh());
    }
    private String loai(SanPham s) { return s.getDanhMuc().getLoaiTrangPhuc(); }
    private boolean laChanVay(SanPham s) { return VanBanUtil.boDau(s.getTenSanPham()).startsWith("chan vay"); }
    private long tong(List<SanPham> ds) { return ds.stream().mapToLong(s -> s.getGiaThucTe().longValue()).sum(); }
}
