package com.quanlybanquanao.service;

import com.quanlybanquanao.entity.NguoiDung;
import com.quanlybanquanao.exception.NghiepVuException;
import com.quanlybanquanao.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service @RequiredArgsConstructor @Transactional
public class QuenMatKhauService {
    private static final Logger log = LoggerFactory.getLogger(QuenMatKhauService.class);
    private static final int PHUT_HIEU_LUC = 30;
    private static final int GIAY_GIUA_HAI_LAN_GUI = 60;
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private final NguoiDungRepository repo;
    private final PasswordEncoder maHoa;
    private final ThuDienTuService thu;
    @Value("${app.base-url:http://localhost:8080}") private String diaChiWeb;

    public String yeuCau(String email) {
        if (email == null || email.isBlank()) return null;
        NguoiDung n = repo.findByEmailIgnoreCase(email.trim()).orElse(null);
        if (n == null || !n.isHoatDong()) return null;

        LocalDateTime bayGio = LocalDateTime.now();
        if (n.getHanDatLai() != null
                && n.getHanDatLai().minusMinutes(PHUT_HIEU_LUC).isAfter(bayGio.minusSeconds(GIAY_GIUA_HAI_LAN_GUI)))
            return null;

        byte[] b = new byte[32];
        NGAU_NHIEN.nextBytes(b);
        String ma = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        n.setMaDatLai(bam(ma));
        n.setHanDatLai(bayGio.plusMinutes(PHUT_HIEU_LUC));

        String lienKet = diaChiWeb.replaceAll("/+$", "") + "/quenmatkhau/datlai?token=" + ma;
        String noiDung = "Xin chào " + n.getHoTen() + ",\n\n"
                + "Chúng tôi nhận được yêu cầu đặt lại mật khẩu cho tài khoản này tại MỘC Wear.\n"
                + "Bấm vào liên kết sau để đặt mật khẩu mới (có hiệu lực " + PHUT_HIEU_LUC + " phút, dùng được một lần):\n\n"
                + lienKet + "\n\n"
                + "Nếu bạn không yêu cầu, hãy bỏ qua email này; mật khẩu hiện tại vẫn giữ nguyên.";
        if (!thu.gui(n.getEmail(), "Đặt lại mật khẩu - MỘC Wear", noiDung))
            log.warn("[CHẠY THỬ] Chưa cấu hình gửi email. Liên kết đặt lại mật khẩu của {}: {}", n.getEmail(), lienKet);
        return ma;
    }

    @Transactional(readOnly = true)
    public NguoiDung hopLe(String ma) {
        if (ma == null || ma.length() < 20 || ma.length() > 100) return null;
        return repo.findByMaDatLai(bam(ma))
                .filter(n -> n.isHoatDong() && n.getHanDatLai() != null && n.getHanDatLai().isAfter(LocalDateTime.now()))
                .orElse(null);
    }

    public void datLai(String ma, String matKhauMoi, String nhapLai) {
        NguoiDung n = hopLe(ma);
        if (n == null) throw new NghiepVuException("Liên kết không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu lại.");
        if (matKhauMoi == null || !matKhauMoi.equals(nhapLai)) throw new NghiepVuException("Mật khẩu nhập lại không khớp");
        if (matKhauMoi.length() < 8 || matKhauMoi.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new NghiepVuException("Mật khẩu từ 8 ký tự và không quá 72 byte");
        n.setMatKhau(maHoa.encode(matKhauMoi));
        n.setMaDatLai(null);
        n.setHanDatLai(null);
    }

    private static String bam(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
