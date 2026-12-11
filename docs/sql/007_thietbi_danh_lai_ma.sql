-- 007: Danh lai ma THIETBI thanh TB01, TB02... theo thu tu ten -> ngay mua -> ma cu (may cung loai co ma lien nhau)
-- Cap nhat DONNHAP.MaThietBi theo ma moi. Chay lai khong doi gi neu ma da dung thu tu.
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -f 65001 -d QuanLyNhaHang -i docs\sql\007_thietbi_danh_lai_ma.sql
SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRANSACTION;

DECLARE @SoThietBi int = (SELECT COUNT(*) FROM THIETBI);
DECLARE @DoRong int = CASE WHEN @SoThietBi > 99 THEN LEN(CAST(@SoThietBi AS varchar(10))) ELSE 2 END;

;WITH Nguon AS (
    SELECT MaThietBi, TenThietBi, NgayMua,
           CASE WHEN CHARINDEX('-', MaThietBi) > 0
                     AND TRY_CAST(SUBSTRING(MaThietBi, CHARINDEX('-', MaThietBi) + 1, 20) AS int) IS NOT NULL
                THEN LEFT(MaThietBi, CHARINDEX('-', MaThietBi) - 1) ELSE MaThietBi END AS MaGoc,
           CASE WHEN CHARINDEX('-', MaThietBi) > 0
                     AND TRY_CAST(SUBSTRING(MaThietBi, CHARINDEX('-', MaThietBi) + 1, 20) AS int) IS NOT NULL
                THEN TRY_CAST(SUBSTRING(MaThietBi, CHARINDEX('-', MaThietBi) + 1, 20) AS int) ELSE 1 END AS ThuTuPhu
    FROM THIETBI
)
SELECT MaThietBi AS MaCu,
       'TB' + RIGHT(REPLICATE('0', @DoRong)
           + CAST(ROW_NUMBER() OVER (ORDER BY TenThietBi, NgayMua, MaGoc, ThuTuPhu) AS varchar(10)), @DoRong) AS MaMoi
INTO #DoiMa
FROM Nguon;

DELETE FROM #DoiMa WHERE MaCu = MaMoi;

INSERT INTO THIETBI (MaThietBi, TenThietBi, SoLuong, GhiChu, NgayMua, DonGiaMua, TrangThai)
SELECT '~' + d.MaMoi, t.TenThietBi, t.SoLuong, t.GhiChu, t.NgayMua, t.DonGiaMua, t.TrangThai
FROM #DoiMa d JOIN THIETBI t ON t.MaThietBi = d.MaCu;

UPDATE dn SET MaThietBi = '~' + d.MaMoi
FROM DONNHAP dn JOIN #DoiMa d ON dn.MaThietBi = d.MaCu;

DELETE t FROM THIETBI t JOIN #DoiMa d ON t.MaThietBi = d.MaCu;

INSERT INTO THIETBI (MaThietBi, TenThietBi, SoLuong, GhiChu, NgayMua, DonGiaMua, TrangThai)
SELECT d.MaMoi, t.TenThietBi, t.SoLuong, t.GhiChu, t.NgayMua, t.DonGiaMua, t.TrangThai
FROM #DoiMa d JOIN THIETBI t ON t.MaThietBi = '~' + d.MaMoi;

UPDATE dn SET MaThietBi = d.MaMoi
FROM DONNHAP dn JOIN #DoiMa d ON dn.MaThietBi = '~' + d.MaMoi;

DELETE t FROM THIETBI t JOIN #DoiMa d ON t.MaThietBi = '~' + d.MaMoi;

SELECT MaCu, MaMoi FROM #DoiMa ORDER BY MaMoi;
DROP TABLE #DoiMa;

COMMIT;
GO

PRINT N'Đã đánh lại mã thiết bị theo dạng TB01, TB02...';
