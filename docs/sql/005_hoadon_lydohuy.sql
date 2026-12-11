-- 005: HOADON.LyDoHuy luu ly do khi hoa don chuyen sang 'Da huy' (idempotent)
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -f 65001 -d QuanLyNhaHang -i docs\sql\005_hoadon_lydohuy.sql
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF COL_LENGTH('HOADON', 'LyDoHuy') IS NULL
BEGIN
    ALTER TABLE HOADON ADD LyDoHuy nvarchar(255) NULL;
END;
GO

PRINT N'Đã thêm HOADON.LyDoHuy';
