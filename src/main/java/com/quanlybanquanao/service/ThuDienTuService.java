package com.quanlybanquanao.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ThuDienTuService {
    private static final Logger log = LoggerFactory.getLogger(ThuDienTuService.class);
    private final ObjectProvider<JavaMailSender> mail;
    private final String nguoiGui;

    public ThuDienTuService(ObjectProvider<JavaMailSender> mail,
                            @Value("${app.mail.from:}") String from,
                            @Value("${spring.mail.username:}") String taiKhoanSmtp) {
        this.mail = mail;
        this.nguoiGui = !from.isBlank() ? from : taiKhoanSmtp;
    }

    public boolean gui(String den, String tieuDe, String noiDung) {
        JavaMailSender sender = mail.getIfAvailable();
        if (sender == null) return false;
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            if (!nguoiGui.isBlank()) m.setFrom(nguoiGui);
            m.setTo(den);
            m.setSubject(tieuDe);
            m.setText(noiDung);
            sender.send(m);
            return true;
        } catch (Exception e) {
            log.error("Không gửi được email tới {}: {}", den, e.getMessage());
            return false;
        }
    }
}
