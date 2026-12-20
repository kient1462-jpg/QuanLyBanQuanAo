package com.quanlybanquanao.util;

import java.util.*;

public final class TinhSize {
    private TinhSize() {}

    public record DongSize(String ten, int caoTu, int caoDen, int nangTu, int nangDen,
                           Integer nguc, Integer eo, Integer mong) {}
    public record SoDo(Integer cao, Integer nang, Integer nguc, Integer eo, Integer mong) {}

    public record KetQua(int viTri, int goc, boolean ngoaiBang) {}

    private static double lech(int v, int tu, int den) { return v < tu ? tu - v : v > den ? v - den : 0; }

    public static KetQua chon(List<DongSize> bang, SoDo s, String kieuMac, String formSanPham) {
        if (bang.isEmpty()) throw new IllegalArgumentException("Bảng size trống");
        int goc = 0;
        double tot = Double.MAX_VALUE;
        for (int i = 0; i < bang.size(); i++) {
            DongSize d = bang.get(i);
            double diem = 0;
            if (s.cao() != null) diem += lech(s.cao(), d.caoTu(), d.caoDen()) / 5.0
                    + Math.abs(s.cao() - (d.caoTu() + d.caoDen()) / 2.0) / 100.0;
            if (s.nang() != null) diem += lech(s.nang(), d.nangTu(), d.nangDen()) / 3.0
                    + Math.abs(s.nang() - (d.nangTu() + d.nangDen()) / 2.0) / 100.0;
            diem += doLech(s.nguc(), d.nguc()) + doLech(s.eo(), d.eo()) + doLech(s.mong(), d.mong());

            boolean hon = "OM".equals(kieuMac) ? diem < tot - 1e-9 : diem <= tot + 1e-9;
            if (hon) { tot = diem; goc = i; }
        }
        int viTri = goc;
        if ("RONG".equals(kieuMac) && !"RONG".equals(formSanPham)) viTri++;
        if ("OM".equals(kieuMac) && "RONG".equals(formSanPham)) viTri--;
        viTri = Math.max(0, Math.min(bang.size() - 1, viTri));
        return new KetQua(viTri, goc, tot > 3.0);
    }

    private static double doLech(Integer khach, Integer chuan) {
        return khach == null || chuan == null ? 0 : Math.abs(khach - chuan) / 6.0;
    }
}
