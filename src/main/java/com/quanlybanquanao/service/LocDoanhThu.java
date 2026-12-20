package com.quanlybanquanao.service;

import com.quanlybanquanao.exception.NghiepVuException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public final class LocDoanhThu {
    private LocDoanhThu() { }

    public enum Muc { GIO, NGAY, TUAN, THANG, QUY, NAM }

    public record GiaoDich(LocalDateTime luc, BigDecimal soTien) { }

    public record Khoang(String nhom, LocalDate tu, LocalDate den, Muc muc, String moTa) { }

    public record Dong(String nhan, long soDon, BigDecimal doanhThu) { }

    public record KetQua(Khoang khoang, BigDecimal tong, long soDon, BigDecimal trungBinh, List<Dong> dong) {
        public String nhom() { return khoang.nhom(); }
        public String moTa() { return khoang.moTa(); }
        public LocalDate tuNgay() { return khoang.tu(); }
        public LocalDate denNgay() { return khoang.den(); }
        public String donVi() {
            return switch (khoang.muc()) {
                case GIO -> "Giờ"; case NGAY -> "Ngày"; case TUAN -> "Tuần";
                case THANG -> "Tháng"; case QUY -> "Quý"; case NAM -> "Năm";
            };
        }
        public List<String> nhan() { return dong.stream().map(Dong::nhan).toList(); }
        public List<BigDecimal> tien() { return dong.stream().map(Dong::doanhThu).toList(); }
    }

    private static final DateTimeFormatter NGAY_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter NGAY_THANG = DateTimeFormatter.ofPattern("dd/MM");
    private static final long TOI_DA_NGAY = 3660;
    private static final long TOI_DA_NGAY_KHI_NHOM_NGAY = 93;

    public static Khoang xacDinh(String nhom, String tuNgay, String denNgay, LocalDate homNay) {
        String k = nhom == null || nhom.isBlank() ? "ngay" : nhom.trim().toLowerCase(Locale.ROOT);
        if (!List.of("ngay", "tuan", "thang", "quy", "nam").contains(k))
            throw new NghiepVuException("Kiểu nhóm doanh thu không hợp lệ");

        LocalDate tu = docNgay(tuNgay, homNay.withDayOfMonth(1), "Từ ngày");
        LocalDate den = docNgay(denNgay, homNay, "Đến ngày");
        if (den.isBefore(tu)) throw new NghiepVuException("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu");
        long soNgay = ChronoUnit.DAYS.between(tu, den) + 1;
        if (soNgay > TOI_DA_NGAY) throw new NghiepVuException("Khoảng thời gian tối đa là 10 năm");
        if (k.equals("ngay") && soNgay > TOI_DA_NGAY_KHI_NHOM_NGAY)
            throw new NghiepVuException("Nhóm theo ngày chỉ dùng cho khoảng tối đa " + TOI_DA_NGAY_KHI_NHOM_NGAY
                    + " ngày, hãy chọn nhóm theo tuần, tháng, quý hoặc năm");

        Muc muc = switch (k) {
            case "tuan" -> Muc.TUAN;
            case "thang" -> Muc.THANG;
            case "quy" -> Muc.QUY;
            case "nam" -> Muc.NAM;
            default -> soNgay == 1 ? Muc.GIO : Muc.NGAY;
        };
        String moTa = tu.equals(den) ? "ngày " + tu.format(NGAY_VN)
                : "từ " + tu.format(NGAY_VN) + " đến " + den.format(NGAY_VN);
        return new Khoang(k, tu, den, muc, moTa);
    }

    public static KetQua tinh(Khoang kh, List<GiaoDich> dsGiaoDich) {
        Map<LocalDate, long[]> soDon = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> tien = new LinkedHashMap<>();
        if (kh.muc() == Muc.GIO) {
            for (int h = 0; h < 24; h++) { soDon.put(gioKey(h), new long[1]); tien.put(gioKey(h), BigDecimal.ZERO); }
        } else {
            for (LocalDate x = dauNhom(kh.muc(), kh.tu()); !x.isAfter(kh.den()); x = nhomKe(kh.muc(), x)) {
                soDon.put(x, new long[1]); tien.put(x, BigDecimal.ZERO);
            }
        }

        LocalDateTime tu = kh.tu().atStartOfDay(), den = kh.den().plusDays(1).atStartOfDay();
        BigDecimal tong = BigDecimal.ZERO;
        long dem = 0;
        for (GiaoDich g : dsGiaoDich) {
            if (g.luc() == null || g.soTien() == null || g.luc().isBefore(tu) || !g.luc().isBefore(den)) continue;
            LocalDate key = kh.muc() == Muc.GIO ? gioKey(g.luc().getHour()) : dauNhom(kh.muc(), g.luc().toLocalDate());
            soDon.get(key)[0]++;
            tien.merge(key, g.soTien(), BigDecimal::add);
            tong = tong.add(g.soTien());
            dem++;
        }
        List<Dong> dong = new ArrayList<>();
        for (LocalDate key : soDon.keySet())
            dong.add(new Dong(nhanCua(kh, key), soDon.get(key)[0], tien.get(key)));
        BigDecimal trungBinh = dem == 0 ? BigDecimal.ZERO : tong.divide(BigDecimal.valueOf(dem), 0, RoundingMode.HALF_UP);
        return new KetQua(kh, tong, dem, trungBinh, dong);
    }

    private static LocalDate gioKey(int gio) { return LocalDate.EPOCH.plusDays(gio); }

    private static LocalDate dauNhom(Muc muc, LocalDate d) {
        return switch (muc) {
            case TUAN -> d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case THANG -> d.withDayOfMonth(1);
            case QUY -> LocalDate.of(d.getYear(), (d.getMonthValue() - 1) / 3 * 3 + 1, 1);
            case NAM -> LocalDate.of(d.getYear(), 1, 1);
            default -> d;
        };
    }

    private static LocalDate nhomKe(Muc muc, LocalDate dau) {
        return switch (muc) {
            case TUAN -> dau.plusWeeks(1);
            case THANG -> dau.plusMonths(1);
            case QUY -> dau.plusMonths(3);
            case NAM -> dau.plusYears(1);
            default -> dau.plusDays(1);
        };
    }

    private static String nhanCua(Khoang kh, LocalDate dau) {
        return switch (kh.muc()) {
            case GIO -> String.format("%02dh", ChronoUnit.DAYS.between(LocalDate.EPOCH, dau));
            case NGAY -> dau.format(NGAY_THANG);
            case TUAN -> {
                LocalDate a = dau.isBefore(kh.tu()) ? kh.tu() : dau;
                LocalDate b = dau.plusDays(6).isAfter(kh.den()) ? kh.den() : dau.plusDays(6);
                yield a.format(NGAY_THANG) + " - " + b.format(NGAY_THANG);
            }
            case THANG -> String.format("%02d/%d", dau.getMonthValue(), dau.getYear());
            case QUY -> "Quý " + ((dau.getMonthValue() - 1) / 3 + 1) + "/" + dau.getYear();
            case NAM -> String.valueOf(dau.getYear());
        };
    }

    private static LocalDate docNgay(String s, LocalDate macDinh, String ten) {
        if (s == null || s.isBlank()) return macDinh;
        try { return LocalDate.parse(s.trim()); }
        catch (DateTimeParseException e) { throw new NghiepVuException(ten + " không hợp lệ"); }
    }
}
