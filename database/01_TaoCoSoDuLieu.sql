-- 01. Tạo cơ sở dữ liệu. CẢNH BÁO: xóa database cũ cùng tên (mất toàn bộ dữ liệu cũ).
USE master;
GO
IF DB_ID(N'QuanLyBanQuanAoMoi') IS NOT NULL
BEGIN
    ALTER DATABASE QuanLyBanQuanAoMoi SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QuanLyBanQuanAoMoi;
END
GO
CREATE DATABASE QuanLyBanQuanAoMoi COLLATE Vietnamese_CI_AS;
GO
