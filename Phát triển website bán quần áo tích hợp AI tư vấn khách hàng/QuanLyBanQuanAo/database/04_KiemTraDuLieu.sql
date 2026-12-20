USE QuanLyBanQuanAoMoi;
GO
-- 1. Số dòng mỗi bảng (phải có đủ 25 bảng)
SELECT t.name AS Bang, SUM(p.rows) AS SoDong FROM sys.tables t
JOIN sys.partitions p ON p.object_id=t.object_id AND p.index_id IN (0,1) GROUP BY t.name ORDER BY t.name;
-- 2. Tài khoản và vai trò
SELECT n.Email, n.HoTen, v.MaVaiTro, n.HoatDong FROM NguoiDung n JOIN VaiTro v ON v.Id=n.MaVaiTro;
-- 3. Sản phẩm, giá và tổng tồn
SELECT s.Id, s.TenSanPham, d.TenDanhMuc, s.GiaBan, s.GiaKhuyenMai, SUM(b.SoLuongTon) AS TongTon
FROM SanPham s JOIN DanhMuc d ON d.Id=s.MaDanhMuc JOIN BienTheSanPham b ON b.MaSanPham=s.Id
GROUP BY s.Id,s.TenSanPham,d.TenDanhMuc,s.GiaBan,s.GiaKhuyenMai ORDER BY s.Id;
-- 4. Tồn kho âm (kết quả phải rỗng)
SELECT * FROM BienTheSanPham WHERE SoLuongTon < 0;
-- 5. Đơn hàng sai tổng tiền (kết quả phải rỗng)
SELECT d.MaDon FROM DonHang d JOIN ChiTietDonHang c ON c.MaDonHang=d.Id
GROUP BY d.MaDon,d.TongTienHang,d.PhiVanChuyen,d.TienGiam,d.TongThanhToan
HAVING SUM(c.ThanhTien)<>d.TongTienHang OR d.TongTienHang+d.PhiVanChuyen-d.TienGiam<>d.TongThanhToan;
-- 6. Biến thể dùng sai bảng size của danh mục (kết quả phải rỗng)
SELECT b.MaSKU FROM BienTheSanPham b JOIN SanPham s ON s.Id=b.MaSanPham JOIN DanhMuc d ON d.Id=s.MaDanhMuc
JOIN KichThuoc k ON k.Id=b.MaKichThuoc WHERE k.LoaiTrangPhuc<>d.LoaiTrangPhuc;
-- 7. Kiểm thử Chatbot: đồ nữ đi làm giá dưới 500.000 còn hàng
SELECT s.TenSanPham, COALESCE(s.GiaKhuyenMai,s.GiaBan) AS Gia FROM SanPham s
WHERE s.GioiTinh IN (N'NU',N'UNISEX') AND s.HoanCanh LIKE N'%đi làm%' AND COALESCE(s.GiaKhuyenMai,s.GiaBan)<=500000
AND EXISTS (SELECT 1 FROM BienTheSanPham b WHERE b.MaSanPham=s.Id AND b.SoLuongTon>0);
-- 8. Tri thức Chatbot, hội thoại, yêu cầu hỗ trợ
SELECT LoaiDuLieu,TieuDe,HoatDong FROM DuLieuTriThuc;
SELECT TOP 50 p.MaPhien,t.NguoiGui,t.NoiDung,t.NgayGui FROM TinNhanChat t JOIN PhienTroChuyen p ON p.Id=t.MaPhienTroChuyen ORDER BY t.Id DESC;
SELECT * FROM YeuCauHoTro ORDER BY Id DESC;
GO
