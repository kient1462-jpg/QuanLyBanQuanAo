package com.quanlybanquanao.config;

import org.springframework.stereotype.Component;
import java.text.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component("dinhDang")
public class DinhDang {
    public String tien(Number n) {
        if (n == null) return "";
        var kyHieu = DecimalFormatSymbols.getInstance(Locale.ROOT);
        kyHieu.setGroupingSeparator('.');
        return new DecimalFormat("#,###", kyHieu).format(n) + "đ";
    }
    public String ngay(LocalDateTime t) {
        return t == null ? "" : t.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
