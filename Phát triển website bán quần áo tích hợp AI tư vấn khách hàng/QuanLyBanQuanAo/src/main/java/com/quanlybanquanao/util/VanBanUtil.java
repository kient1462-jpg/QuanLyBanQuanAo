package com.quanlybanquanao.util;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

public final class VanBanUtil {
    private VanBanUtil() {}

    public static String boDau(String s) {
        if (s == null) return "";
        String t = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return t.replace('đ', 'd');
    }

    public static String tachTu(String s) {
        if (s == null) return " ";
        return " " + Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFC)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim() + " ";
    }

    public static boolean coTu(String chuoiDaTach, String... cum) {
        for (String c : cum) if (chuoiDaTach.contains(" " + c + " ")) return true;
        return false;
    }

    private static Matcher tim(String regex, String s) {
        Matcher m = Pattern.compile(regex).matcher(s);
        return m.find() ? m : null;
    }

    public static Integer docChieuCao(String s) {
        String t = boDau(s);
        Matcher m = tim("\\b([12])\\s*(?:m|met)\\s*(\\d{1,2})\\b", t);
        if (m == null) m = tim("\\b([12])[.,](\\d{1,2})\\s*m\\b", t);
        if (m != null) {
            int le = Integer.parseInt(m.group(2));
            if (m.group(2).length() == 1) le *= 10;
            return Integer.parseInt(m.group(1)) * 100 + le;
        }
        m = tim("\\bcao\\s*(?:khoang\\s*|la\\s*)?(1\\d\\d|2[01]\\d)\\b", t);
        if (m == null) m = tim("\\b(1\\d\\d|2[01]\\d)\\s*cm\\b", t);
        return m == null ? null : Integer.parseInt(m.group(1));
    }

    public static Integer docCanNang(String s) {
        String t = boDau(s);
        Matcher m = tim("\\bnang\\s*(?:khoang\\s*|la\\s*)?(\\d{2,3})\\b", t);
        if (m == null) m = tim("(?<![\\d.,])(\\d{2,3})\\s*(?:kg|ky|kilo|ki)\\b", t);
        return m == null ? null : Integer.parseInt(m.group(1));
    }

    public static Integer docSoDo(String s, String loai) {
        Matcher m = tim("\\b" + loai + "\\s*(?:la\\s*|khoang\\s*)?(\\d{2,3})\\b", boDau(s));
        return m == null ? null : Integer.parseInt(m.group(1));
    }

    public static Long docNganSach(String s) {
        List<Long> ds = trichSoTien(s);
        if (!ds.isEmpty()) return ds.get(ds.size() - 1);
        Matcher m = tim("(?:ngan sach|duoi|toi da|tam|khoang)\\s*(\\d{6,9})\\b", boDau(s));
        return m == null ? null : Long.parseLong(m.group(1));
    }

    public static List<Long> trichSoTien(String s) {
        String t = boDau(s);
        List<Long> kq = new ArrayList<>();
        Pattern p = Pattern.compile(
            "(\\d+(?:[.,]\\d+)?)\\s*(?:trieu|tr)(\\d)?(?![a-z])"
          + "|(\\d+(?:[.,]\\d{3})*)\\s*(?:k|nghin|ngan(?!\\s*sach))(?![a-z])"
          + "|(\\d{1,3}(?:[.,]\\d{3})+)(?:\\s*(?:vnd|dong|d)(?![a-z]))?"
          + "|(?<![\\d.,-])(\\d{4,9})\\s*(?:vnd|dong|d)(?![a-z])");
        Matcher m = p.matcher(t);
        while (m.find()) {
            if (m.group(1) != null) {
                double v = Double.parseDouble(m.group(1).replace(',', '.')) * 1_000_000;
                if (m.group(2) != null) v += Integer.parseInt(m.group(2)) * 100_000;
                kq.add(Math.round(v));
            } else if (m.group(3) != null) {
                kq.add(Long.parseLong(m.group(3).replaceAll("[.,]", "")) * 1000);
            } else {
                String so = m.group(4) != null ? m.group(4) : m.group(5);
                if (so.length() <= 15) kq.add(Long.parseLong(so.replaceAll("[.,]", "")));
            }
        }
        return kq;
    }

    public static String cheThongTin(String s) {
        return s.replaceAll("(?<!\\d)0\\d{8,10}(?!\\d)", "[số điện thoại]")
                .replaceAll("(?i)\\bDH-?[A-Z0-9-]{6,}", "[mã đơn]")
                .replaceAll("[\\w.+-]+@[\\w-]+\\.[\\w.]+", "[email]");
    }

    public static String catNgan(String s, int toiDa) {
        return s == null || s.length() <= toiDa ? s : s.substring(0, toiDa - 1) + "…";
    }
}
