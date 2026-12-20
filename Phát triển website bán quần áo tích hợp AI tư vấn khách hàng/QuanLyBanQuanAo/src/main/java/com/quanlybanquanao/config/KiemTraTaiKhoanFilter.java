package com.quanlybanquanao.config;

import com.quanlybanquanao.repository.NguoiDungRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class KiemTraTaiKhoanFilter extends OncePerRequestFilter {
    private final NguoiDungRepository repo;
    public KiemTraTaiKhoanFilter(NguoiDungRepository repo) { this.repo = repo; }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest r) {
        String p = r.getRequestURI();
        return p.startsWith("/css/") || p.startsWith("/js/") || p.startsWith("/images/") || p.startsWith("/uploads/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof TaiKhoan tk) {
            var nd = repo.findById(tk.getId()).orElse(null);
            if (nd == null || !nd.isHoatDong() || !ten(TaiKhoan.quyen(nd)).equals(ten(tk.getAuthorities()))) {
                SecurityContextHolder.clearContext();
                HttpSession s = req.getSession(false);
                if (s != null) s.invalidate();
                res.sendRedirect(req.getContextPath() + "/dangnhap?hethan");
                return;
            }
        }
        chain.doFilter(req, res);
    }
    private Set<String> ten(Collection<? extends GrantedAuthority> ds) {
        return ds.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
    }
}
