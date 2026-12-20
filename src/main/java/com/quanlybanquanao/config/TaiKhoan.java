package com.quanlybanquanao.config;

import com.quanlybanquanao.entity.NguoiDung;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import java.util.*;

public class TaiKhoan extends User {
    private final Integer id;

    public TaiKhoan(NguoiDung n) {
        super(n.getEmail(), n.getMatKhau(), n.isHoatDong(), true, true, true, quyen(n));
        this.id = n.getId();
    }
    public Integer getId() { return id; }

    public static List<GrantedAuthority> quyen(NguoiDung n) {
        String vt = n.getVaiTro().getMaVaiTro();
        List<GrantedAuthority> ds = new ArrayList<>();
        ds.add(new SimpleGrantedAuthority("ROLE_" + vt));
        if (vt.equals("ADMIN") || (vt.equals("NHANVIEN") && n.isQuanLyKhachHang())) ds.add(new SimpleGrantedAuthority("QUYEN_KHACHHANG"));
        return ds;
    }
}
