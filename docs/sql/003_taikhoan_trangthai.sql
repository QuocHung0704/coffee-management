-- 003: TAIKHOAN.TrangThai de duyet tai khoan tu dang ky (idempotent)
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -f 65001 -d QuanLyNhaHang -i docs\sql\003_taikhoan_trangthai.sql
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF COL_LENGTH('TAIKHOAN', 'TrangThai') IS NULL
BEGIN
    ALTER TABLE TAIKHOAN ADD TrangThai nvarchar(50) NOT NULL
        CONSTRAINT DF_TAIKHOAN_TrangThai DEFAULT N'Hoạt động' WITH VALUES;
END;
GO

IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
           WHERE TABLE_NAME = 'NHANVIEN' AND COLUMN_NAME = 'MaChucVu' AND IS_NULLABLE = 'NO')
BEGIN
    ALTER TABLE NHANVIEN ALTER COLUMN MaChucVu varchar(20) NULL;
END;
GO

PRINT N'Đã thêm TAIKHOAN.TrangThai, cho phép NHANVIEN.MaChucVu NULL';
