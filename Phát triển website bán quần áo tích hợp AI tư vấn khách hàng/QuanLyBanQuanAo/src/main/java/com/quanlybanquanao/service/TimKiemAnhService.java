package com.quanlybanquanao.service;

import com.fasterxml.jackson.databind.*;
import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.repository.*;
import com.quanlybanquanao.util.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service @RequiredArgsConstructor
public class TimKiemAnhService {
    private static final Logger log = LoggerFactory.getLogger(TimKiemAnhService.class);
    private final LuuTruAnhService luuAnh;
    private final SanPhamRepository sanPhamRepo;
    private final MauSacRepository mauRepo;
    private final AiClient ai;
    private final ObjectMapper json;
    @Value("${app.upload-dir}") private String uploadDir;
    private final Map<String, PhanTichAnh.DacTrung> boNho = new ConcurrentHashMap<>();

    public record KetQua(String moTa, List<SanPham> sanPham) {}
    private record NhanDien(String loai, String mau) {}

    public KetQua tim(MultipartFile file, String loaiKhachChon) {
        BufferedImage anh = luuAnh.docAnh(file);
        PhanTichAnh.DacTrung q = PhanTichAnh.phanTich(anh);
        NhanDien nd = nhanDienBangAi(anh).orElse(null);

        String loai = loaiKhachChon != null && !loaiKhachChon.isBlank() ? loaiKhachChon : nd == null ? null : nd.loai();
        List<MauSac> bangMau = mauRepo.findAll();
        MauSac mauAi = nd == null ? null : bangMau.stream().filter(m -> m.getTenMau().equalsIgnoreCase(nd.mau())).findFirst().orElse(null);
        int mauTim = mauAi != null ? rgb(mauAi) : q.mauRGB();
        String tenMau = bangMau.stream().min(Comparator.comparingDouble(m -> PhanTichAnh.khoangCachRGB(rgb(m), mauTim)))
                .map(MauSac::getTenMau).orElse("không rõ");

        Map<SanPham, Double> diem = new HashMap<>();
        for (SanPham s : sanPhamRepo.dangBan()) {
            if (loai != null && !s.getDanhMuc().getLoaiTrangPhuc().equals(loai)) continue;
            double tot = 0;
            for (HinhAnhSanPham h : s.getHinhAnh()) {
                PhanTichAnh.DacTrung d = dacTrung(h.getDuongDan());
                if (d != null) tot = Math.max(tot, 0.55 * PhanTichAnh.giongMau(mauTim, d.mauRGB())
                        + 0.45 * PhanTichAnh.giongDang(q.dang(), d.dang()));
            }
            if (tot >= 0.35) diem.put(s, tot);
        }
        List<SanPham> ds = diem.entrySet().stream().sorted(Map.Entry.<SanPham, Double>comparingByValue().reversed())
                .limit(4).map(Map.Entry::getKey).toList();
        String cach = nd != null ? "AI nhận diện ảnh kết hợp so sánh màu sắc, hình dáng"
                : "so sánh màu sắc, hình dáng (chế độ không dùng AI)";
        String moTa = "Màu chủ đạo nhận được: " + tenMau + ". Phương pháp: " + cach + ".\n"
                + (ds.isEmpty() ? "Chưa tìm thấy sản phẩm đủ giống. Bạn thử chọn loại trang phục hoặc dùng ảnh nền đơn giản hơn."
                : "Đây là các sản phẩm gần giống nhất trong cửa hàng (kết quả mang tính tham khảo).");
        return new KetQua(moTa, ds);
    }

    private Optional<NhanDien> nhanDienBangAi(BufferedImage anh) {
        if (!ai.sanSang()) return Optional.empty();
        try {
            int w = Math.min(768, anh.getWidth()), h = Math.max(1, anh.getHeight() * w / anh.getWidth());
            BufferedImage nho = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = nho.createGraphics();
            g.drawImage(anh, 0, 0, w, h, Color.WHITE, null);
            g.dispose();
            var out = new ByteArrayOutputStream();
            ImageIO.write(nho, "jpg", out);
            String cacMau = String.join(", ", mauRepo.findAll().stream().map(MauSac::getTenMau).toList());
            Optional<String> tl = ai.hoiKemAnh("Xác định trang phục chính trong ảnh. Chỉ trả về JSON: "
                    + "{\"loai\":\"AO|QUAN|VAY|KHOAC\",\"mau\":\"một trong: " + cacMau + "\"}", out.toByteArray());
            if (tl.isEmpty()) return Optional.empty();
            String s = tl.get();
            JsonNode n = json.readTree(s.substring(s.indexOf('{'), s.lastIndexOf('}') + 1));
            String loai = n.path("loai").asText("");
            return Optional.of(new NhanDien(Set.of("AO", "QUAN", "VAY", "KHOAC").contains(loai) ? loai : null,
                    n.path("mau").asText("")));
        } catch (Exception e) {
            log.warn("Không phân tích được kết quả AI cho ảnh: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    private PhanTichAnh.DacTrung dacTrung(String duongDan) {
        PhanTichAnh.DacTrung d = boNho.get(duongDan);
        if (d != null) return d;
        try (InputStream in = duongDan.startsWith("/uploads/")
                ? new FileInputStream(Path.of(uploadDir).resolve(duongDan.substring("/uploads/".length())).toFile())
                : new ClassPathResource("static" + duongDan).getInputStream()) {
            BufferedImage a = ImageIO.read(in);
            if (a == null) return null;
            d = PhanTichAnh.phanTich(a);
            boNho.put(duongDan, d);
            return d;
        } catch (IOException e) {
            return null;
        }
    }

    private static int rgb(MauSac m) { return Integer.parseInt(m.getMaHex().substring(1), 16); }
}
