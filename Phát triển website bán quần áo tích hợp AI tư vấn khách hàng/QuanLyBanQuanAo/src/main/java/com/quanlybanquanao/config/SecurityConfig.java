package com.quanlybanquanao.config;

import com.quanlybanquanao.repository.NguoiDungRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.*;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public UserDetailsService userDetailsService(NguoiDungRepository repo) {
        return email -> repo.findByEmailIgnoreCase(email.trim()).map(TaiKhoan::new)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, NguoiDungRepository repo) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/quantri/**").hasRole("ADMIN")
                .requestMatchers("/nhanvien/khachhang/**").hasAuthority("QUYEN_KHACHHANG")
                .requestMatchers("/nhanvien/**").hasAnyRole("ADMIN", "NHANVIEN")
                .requestMatchers("/taikhoan/**", "/giohang/**", "/donmua/**", "/thongbao/**", "/danhgia/**").authenticated()
                .anyRequest().permitAll())
            .formLogin(f -> f.loginPage("/dangnhap").loginProcessingUrl("/dangnhap")
                .usernameParameter("email").passwordParameter("matKhau")
                .successHandler(dieuHuongSauDangNhap())
                .failureUrl("/dangnhap?loi").permitAll())
            .logout(l -> l.logoutUrl("/dangxuat").logoutSuccessUrl("/?dadangxuat"))
            .exceptionHandling(e -> e.accessDeniedPage("/khongcoquyen"))
            .addFilterBefore(new KiemTraTaiKhoanFilter(repo), AuthorizationFilter.class);
        return http.build();
    }

    private AuthenticationSuccessHandler dieuHuongSauDangNhap() {
        var handler = new SavedRequestAwareAuthenticationSuccessHandler() {
            @Override
            protected String determineTargetUrl(jakarta.servlet.http.HttpServletRequest req,
                    jakarta.servlet.http.HttpServletResponse res, org.springframework.security.core.Authentication auth) {
                var q = auth.getAuthorities().stream().map(Object::toString).toList();
                if (q.contains("ROLE_ADMIN")) return "/quantri";
                if (q.contains("ROLE_NHANVIEN")) return "/nhanvien";
                return "/";
            }
        };
        return handler;
    }
}
