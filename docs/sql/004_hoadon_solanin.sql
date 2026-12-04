-- 004: HOADON.SoLanIn dem so lan da in hoa don, ap gioi han CAIDATINAN.GioiHanIn (idempotent)
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -f 65001 -d QuanLyNhaHang -i docs\sql\004_hoadon_solanin.sql
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF COL_LENGTH('HOADON', 'SoLanIn') IS NULL
BEGIN
    ALTER TABLE HOADON ADD SoLanIn int NOT NULL
        CONSTRAINT DF_HOADON_SoLanIn DEFAULT 0 WITH VALUES;
END;
GO

PRINT N'Đã thêm HOADON.SoLanIn (mặc định 0)';
