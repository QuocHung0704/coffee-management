-- Migration 001 (idempotent - chay lai nhieu lan khong sao)
-- 1) DONNHAP: them MaDonNhap lam PK (truoc do PK ghep 3 FK -> khong nhap lai duoc cung mat hang)
-- 2) HANGHOA: doi ten cot SoLuong -> SoLuongTon
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -d QuanLyNhaHang -i docs\sql\001_donnhap_pk_hanghoa_soluongton.sql
SET XACT_ABORT ON;
BEGIN TRAN;

IF COL_LENGTH('DONNHAP', 'MaDonNhap') IS NULL
BEGIN
    ALTER TABLE DONNHAP ADD MaDonNhap varchar(20) NULL;
END;
GO

UPDATE d SET MaDonNhap = 'DN' + RIGHT('00' + CAST(x.rn AS varchar(10)), 2)
FROM DONNHAP d
JOIN (SELECT MaThietBi, MaNhanVien, MaHangHoa,
             ROW_NUMBER() OVER (ORDER BY NgayNhap, MaThietBi, MaHangHoa) rn
      FROM DONNHAP) x
  ON x.MaThietBi = d.MaThietBi AND x.MaNhanVien = d.MaNhanVien AND x.MaHangHoa = d.MaHangHoa
WHERE d.MaDonNhap IS NULL;
GO

ALTER TABLE DONNHAP ALTER COLUMN MaDonNhap varchar(20) NOT NULL;
GO

DECLARE @pk sysname, @cols int;
SELECT @pk = kc.name FROM sys.key_constraints kc
WHERE kc.parent_object_id = OBJECT_ID('DONNHAP') AND kc.type = 'PK';
SELECT @cols = COUNT(*) FROM sys.index_columns ic
JOIN sys.indexes i ON i.object_id = ic.object_id AND i.index_id = ic.index_id
WHERE i.object_id = OBJECT_ID('DONNHAP') AND i.is_primary_key = 1;
IF @pk IS NOT NULL AND @cols > 1
BEGIN
    EXEC('ALTER TABLE DONNHAP DROP CONSTRAINT ' + @pk);
    ALTER TABLE DONNHAP ADD CONSTRAINT PK_DONNHAP PRIMARY KEY (MaDonNhap);
END;
GO

IF COL_LENGTH('HANGHOA', 'SoLuong') IS NOT NULL AND COL_LENGTH('HANGHOA', 'SoLuongTon') IS NULL
BEGIN
    EXEC sp_rename 'HANGHOA.SoLuong', 'SoLuongTon', 'COLUMN';
END;
GO

COMMIT;
