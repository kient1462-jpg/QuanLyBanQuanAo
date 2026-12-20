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
public class SanPhamService {
    private final SanPhamRepository repo;
    private final DanhMucRepository danhMucRepo;
    private final ThuongHieuRepository thuongHieuRepo;
    private final HinhAnhSanPhamRepository anhRepo;
    private final BienTheSanPhamRepository bienTheRepo;
    private final KichThuocRepository kichThuocRepo;
    private final MauSacRepository mauRepo;
    private final KhoService kho;
    private final LuuTruAnhService luuAnh;

    public SanPham lay(Integer id) {
        return repo.findById(id).orElseThrow(() -> new KhongTimThayException("Không tìm thấy sản phẩm"));
    }

    @Transactional(readOnly = true)
    public SanPham layDangBan(Integer id) {
        SanPham s = lay(id);
        if (!s.isHoatDong() || !s.getDanhMuc().isHoatDong() || !s.getThuongHieu().isHoatDong())
            throw new KhongTimThayException("Sản phẩm đã ngừng bán");
        return s;
    }

    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<SanPham> timKiem(BoLocDTO loc, int trang) {
        org.springframework.data.jpa.domain.Specification<SanPham> dk = (root, q, cb) -> {
            List<jakarta.persistence.criteria.Predicate> p = new ArrayList<>();
            p.add(cb.isTrue(root.get("hoatDong")));
            p.add(cb.isTrue(root.get("danhMuc").get("hoatDong")));
            p.add(cb.isTrue(root.get("thuongHieu").get("hoatDong")));
            if (loc.getTuKhoa() != null && !loc.getTuKhoa().isBlank())
                p.add(cb.like(cb.lower(root.get("tenSanPham")), "%" + loc.getTuKhoa().trim().toLowerCase() + "%"));
            if (loc.getDanhMuc() != null) p.add(cb.equal(root.get("danhMuc").get("id"), loc.getDanhMuc()));
            if (loc.getGioiTinh() != null && !loc.getGioiTinh().isBlank())
                p.add(root.<String>get("gioiTinh").in(loc.getGioiTinh(), "UNISEX"));
            var gia = cb.<BigDecimal>coalesce(root.<BigDecimal>get("giaKhuyenMai"), root.<BigDecimal>get("giaBan"));
            if (loc.getGiaTu() != null) p.add(cb.greaterThanOrEqualTo(gia, BigDecimal.valueOf(loc.getGiaTu())));
            if (loc.getGiaDen() != null) p.add(cb.lessThanOrEqualTo(gia, BigDecimal.valueOf(loc.getGiaDen())));
            boolean coSize = loc.getKichThuoc() != null && !loc.getKichThuoc().isBlank();
            if (loc.getMau() != null || coSize) {
                var sub = q.subquery(Integer.class);
                var b = sub.from(BienTheSanPham.class);
                List<jakarta.persistence.criteria.Predicate> bp = new ArrayList<>();
                bp.add(cb.equal(b.get("sanPham"), root));
                bp.add(cb.greaterThan(b.<Integer>get("soLuongTon"), 0));
                bp.add(cb.isTrue(b.get("hoatDong")));
                if (loc.getMau() != null) bp.add(cb.equal(b.get("mauSac").get("id"), loc.getMau()));
                if (coSize) bp.add(cb.equal(b.get("kichThuoc").get("tenKichThuoc"), loc.getKichThuoc()));
                sub.select(b.get("id")).where(bp.toArray(new jakarta.persistence.criteria.Predicate[0]));
                p.add(cb.exists(sub));
            }
            if (q.getResultType() != Long.class && q.getResultType() != long.class) {
                var thuTu = switch (String.valueOf(loc.getSapXep())) {
                    case "giatang" -> cb.asc(gia);
                    case "giagiam" -> cb.desc(gia);
                    case "banchay" -> cb.desc(root.get("daBan"));
                    default -> cb.desc(root.get("ngayTao"));
                };
                q.orderBy(thuTu, cb.desc(root.get("id")));
            }
            return cb.and(p.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return repo.findAll(dk, org.springframework.data.domain.PageRequest.of(Math.max(0, trang), 12));
    }

    public SanPham luu(SanPhamDTO d) {
        if (d.getGiaKhuyenMai() != null && d.getGiaKhuyenMai().compareTo(d.getGiaBan()) >= 0)
            throw new NghiepVuException("Giá khuyến mãi phải nhỏ hơn giá bán");
        SanPham s = d.getId() == null ? new SanPham() : lay(d.getId());
        DanhMuc dm = danhMucRepo.findById(d.getDanhMucId()).orElseThrow(() -> new NghiepVuException("Danh mục không tồn tại"));
        if (d.getId() != null && !dm.getLoaiTrangPhuc().equals(s.getDanhMuc().getLoaiTrangPhuc())
                && !bienTheRepo.theoSanPham(d.getId()).isEmpty())
            throw new NghiepVuException("Không thể chuyển sang danh mục dùng bảng size khác khi đã có phân loại");
        s.setDanhMuc(dm);
        s.setThuongHieu(thuongHieuRepo.findById(d.getThuongHieuId()).orElseThrow(() -> new NghiepVuException("Thương hiệu không tồn tại")));
        s.setTenSanPham(d.getTenSanPham().trim()); s.setMoTa(d.getMoTa()); s.setGioiTinh(d.getGioiTinh());
        s.setPhongCach(d.getPhongCach()); s.setHoanCanh(d.getHoanCanh()); s.setChatLieu(d.getChatLieu());
        s.setFormDang(d.getFormDang()); s.setGiaBan(d.getGiaBan()); s.setGiaKhuyenMai(d.getGiaKhuyenMai());
        s.setNoiBat(d.isNoiBat()); s.setHoatDong(d.isHoatDong());
        return repo.save(s);
    }

    public void doiHienThi(Integer id) { SanPham s = lay(id); s.setHoatDong(!s.isHoatDong()); }

    public void themAnh(Integer id, org.springframework.web.multipart.MultipartFile f) {
        SanPham s = lay(id);
        int so = anhRepo.findBySanPham_IdOrderByThuTuAscIdAsc(id).size();
        HinhAnhSanPham a = new HinhAnhSanPham();
        a.setSanPham(s); a.setDuongDan(luuAnh.luu(f)); a.setLaAnhChinh(so == 0); a.setThuTu(so);
        anhRepo.save(a);
    }

    public void anhChinh(Integer spId, Integer anhId) {
        var ds = anhRepo.findBySanPham_IdOrderByThuTuAscIdAsc(spId);
        if (ds.stream().noneMatch(a -> a.getId().equals(anhId))) throw new KhongTimThayException("Không tìm thấy ảnh");
        ds.forEach(a -> a.setLaAnhChinh(a.getId().equals(anhId)));
    }

    public void xoaAnh(Integer spId, Integer anhId) {
        anhRepo.findById(anhId).filter(a -> a.getSanPham().getId().equals(spId)).ifPresent(anhRepo::delete);
    }

    public void themBienThe(Integer spId, Integer kichThuocId, Integer mauId, int tonDau, NguoiDung nguoi) {
        SanPham s = lay(spId);
        KichThuoc k = kichThuocRepo.findById(kichThuocId).orElseThrow(() -> new NghiepVuException("Chọn kích thước"));
        MauSac m = mauRepo.findById(mauId).orElseThrow(() -> new NghiepVuException("Chọn màu"));
        if (!k.getLoaiTrangPhuc().equals(s.getDanhMuc().getLoaiTrangPhuc()))
            throw new NghiepVuException("Kích thước không thuộc bảng size của danh mục này");
        if (bienTheRepo.existsBySanPham_IdAndKichThuoc_IdAndMauSac_Id(spId, kichThuocId, mauId))
            throw new NghiepVuException("Phân loại này đã tồn tại");
        if (tonDau < 0) throw new NghiepVuException("Tồn kho không được âm");
        BienTheSanPham b = new BienTheSanPham();
        b.setSanPham(s); b.setKichThuoc(k); b.setMauSac(m);
        b.setMaSKU(String.format("SP%02d-%02d-%02d", spId, kichThuocId, mauId));
        bienTheRepo.saveAndFlush(b);
        if (tonDau > 0) kho.thayDoi(b, tonDau, "NHAP", "Nhập kho ban đầu", nguoi);
    }

    public void doiTrangThaiBienThe(Integer spId, Integer id) {
        BienTheSanPham b = bienTheRepo.findById(id).filter(x -> x.getSanPham().getId().equals(spId))
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy phân loại"));
        b.setHoatDong(!b.isHoatDong());
    }
}
