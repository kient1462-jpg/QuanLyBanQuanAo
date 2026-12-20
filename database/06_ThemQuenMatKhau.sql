-- Chạy file này nếu CSDL đã được tạo từ trước (bản mới của 02_TaoBang.sql đã có sẵn các cột này).
USE QuanLyBanQuanAoMoi;
GO
IF COL_LENGTH('NguoiDung', 'MaDatLai') IS NULL
    ALTER TABLE NguoiDung ADD MaDatLai NVARCHAR(64) NULL;
IF COL_LENGTH('NguoiDung', 'HanDatLai') IS NULL
    ALTER TABLE NguoiDung ADD HanDatLai DATETIME2 NULL;
GO
