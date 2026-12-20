package com.quanlybanquanao.service;

import com.quanlybanquanao.entity.DuLieuTriThuc;
import com.quanlybanquanao.repository.DuLieuTriThucRepository;
import com.quanlybanquanao.util.VanBanUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service @RequiredArgsConstructor
public class TriThucService {
    private final DuLieuTriThucRepository repo;

    public List<DuLieuTriThuc> timLienQuan(String cauHoi, int toiDa) {
        String q = VanBanUtil.tachTu(VanBanUtil.boDau(cauHoi));
        Map<DuLieuTriThuc, Integer> diem = new HashMap<>();
        for (DuLieuTriThuc d : repo.findByHoatDongTrue()) {
            int s = 0;
            for (String tk : (d.getTuKhoa() + "," + d.getTieuDe()).split("[,;]")) {
                String c = VanBanUtil.tachTu(VanBanUtil.boDau(tk));
                if (!c.isBlank() && q.contains(c)) s += c.trim().split(" ").length * 2;
            }
            if (s > 0) diem.put(d, s);
        }
        return diem.entrySet().stream()
                .sorted(Map.Entry.<DuLieuTriThuc, Integer>comparingByValue().reversed())
                .limit(toiDa).map(Map.Entry::getKey).toList();
    }
}
