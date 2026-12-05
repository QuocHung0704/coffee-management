-- Tao file QuanLyNhaHang.bak tu DB local de dong goi Docker (COPY_ONLY: khong anh huong chuoi backup, khong doi du lieu)
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -f 65001 -i docker\db\backup-local.sql
-- Ghi ra C:\Users\Public (SQL Server va nguoi dung deu truy cap duoc), sau do chuyen vao dist/coffee-management-docker/db/
SET NOCOUNT ON;
BACKUP DATABASE QuanLyNhaHang TO DISK = N'C:\Users\Public\QuanLyNhaHang.bak'
    WITH COPY_ONLY, INIT, FORMAT, NAME = N'QuanLyNhaHang - Docker';
PRINT N'Đã sao lưu ra C:\Users\Public\QuanLyNhaHang.bak';
