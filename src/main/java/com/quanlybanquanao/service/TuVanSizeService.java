package com.quanlybanquanao.service;

import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.repository.*;
import com.quanlybanquanao.util.TinhSize;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service @RequiredArgsConstructor
public class TuVanSizeService {
    private final KichThuocRepository kichThuocRepo;
    private final SanPhamRepository sanPhamRepo;

    public String tuVan(Integer sanPhamId, String loai, TinhSize.SoDo soDo, String kieuMac) {
        SanPham sp = sanPhamId == null ? null : sanPhamRepo.findById(sanPhamId).filter(SanPham::isHoatDong).orElse(null);
        String l = sp != null ? sp.getDanhMuc().getLoaiTrangPhuc() : (loai == null ? "AO" : loai);
        List<KichThuoc> bang = new ArrayList<>(kichThuocRepo.findByLoaiTrangPhucOrderByThuTu(l));
        if (sp != null) {
            Set<Integer> co = new HashSet<>();
            sp.getBienThe().stream().filter(BienTheSanPham::isHoatDong).forEach(b -> co.add(b.getKichThuoc().getId()));
            bang.removeIf(k -> !co.contains(k.getId()));
        }
        if (bang.isEmpty()) return "Hiện chưa có bảng size cho loại sản phẩm này. Bạn có thể yêu cầu gặp nhân viên để được tư vấn.";

        String kieu = kieuMac == null ? "VUA" : kieuMac;
        TinhSize.KetQua kq = TinhSize.chon(bang.stream().map(k -> new TinhSize.DongSize(k.getTenKichThuoc(),
                k.getChieuCaoTu(), k.getChieuCaoDen(), k.getCanNangTu(), k.getCanNangDen(),
                k.getVongNguc(), k.getVongEo(), k.getVongMong())).toList(), soDo, kieu,
                sp == null ? "VUA" : sp.getFormDang());
        KichThuoc chon = bang.get(kq.viTri()), goc = bang.get(kq.goc());

        StringBuilder s = new StringBuilder();
        s.append(sp != null ? "Với \"" + sp.getTenSanPham() + "\"" : "Với " + tenLoai(l))
         .append(", mình đề xuất size ").append(chon.getTenKichThuoc()).append(".\n\n");
        s.append("Giải thích: số đo của bạn (cao ").append(soDo.cao()).append("cm, nặng ").append(soDo.nang()).append("kg");
        if (soDo.nguc() != null) s.append(", ngực ").append(soDo.nguc()).append("cm");
        if (soDo.eo() != null) s.append(", eo ").append(soDo.eo()).append("cm");
        if (soDo.mong() != null) s.append(", mông ").append(soDo.mong()).append("cm");
        s.append(") gần nhất với size ").append(goc.getTenKichThuoc()).append(" (cao ")
         .append(goc.getChieuCaoTu()).append("-").append(goc.getChieuCaoDen()).append("cm, nặng ")
         .append(goc.getCanNangTu()).append("-").append(goc.getCanNangDen()).append("kg).");
        s.append(" Bạn chọn kiểu mặc ").append(switch (kieu) { case "OM" -> "ôm"; case "RONG" -> "rộng"; default -> "vừa"; });
        if (chon != goc) s.append(" nên mình điều chỉnh từ ").append(goc.getTenKichThuoc()).append(" sang ").append(chon.getTenKichThuoc());
        s.append(".");
        if (sp != null && "RONG".equals(sp.getFormDang())) s.append(" Lưu ý sản phẩm này có form rộng sẵn.");
        if (sp != null && "OM".equals(sp.getFormDang())) s.append(" Lưu ý sản phẩm này có form ôm.");
        if (sp != null) {
            List<String> mau = sp.getBienThe().stream()
                    .filter(b -> b.isHoatDong() && b.getSoLuongTon() > 0 && b.getKichThuoc().getId().equals(chon.getId()))
                    .map(b -> b.getMauSac().getTenMau()).toList();
            s.append(mau.isEmpty() ? "\n\nHiện size này đã hết hàng." : "\n\nSize này còn các màu: " + String.join(", ", mau) + ".");
        }
        if (kq.ngoaiBang()) s.append("\n\n⚠️ Số đo của bạn lệch khá xa bảng size nên kết quả chỉ để tham khảo. Bạn nên nhờ nhân viên tư vấn thêm.");
        return s.toString();
    }

    private String tenLoai(String l) {
        return switch (l) { case "QUAN" -> "quần"; case "VAY" -> "váy/đầm"; case "KHOAC" -> "áo khoác"; default -> "áo"; };
    }
}
