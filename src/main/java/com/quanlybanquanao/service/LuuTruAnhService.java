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

@Service
public class LuuTruAnhService {
    private static final long TOI_DA = 5 * 1024 * 1024;
    private static final int CANH_TOI_DA = 1600;
    @Value("${app.upload-dir}") private String uploadDir;
    @Value("${app.chungtu-dir}") private String chungTuDir;

    public java.awt.image.BufferedImage docAnh(org.springframework.web.multipart.MultipartFile f) {
        if (f == null || f.isEmpty()) throw new NghiepVuException("Bạn chưa chọn ảnh");
        if (f.getSize() > TOI_DA) throw new NghiepVuException("Ảnh tối đa 5MB");
        try (var in = javax.imageio.ImageIO.createImageInputStream(f.getInputStream())) {
            var readers = javax.imageio.ImageIO.getImageReaders(in);
            if (!readers.hasNext()) throw new NghiepVuException("Chỉ chấp nhận ảnh JPG hoặc PNG");
            var reader = readers.next();
            try {
                String dinhDang = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!dinhDang.equals("png") && !dinhDang.equals("jpeg"))
                    throw new NghiepVuException("Chỉ chấp nhận ảnh JPG hoặc PNG");
                reader.setInput(in);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 25_000_000L)
                    throw new NghiepVuException("Ảnh có độ phân giải quá lớn (tối đa 25 megapixel)");
                return reader.read(0);
            } finally { reader.dispose(); }
        } catch (java.io.IOException e) {
            throw new NghiepVuException("Không đọc được tệp ảnh");
        }
    }

    public String luu(org.springframework.web.multipart.MultipartFile f) {
        var goc = docAnh(f);
        var anh = new java.awt.image.BufferedImage(goc.getWidth(), goc.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
        var g = anh.createGraphics();
        g.drawImage(goc, 0, 0, java.awt.Color.WHITE, null);
        g.dispose();
        try {
            var thuMuc = java.nio.file.Path.of(uploadDir, "sanpham");
            java.nio.file.Files.createDirectories(thuMuc);
            String ten = UUID.randomUUID() + ".jpg";
            javax.imageio.ImageIO.write(anh, "jpg", thuMuc.resolve(ten).toFile());
            return "/uploads/sanpham/" + ten;
        } catch (java.io.IOException e) {
            throw new NghiepVuException("Không lưu được ảnh");
        }
    }

    public String luuChungTu(org.springframework.web.multipart.MultipartFile f) {
        var goc = docAnh(f);
        int w = goc.getWidth(), h = goc.getHeight();
        double tyLe = Math.min(1.0, (double) CANH_TOI_DA / Math.max(w, h));
        int w2 = Math.max(1, (int) Math.round(w * tyLe)), h2 = Math.max(1, (int) Math.round(h * tyLe));
        var anh = new java.awt.image.BufferedImage(w2, h2, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var g = anh.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(goc, 0, 0, w2, h2, java.awt.Color.WHITE, null);
        g.dispose();
        try {
            var thuMuc = java.nio.file.Path.of(chungTuDir);
            java.nio.file.Files.createDirectories(thuMuc);
            String ten = UUID.randomUUID() + ".jpg";
            javax.imageio.ImageIO.write(anh, "jpg", thuMuc.resolve(ten).toFile());
            return ten;
        } catch (java.io.IOException e) {
            throw new NghiepVuException("Không lưu được ảnh");
        }
    }

    public java.nio.file.Path duongDanChungTu(String ten) {
        if (ten == null || !ten.matches("[0-9a-fA-F-]{36}\\.jpg")) throw new KhongTimThayException("Không tìm thấy ảnh");
        var p = java.nio.file.Path.of(chungTuDir).toAbsolutePath().resolve(ten);
        if (!java.nio.file.Files.isRegularFile(p)) throw new KhongTimThayException("Không tìm thấy ảnh");
        return p;
    }

    public void xoaChungTu(String ten) {
        try { java.nio.file.Files.deleteIfExists(duongDanChungTu(ten)); } catch (Exception ignored) { }
    }
}
