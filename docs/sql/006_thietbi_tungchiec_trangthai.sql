-- 006: THIETBI quan ly tung chiec: them TrangThai, tach dong SoLuong > 1 thanh nhieu dong (idempotent)
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -f 65001 -d QuanLyNhaHang -i docs\sql\006_thietbi_tungchiec_trangthai.sql
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF COL_LENGTH('THIETBI', 'TrangThai') IS NULL
BEGIN
    ALTER TABLE THIETBI ADD TrangThai nvarchar(50) NOT NULL
        CONSTRAINT DF_THIETBI_TrangThai DEFAULT N'Đang sử dụng' WITH VALUES;
END;
GO

BEGIN TRANSACTION;

;WITH So AS (
    SELECT TOP (100) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS N
    FROM sys.all_objects
)
INSERT INTO THIETBI (MaThietBi, TenThietBi, SoLuong, GhiChu, NgayMua, DonGiaMua, TrangThai)
SELECT t.MaThietBi + '-' + CAST(So.N AS varchar(3)), t.TenThietBi, 1, t.GhiChu, t.NgayMua, t.DonGiaMua, t.TrangThai
FROM THIETBI t
JOIN So ON So.N BETWEEN 2 AND t.SoLuong
WHERE t.SoLuong > 1
  AND NOT EXISTS (SELECT 1 FROM THIETBI x WHERE x.MaThietBi = t.MaThietBi + '-' + CAST(So.N AS varchar(3)));

UPDATE THIETBI SET TrangThai = N'Đã thanh lý' WHERE SoLuong = 0;
UPDATE THIETBI SET SoLuong = 1 WHERE SoLuong <> 1;

COMMIT;
GO

PRINT N'Đã thêm THIETBI.TrangThai và tách thiết bị thành từng chiếc';
