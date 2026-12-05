SET NOCOUNT ON;
IF DB_ID(N'QuanLyNhaHang') IS NULL
BEGIN
    PRINT N'Đang khôi phục QuanLyNhaHang từ bản sao lưu...';
    RESTORE DATABASE QuanLyNhaHang
        FROM DISK = N'/backup/QuanLyNhaHang.bak'
        WITH MOVE N'QuanLyNhaHang' TO N'/var/opt/mssql/data/QuanLyNhaHang.mdf',
             MOVE N'QuanLyNhaHang_log' TO N'/var/opt/mssql/data/QuanLyNhaHang_log.ldf',
             RECOVERY;
    PRINT N'Khôi phục xong.';
END
ELSE
    PRINT N'QuanLyNhaHang đã có, bỏ qua bước khôi phục.';
