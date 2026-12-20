-- Chạy file này nếu CSDL đã được tạo từ trước (bản mới của 02_TaoBang.sql đã có sẵn cột này).
USE QuanLyBanQuanAoMoi;
GO
IF COL_LENGTH('ThanhToan', 'AnhChungTu') IS NULL
    ALTER TABLE ThanhToan ADD AnhChungTu NVARCHAR(300) NULL;
GO
