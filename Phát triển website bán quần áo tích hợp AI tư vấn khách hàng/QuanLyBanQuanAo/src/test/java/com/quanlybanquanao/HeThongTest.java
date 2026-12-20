package com.quanlybanquanao;

import com.quanlybanquanao.config.TaiKhoan;
import com.quanlybanquanao.dto.*;
import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.entity.Loai.*;
import com.quanlybanquanao.exception.NghiepVuException;
import com.quanlybanquanao.repository.*;
import com.quanlybanquanao.service.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class HeThongTest {
    @Autowired MockMvc mvc;
    @Autowired EntityManager em;
    @Autowired VaiTroRepository vaiTroRepo;
    @Autowired BienTheSanPhamRepository bienTheRepo;
    @Autowired DonHangRepository donRepo;
    @Autowired TinNhanChatRepository tinRepo;
    @Autowired YeuCauHoTroRepository hoTroRepo;
    @Autowired NguoiDungService nguoiDungService;
    @Autowired DonHangService donHangService;
    @Autowired QuenMatKhauService quenMatKhauService;

    NguoiDung admin, nhanVien, khach;
    SanPham sp;
    Integer bienTheId;

    private <T> T luu(T x) { em.persist(x); return x; }

    @BeforeEach
    void taoDuLieu() {
        for (String ma : List.of("ADMIN", "NHANVIEN", "KHACHHANG")) {
            VaiTro v = new VaiTro(); v.setMaVaiTro(ma); v.setTenVaiTro(ma); luu(v);
        }
        admin = nguoiDungService.tao("Admin", "a@test.vn", "0900000001", "12345678", "ADMIN");
        nhanVien = nguoiDungService.tao("Nhan Vien", "n@test.vn", "0900000002", "12345678", "NHANVIEN");
        khach = nguoiDungService.tao("Khach", "k@test.vn", "0900000003", "12345678", "KHACHHANG");
        DanhMuc dm = new DanhMuc(); dm.setTenDanhMuc("Áo thun"); dm.setLoaiTrangPhuc("AO"); luu(dm);
        ThuongHieu th = new ThuongHieu(); th.setTenThuongHieu("Thử"); luu(th);
        sp = new SanPham(); sp.setDanhMuc(dm); sp.setThuongHieu(th); sp.setTenSanPham("Áo thun kiểm thử");
        sp.setGioiTinh("UNISEX"); sp.setHoanCanh("đi chơi"); sp.setPhongCach("basic");
        sp.setGiaBan(BigDecimal.valueOf(200000)); sp.setNoiBat(true); luu(sp);
        KichThuoc k = new KichThuoc(); k.setTenKichThuoc("M"); k.setThuTu(1); k.setChieuCaoTu(160); k.setChieuCaoDen(170);
        k.setCanNangTu(53); k.setCanNangDen(60); luu(k);
        MauSac m = new MauSac(); m.setTenMau("Đen"); m.setMaHex("#000000"); luu(m);
        BienTheSanPham b = new BienTheSanPham(); b.setSanPham(sp); b.setKichThuoc(k); b.setMauSac(m);
        b.setMaSKU("KT-01"); b.setSoLuongTon(5); luu(b);
        bienTheId = b.getId();
        DuLieuTriThuc t = new DuLieuTriThuc(); t.setLoaiDuLieu("CHINH_SACH"); t.setTieuDe("Chính sách đổi trả");
        t.setNoiDung("Đổi trả trong 7 ngày."); t.setTuKhoa("đổi trả"); luu(t);
        KhuyenMai km = new KhuyenMai(); km.setMaCode("TEST10"); km.setGiaTri(BigDecimal.TEN); km.setSoLuong(5);
        km.setNgayBatDau(LocalDateTime.now().minusDays(1)); km.setNgayKetThuc(LocalDateTime.now().plusDays(1)); luu(km);
        lamMoi();
    }

    private void lamMoi() { em.flush(); em.clear(); }

    private RequestPostProcessor la(NguoiDung n) {
        NguoiDung moi = em.find(NguoiDung.class, n.getId());
        return SecurityMockMvcRequestPostProcessors.user(new TaiKhoan(moi));
    }

    private DatHangDTO thongTin(String phuongThuc) {
        DatHangDTO d = new DatHangDTO();
        d.setNguoiNhan("Người Nhận"); d.setSoDienThoai("0911111111"); d.setDiaChiGiao("1 Đường Thử");
        d.setPhuongThuc(phuongThuc);
        return d;
    }

    private DonHang datHang(Integer userId, int soLuong) {
        DonHang d = donHangService.datHang(userId, thongTin("COD"), List.of(new DongMua(bienTheId, soLuong)), false);
        lamMoi();
        return d;
    }

    @Test void trangCongKhaiHienThiDuoc() throws Exception {
        for (String url : List.of("/", "/sanpham", "/sanpham?mau=1&kichThuoc=M&giaTu=1000&sapXep=giatang",
                "/sanpham/" + sp.getId(), "/dangnhap", "/dangky", "/tracuudon", "/dathang?bienTheId=" + bienTheId + "&soLuong=1"))
            mvc.perform(get(url)).andExpect(status().isOk());
    }

    @Test void trangKhachHienThiDuoc() throws Exception {
        DonHang d = datHang(khach.getId(), 1);
        mvc.perform(post("/giohang/them").with(la(khach)).with(csrf()).param("bienTheId", "" + bienTheId).param("soLuong", "1"))
                .andExpect(status().is3xxRedirection());
        lamMoi();
        for (String url : List.of("/taikhoan", "/giohang", "/dathang", "/donmua", "/donmua/" + d.getId(), "/thongbao"))
            mvc.perform(get(url).with(la(khach))).andExpect(status().isOk());
    }

    @Test void trangNhanVienVaQuanTriHienThiDuoc() throws Exception {
        DonHang d = datHang(khach.getId(), 1);
        mvc.perform(post("/api/chatbot/gui").with(csrf()).contentType("application/json")
                .content("{\"noiDung\":\"tôi muốn khiếu nại\"}")).andExpect(status().isOk());
        lamMoi();
        Integer yc = hoTroRepo.findAll().get(0).getId();
        for (String url : List.of("/nhanvien", "/nhanvien/donhang/" + d.getId(), "/nhanvien/kho", "/nhanvien/hotro",
                "/nhanvien/hotro/" + yc, "/nhanvien/hotro/" + yc + "/tinnhan", "/nhanvien/doitra", "/nhanvien/khachhang",
                "/quantri", "/quantri?kieu=ngay", "/quantri?kieu=quy&quy=2&nam=2026", "/quantri?kieu=nam&nam=2026",
                "/quantri?kieu=tuychon&tuNgay=2026-01-01&denNgay=2026-12-31", "/quantri?kieu=tuychon&tuNgay=rac&denNgay=2026-12-31", "/quantri/taikhoan", "/quantri/sanpham", "/quantri/sanpham/them",
                "/quantri/sanpham/" + sp.getId(), "/quantri/danhmuc", "/quantri/khuyenmai", "/quantri/trithuc", "/quantri/danhgia"))
            mvc.perform(get(url).with(la(admin))).andExpect(status().isOk());
    }

    @Test void phanQuyen() throws Exception {
        mvc.perform(get("/giohang")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/quantri").with(la(khach))).andExpect(status().isForbidden());
        mvc.perform(get("/quantri").with(la(nhanVien))).andExpect(status().isForbidden());
        mvc.perform(get("/nhanvien").with(la(nhanVien))).andExpect(status().isOk());
        mvc.perform(post("/api/chatbot/moi")).andExpect(status().isForbidden());
    }

    @Test void dangKyVaDangNhap() throws Exception {
        mvc.perform(post("/dangky").with(csrf()).param("hoTen", "Mới").param("email", "moi@test.vn")
                .param("soDienThoai", "0922222222").param("matKhau", "12345678").param("nhapLaiMatKhau", "12345678"))
                .andExpect(redirectedUrl("/dangnhap"));
        mvc.perform(post("/dangnhap").with(csrf()).param("email", "moi@test.vn").param("matKhau", "12345678"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(post("/dangnhap").with(csrf()).param("email", "moi@test.vn").param("matKhau", "sai-mat-khau"))
                .andExpect(redirectedUrl("/dangnhap?loi"));
    }

    @Test void quenMatKhau() throws Exception {

        assertNull(quenMatKhauService.yeuCau("khong-co@test.vn"));
        mvc.perform(post("/quenmatkhau").with(csrf()).param("email", "khong-co@test.vn"))
                .andExpect(redirectedUrl("/quenmatkhau")).andExpect(flash().attributeExists("thanhCong"));

        String ma = quenMatKhauService.yeuCau("k@test.vn");
        assertNotNull(ma);
        assertNull(quenMatKhauService.yeuCau("k@test.vn"), "yêu cầu dồn dập trong 1 phút bị bỏ qua");
        lamMoi();
        assertNotEquals(ma, em.find(NguoiDung.class, khach.getId()).getMaDatLai(), "CSDL chỉ lưu mã băm");

        mvc.perform(get("/quenmatkhau/datlai").param("token", ma)).andExpect(status().isOk())
                .andExpect(view().name("datlaimatkhau")).andExpect(header().string("Referrer-Policy", "no-referrer"));
        mvc.perform(get("/quenmatkhau/datlai").param("token", "ma-khong-dung-ma-khong-dung-1")).andExpect(view().name("quenmatkhau"));

        mvc.perform(post("/quenmatkhau/datlai").with(csrf()).param("token", ma)
                .param("matKhauMoi", "matkhau-moi-1").param("nhapLai", "khac-nhau-hoan-toan"))
                .andExpect(view().name("datlaimatkhau"));
        mvc.perform(post("/quenmatkhau/datlai").with(csrf()).param("token", ma)
                .param("matKhauMoi", "ngan").param("nhapLai", "ngan")).andExpect(view().name("datlaimatkhau"));
        mvc.perform(post("/quenmatkhau/datlai").with(csrf()).param("token", ma)
                .param("matKhauMoi", "matkhau-moi-1").param("nhapLai", "matkhau-moi-1"))
                .andExpect(redirectedUrl("/dangnhap?doimatkhau"));

        mvc.perform(post("/dangnhap").with(csrf()).param("email", "k@test.vn").param("matKhau", "matkhau-moi-1"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(post("/dangnhap").with(csrf()).param("email", "k@test.vn").param("matKhau", "12345678"))
                .andExpect(redirectedUrl("/dangnhap?loi"));
        mvc.perform(post("/quenmatkhau/datlai").with(csrf()).param("token", ma)
                .param("matKhauMoi", "lai-mat-khau-2").param("nhapLai", "lai-mat-khau-2"))
                .andExpect(view().name("quenmatkhau"));
    }

    @Test void quenMatKhauHetHanVaTaiKhoanKhoa() throws Exception {
        String ma = quenMatKhauService.yeuCau("k@test.vn");
        NguoiDung n = em.find(NguoiDung.class, khach.getId());
        n.setHanDatLai(LocalDateTime.now().minusMinutes(1));
        lamMoi();
        mvc.perform(get("/quenmatkhau/datlai").param("token", ma)).andExpect(view().name("quenmatkhau"));
        assertThrows(NghiepVuException.class, () -> quenMatKhauService.datLai(ma, "matkhau-moi-1", "matkhau-moi-1"));

        n = em.find(NguoiDung.class, nhanVien.getId());
        n.setHoatDong(false);
        lamMoi();
        assertNull(quenMatKhauService.yeuCau("n@test.vn"), "tài khoản bị khóa không được đặt lại mật khẩu");
    }

    @Test void datHangTruKhoVaHuyThiHoanKho() {
        DonHang d = datHang(khach.getId(), 2);
        assertEquals(3, bienTheRepo.layTon(bienTheId));
        donHangService.khachHuy(khach.getId(), d.getId());
        lamMoi();
        assertEquals(5, bienTheRepo.layTon(bienTheId));
        assertEquals(TrangThaiDon.DA_HUY, donRepo.findById(d.getId()).orElseThrow().getTrangThai());
    }

    @Test void khongChoBanQuaTonKho() {
        assertThrows(NghiepVuException.class, () -> datHang(null, 6));
    }

    @Test void maGiamGiaDuocTinh() {
        DatHangDTO dto = thongTin("COD"); dto.setMaGiamGia("test10");
        DonHang d = donHangService.datHang(khach.getId(), dto, List.of(new DongMua(bienTheId, 1)), false);
        assertEquals(0, BigDecimal.valueOf(20000).compareTo(d.getTienGiam()));
        assertEquals(0, BigDecimal.valueOf(210000).compareTo(d.getTongThanhToan()));
    }

    @Test void quanTriThemVaXoaSanPham() throws Exception {
        mvc.perform(post("/quantri/sanpham").with(la(admin)).with(csrf()).param("tenSanPham", "Áo mới")
                .param("danhMucId", "" + sp.getDanhMuc().getId()).param("thuongHieuId", "" + sp.getThuongHieu().getId())
                .param("gioiTinh", "NAM").param("formDang", "VUA").param("giaBan", "100000"))
                .andExpect(status().is3xxRedirection());
        lamMoi();
        Integer moi = em.createQuery("select s.id from SanPham s where s.tenSanPham='Áo mới'", Integer.class).getSingleResult();
        mvc.perform(post("/quantri/sanpham/" + moi + "/xoa").with(la(admin)).with(csrf())).andExpect(status().is3xxRedirection());
        lamMoi();
        assertNull(em.find(SanPham.class, moi));
    }

    private String chat(MockHttpSession s, String cau) throws Exception {
        mvc.perform(post("/api/chatbot/gui").session(s).with(csrf()).contentType("application/json")
                .content("{\"noiDung\":\"" + cau + "\"}")).andExpect(status().isOk());
        lamMoi();
        var ds = tinRepo.findAll();
        return ds.get(ds.size() - 1).getNoiDung();
    }

    @Test void chatbotTuVanSizeTimSanPhamVaChinhSach() throws Exception {
        MockHttpSession s = new MockHttpSession();
        assertTrue(chat(s, "tư vấn size áo, cao 1m65 nặng 55kg").contains("size M"));
        assertTrue(chat(s, "tìm áo dưới 500k").contains("Áo thun kiểm thử"));
        assertTrue(chat(s, "chính sách đổi trả").contains("7 ngày"));
    }

    @Test void chatbotKhongLoDonHangKhiChuaXacThuc() throws Exception {
        DonHang d = datHang(null, 1);
        MockHttpSession s = new MockHttpSession();
        assertFalse(chat(s, "kiểm tra đơn " + d.getMaDon()).contains("Chờ xác nhận"));
        assertTrue(chat(s, "kiểm tra đơn " + d.getMaDon() + " sdt 0911111111").contains("Chờ xác nhận"));
    }

    @Test void chatbotChuyenNhanVien() throws Exception {
        chat(new MockHttpSession(), "cho mình gặp nhân viên");
        assertEquals(1, hoTroRepo.count());
        assertEquals(TrangThaiPhien.CHO_NHAN_VIEN, hoTroRepo.findAll().get(0).getPhien().getTrangThai());
    }
}
