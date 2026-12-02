-- 002: du lieu mau de demo (idempotent, chi them moi, khong dung du lieu cu)
-- Chay: sqlcmd -S .\SQLEXPRESS -E -C -f 65001 -d QuanLyNhaHang -i docs\sql\002_du_lieu_mau.sql
SET NOCOUNT ON;
SET XACT_ABORT ON;
BEGIN TRAN;

DECLARE @homNay datetime = CAST(CAST(GETDATE() AS date) AS datetime);
DECLARE @ngay date = CAST(GETDATE() AS date);

INSERT INTO DONVITINH (MaDonViTinh, TenDonVi)
SELECT v.Ma, v.Ten FROM (VALUES
    ('DVT10', N'Kg'), ('DVT11', N'Lít'), ('DVT12', N'Hộp'), ('DVT13', N'Gói'), ('DVT14', N'Chai')
) v(Ma, Ten)
WHERE NOT EXISTS (SELECT 1 FROM DONVITINH x WHERE x.MaDonViTinh = v.Ma);

INSERT INTO CHUCVU (MaChucVu, TenChucVu, Luong)
SELECT v.Ma, v.Ten, v.Luong FROM (VALUES
    ('CV10', N'Pha chế', 7500000), ('CV11', N'Thu ngân', 7000000)
) v(Ma, Ten, Luong)
WHERE NOT EXISTS (SELECT 1 FROM CHUCVU x WHERE x.MaChucVu = v.Ma);

INSERT INTO TAIKHOAN (MaTaiKhoan, TenDangNhap, SoDienThoai, QuyenHan, Anh, MatKhau)
SELECT v.Ma, v.TenDN, v.Sdt, 'NhanVien', NULL, '123456' FROM (VALUES
    ('TK10', 'nv10', '0901000010'), ('TK11', 'nv11', '0901000011'), ('TK12', 'nv12', '0901000012')
) v(Ma, TenDN, Sdt)
WHERE NOT EXISTS (SELECT 1 FROM TAIKHOAN x WHERE x.MaTaiKhoan = v.Ma OR x.TenDangNhap = v.TenDN);

INSERT INTO NHANVIEN (MaNhanVien, MaChucVu, MaTaiKhoan, HoVaTen, DiaChi, SoDienThoai)
SELECT v.Ma, v.CV, v.TK, v.Ten, v.DiaChi, v.Sdt FROM (VALUES
    ('NV10', 'CV10', 'TK10', N'Nguyễn Minh Anh', N'12 Lê Lợi, Quận 1, TP.HCM', '0901000010'),
    ('NV11', 'CV11', 'TK11', N'Trần Thu Hà', N'45 Nguyễn Trãi, Quận 5, TP.HCM', '0901000011'),
    ('NV12', 'CV10', 'TK12', N'Lê Quốc Bảo', N'88 Cách Mạng Tháng 8, Quận 3, TP.HCM', '0901000012')
) v(Ma, CV, TK, Ten, DiaChi, Sdt)
WHERE NOT EXISTS (SELECT 1 FROM NHANVIEN x WHERE x.MaNhanVien = v.Ma);

INSERT INTO BAN (MaBan, TenBan, TrangThai)
SELECT v.Ma, v.Ten, N'Trống' FROM (VALUES
    ('B04', N'Bàn 4'), ('B05', N'Bàn 5'), ('B06', N'Bàn 6'), ('B07', N'Bàn 7'), ('B08', N'Bàn 8'),
    ('B09', N'Bàn 9'), ('B10', N'Bàn 10'), ('B11', N'Bàn sân vườn 1'), ('B12', N'Bàn sân vườn 2')
) v(Ma, Ten)
WHERE NOT EXISTS (SELECT 1 FROM BAN x WHERE x.MaBan = v.Ma);

INSERT INTO KHUYENMAI (MaKhuyenMai, TenKhuyenMai, NgayBatDau, NgayKetThuc, LoaiKhuyenMai, GiaTriGiam, TrangThai, MoTa)
SELECT v.Ma, v.Ten, v.BatDau, v.KetThuc, v.Loai, v.Giam, v.TrangThai, v.MoTa FROM (VALUES
    ('KM10', N'Giảm 10% cuối năm', DATEADD(day, -45, @ngay), DATEADD(day, 45, @ngay), N'Phần trăm', 10, N'Đang áp dụng', N'Giảm 10% cho mọi hóa đơn'),
    ('KM11', N'Giảm 20.000đ', DATEADD(day, -40, @ngay), DATEADD(day, 30, @ngay), N'Tiền mặt', 20000, N'Đang áp dụng', N'Giảm thẳng 20.000đ'),
    ('KM12', N'Khách quen giảm 5%', NULL, NULL, N'Phần trăm', 5, N'Đang áp dụng', N'Áp dụng không giới hạn thời gian'),
    ('KM13', N'Khai trương giảm 30%', DATEADD(day, -400, @ngay), DATEADD(day, -380, @ngay), N'Phần trăm', 30, N'Ngừng áp dụng', N'Chương trình đã kết thúc')
) v(Ma, Ten, BatDau, KetThuc, Loai, Giam, TrangThai, MoTa)
WHERE NOT EXISTS (SELECT 1 FROM KHUYENMAI x WHERE x.MaKhuyenMai = v.Ma);

INSERT INTO THUCDON (MaThucDon, MaNhanVien, TenMon, GiaTien, TrangThai)
SELECT v.Ma, 'NV01', v.Ten, v.Gia, v.TrangThai FROM (VALUES
    ('TD20', N'Cà phê đen đá', 25000, N'Còn món'),
    ('TD21', N'Cà phê sữa đá', 29000, N'Còn món'),
    ('TD22', N'Bạc xỉu', 32000, N'Còn món'),
    ('TD23', N'Cappuccino', 45000, N'Còn món'),
    ('TD24', N'Latte', 45000, N'Còn món'),
    ('TD25', N'Americano', 39000, N'Còn món'),
    ('TD26', N'Trà đào cam sả', 42000, N'Còn món'),
    ('TD27', N'Trà vải', 39000, N'Còn món'),
    ('TD28', N'Trà sữa trân châu', 35000, N'Còn món'),
    ('TD29', N'Matcha đá xay', 55000, N'Còn món'),
    ('TD30', N'Sinh tố bơ', 45000, N'Còn món'),
    ('TD31', N'Sinh tố xoài', 42000, N'Còn món'),
    ('TD32', N'Nước cam ép', 35000, N'Còn món'),
    ('TD33', N'Bánh croissant', 30000, N'Còn món'),
    ('TD34', N'Bánh tiramisu', 48000, N'Hết món'),
    ('TD35', N'Bánh mì que', 20000, N'Hết món')
) v(Ma, Ten, Gia, TrangThai)
WHERE NOT EXISTS (SELECT 1 FROM THUCDON x WHERE x.MaThucDon = v.Ma);

INSERT INTO THIETBI (MaThietBi, TenThietBi, SoLuong, GhiChu, NgayMua, DonGiaMua)
SELECT v.Ma, v.Ten, v.SL, v.GhiChu, DATEADD(day, v.TruNgay, @ngay), v.Gia FROM (VALUES
    ('TB10', N'Máy pha cà phê Espresso', 1, N'Bảo hành 24 tháng', -300, 45000000),
    ('TB11', N'Máy xay sinh tố', 2, NULL, -200, 2500000),
    ('TB12', N'Tủ lạnh 2 cánh', 1, N'Đặt tại quầy pha chế', -250, 15000000)
) v(Ma, Ten, SL, GhiChu, TruNgay, Gia)
WHERE NOT EXISTS (SELECT 1 FROM THIETBI x WHERE x.MaThietBi = v.Ma);

INSERT INTO HANGHOA (MaHangHoa, MaDonViTinh, TenHangHoa, SoLuongTon, DonGia)
SELECT v.Ma, v.DVT, v.Ten, v.Ton, v.Gia FROM (VALUES
    ('HH10', 'DVT10', N'Cà phê hạt Robusta', 18, 220000),
    ('HH11', 'DVT10', N'Cà phê hạt Arabica', 8, 350000),
    ('HH12', 'DVT12', N'Sữa tươi không đường', 40, 32000),
    ('HH13', 'DVT12', N'Sữa đặc', 30, 25000),
    ('HH14', 'DVT10', N'Đường cát', 15, 22000),
    ('HH15', 'DVT13', N'Trà đen', 20, 45000),
    ('HH16', 'DVT13', N'Bột matcha', 6, 180000),
    ('HH17', 'DVT12', N'Đào ngâm', 12, 55000),
    ('HH18', 'DVT14', N'Siro vải', 5, 160000),
    ('HH19', 'DVT10', N'Cam tươi', 10, 35000)
) v(Ma, DVT, Ten, Ton, Gia)
WHERE NOT EXISTS (SELECT 1 FROM HANGHOA x WHERE x.MaHangHoa = v.Ma);

INSERT INTO CHITIETTHUCDON (MaHangHoa, MaThucDon, KhoiLuong, DonViTinh)
SELECT v.HH, v.TD, v.KL, v.DVT FROM (VALUES
    ('HH10', 'TD20', 20, N'gram'),
    ('HH10', 'TD21', 20, N'gram'), ('HH13', 'TD21', 30, N'ml'),
    ('HH10', 'TD22', 10, N'gram'), ('HH13', 'TD22', 30, N'ml'), ('HH12', 'TD22', 60, N'ml'),
    ('HH11', 'TD23', 18, N'gram'), ('HH12', 'TD23', 150, N'ml'),
    ('HH11', 'TD24', 18, N'gram'), ('HH12', 'TD24', 200, N'ml'),
    ('HH11', 'TD25', 18, N'gram'),
    ('HH15', 'TD26', 5, N'gram'), ('HH17', 'TD26', 50, N'gram'),
    ('HH15', 'TD27', 5, N'gram'), ('HH18', 'TD27', 30, N'ml'),
    ('HH16', 'TD29', 10, N'gram'), ('HH12', 'TD29', 150, N'ml'),
    ('HH19', 'TD32', 300, N'gram')
) v(HH, TD, KL, DVT)
WHERE NOT EXISTS (SELECT 1 FROM CHITIETTHUCDON x WHERE x.MaHangHoa = v.HH AND x.MaThucDon = v.TD);

CREATE TABLE #hd (Ma varchar(20), TruNgay int, Phut int, KM varchar(20), TrangThai nvarchar(50), Ban varchar(20), NV varchar(20));
INSERT INTO #hd VALUES
    ('HDM001', 0, 480, NULL, N'Đã thanh toán', 'B04', 'NV10'),
    ('HDM002', 0, 540, 'KM10', N'Đã thanh toán', 'B05', 'NV11'),
    ('HDM003', 0, 600, NULL, N'Đã thanh toán', 'B06', 'NV02'),
    ('HDM004', 0, 660, NULL, N'Đã hủy', 'B07', 'NV10'),
    ('HDM005', 1, 450, NULL, N'Đã thanh toán', 'B04', 'NV11'),
    ('HDM006', 1, 720, 'KM11', N'Đã thanh toán', 'B08', 'NV12'),
    ('HDM007', 1, 1140, NULL, N'Đã thanh toán', 'B09', 'NV10'),
    ('HDM008', 2, 500, NULL, N'Đã thanh toán', 'B05', 'NV02'),
    ('HDM009', 2, 900, 'KM10', N'Đã thanh toán', 'B10', 'NV11'),
    ('HDM010', 3, 560, NULL, N'Đã thanh toán', 'B06', 'NV12'),
    ('HDM011', 3, 1200, NULL, N'Đã thanh toán', 'B11', 'NV10'),
    ('HDM012', 4, 610, 'KM12', N'Đã thanh toán', 'B12', 'NV11'),
    ('HDM013', 5, 480, NULL, N'Đã thanh toán', 'B04', 'NV02'),
    ('HDM014', 5, 1080, NULL, N'Đã hủy', 'B07', 'NV12'),
    ('HDM015', 6, 700, 'KM10', N'Đã thanh toán', 'B08', 'NV10'),
    ('HDM016', 7, 520, NULL, N'Đã thanh toán', 'B09', 'NV11'),
    ('HDM017', 8, 1150, NULL, N'Đã thanh toán', 'B10', 'NV12'),
    ('HDM018', 9, 600, 'KM11', N'Đã thanh toán', 'B05', 'NV02'),
    ('HDM019', 10, 840, NULL, N'Đã thanh toán', 'B06', 'NV10'),
    ('HDM020', 12, 470, NULL, N'Đã thanh toán', 'B11', 'NV11'),
    ('HDM021', 13, 1020, 'KM12', N'Đã thanh toán', 'B12', 'NV12'),
    ('HDM022', 15, 560, NULL, N'Đã thanh toán', 'B04', 'NV02'),
    ('HDM023', 16, 1170, NULL, N'Đã thanh toán', 'B07', 'NV10'),
    ('HDM024', 18, 640, 'KM10', N'Đã thanh toán', 'B08', 'NV11'),
    ('HDM025', 19, 900, NULL, N'Đã thanh toán', 'B09', 'NV12'),
    ('HDM026', 21, 510, NULL, N'Đã thanh toán', 'B10', 'NV02'),
    ('HDM027', 22, 1230, 'KM11', N'Đã hủy', 'B05', 'NV10'),
    ('HDM028', 24, 600, NULL, N'Đã thanh toán', 'B06', 'NV11'),
    ('HDM029', 25, 780, NULL, N'Đã thanh toán', 'B11', 'NV12'),
    ('HDM030', 27, 480, 'KM12', N'Đã thanh toán', 'B12', 'NV02'),
    ('HDM031', 28, 1110, NULL, N'Đã thanh toán', 'B04', 'NV10'),
    ('HDM032', 29, 690, NULL, N'Đã thanh toán', 'B07', 'NV11');

CREATE TABLE #ct (HD varchar(20), TD varchar(20), SL int);
INSERT INTO #ct VALUES
    ('HDM001', 'TD20', 2), ('HDM001', 'TD33', 1),
    ('HDM002', 'TD23', 1), ('HDM002', 'TD24', 1), ('HDM002', 'TD34', 2),
    ('HDM003', 'TD26', 3),
    ('HDM004', 'TD21', 1),
    ('HDM005', 'TD21', 2), ('HDM005', 'TD35', 2),
    ('HDM006', 'TD29', 1), ('HDM006', 'TD30', 1), ('HDM006', 'TD28', 2),
    ('HDM007', 'TD22', 2), ('HDM007', 'TD27', 1),
    ('HDM008', 'TD20', 1), ('HDM008', 'TD25', 1),
    ('HDM009', 'TD26', 2), ('HDM009', 'TD31', 2), ('HDM009', 'TD33', 2),
    ('HDM010', 'TD21', 3),
    ('HDM011', 'TD28', 2), ('HDM011', 'TD32', 1),
    ('HDM012', 'TD23', 2), ('HDM012', 'TD34', 1),
    ('HDM013', 'TD20', 1), ('HDM013', 'TD22', 1), ('HDM013', 'TD35', 1),
    ('HDM014', 'TD30', 1),
    ('HDM015', 'TD24', 2), ('HDM015', 'TD29', 1), ('HDM015', 'TD33', 1), ('HDM015', 'TD27', 1),
    ('HDM016', 'TD21', 2),
    ('HDM017', 'TD26', 1), ('HDM017', 'TD28', 1),
    ('HDM018', 'TD25', 2), ('HDM018', 'TD34', 1),
    ('HDM019', 'TD31', 2),
    ('HDM020', 'TD20', 3), ('HDM020', 'TD33', 2),
    ('HDM021', 'TD23', 1), ('HDM021', 'TD30', 1),
    ('HDM022', 'TD22', 2),
    ('HDM023', 'TD27', 2), ('HDM023', 'TD32', 2),
    ('HDM024', 'TD29', 2), ('HDM024', 'TD24', 1), ('HDM024', 'TD34', 1),
    ('HDM025', 'TD21', 1), ('HDM025', 'TD35', 1),
    ('HDM026', 'TD26', 2),
    ('HDM027', 'TD28', 3),
    ('HDM028', 'TD20', 2), ('HDM028', 'TD25', 1),
    ('HDM029', 'TD30', 1), ('HDM029', 'TD31', 1),
    ('HDM030', 'TD23', 2), ('HDM030', 'TD33', 2),
    ('HDM031', 'TD22', 1), ('HDM031', 'TD28', 1),
    ('HDM032', 'TD24', 2);

INSERT INTO HOADON (MaHoaDon, MaKhuyenMai, TongGiaTien, NgayGio, TrangThai)
SELECT h.Ma, h.KM, 0, DATEADD(minute, h.Phut, DATEADD(day, -h.TruNgay, @homNay)), h.TrangThai
FROM #hd h
WHERE NOT EXISTS (SELECT 1 FROM HOADON x WHERE x.MaHoaDon = h.Ma);

INSERT INTO CHITIETHOADON (MaThucDon, MaHoaDon, SoLuong, GiaTaiThoiDiemBan, ThanhTien)
SELECT c.TD, c.HD, c.SL, t.GiaTien, c.SL * t.GiaTien
FROM #ct c
JOIN THUCDON t ON t.MaThucDon = c.TD
WHERE NOT EXISTS (SELECT 1 FROM CHITIETHOADON x WHERE x.MaHoaDon = c.HD AND x.MaThucDon = c.TD);

INSERT INTO CHITIETDATBAN (MaBan, MaNhanVien, MaHoaDon, TenKhachHang, SdtKhachHang, NgayGioDatBan)
SELECT h.Ban, h.NV, h.Ma, NULL, NULL, x.NgayGio
FROM #hd h
JOIN HOADON x ON x.MaHoaDon = h.Ma
WHERE NOT EXISTS (SELECT 1 FROM CHITIETDATBAN d WHERE d.MaHoaDon = h.Ma);

UPDATE h SET TongGiaTien = ROUND(t.TamTinh - g.Giam, 0)
FROM HOADON h
CROSS APPLY (SELECT ISNULL(SUM(c.ThanhTien), 0) AS TamTinh FROM CHITIETHOADON c WHERE c.MaHoaDon = h.MaHoaDon) t
LEFT JOIN KHUYENMAI k ON k.MaKhuyenMai = h.MaKhuyenMai
CROSS APPLY (SELECT CASE
        WHEN k.LoaiKhuyenMai = N'Phần trăm' THEN t.TamTinh * k.GiaTriGiam / 100
        WHEN k.LoaiKhuyenMai = N'Tiền mặt' THEN CASE WHEN k.GiaTriGiam > t.TamTinh THEN t.TamTinh ELSE k.GiaTriGiam END
        ELSE 0 END AS Giam) g
WHERE h.MaHoaDon IN (SELECT Ma FROM #hd);

INSERT INTO DONNHAP (MaDonNhap, MaThietBi, MaNhanVien, MaHangHoa, NgayNhap, TongTien, SoLuong)
SELECT v.Ma, 'TB10', v.NV, v.HH, DATEADD(day, -v.TruNgay, @ngay), v.SL * hh.DonGia, v.SL
FROM (VALUES
    ('DNM01', 'NV10', 'HH10', 28, 10),
    ('DNM02', 'NV10', 'HH12', 25, 24),
    ('DNM03', 'NV12', 'HH16', 20, 3),
    ('DNM04', 'NV12', 'HH17', 14, 6),
    ('DNM05', 'NV10', 'HH19', 3, 8)
) v(Ma, NV, HH, TruNgay, SL)
JOIN HANGHOA hh ON hh.MaHangHoa = v.HH
WHERE NOT EXISTS (SELECT 1 FROM DONNHAP x WHERE x.MaDonNhap = v.Ma);

INSERT INTO DONXUAT (MaDonXuat, MaNhanVien, MaHangHoa, TongTienXuat, NgayXuat, SoLuong)
SELECT v.Ma, v.NV, v.HH, v.SL * hh.DonGia, DATEADD(day, -v.TruNgay, @ngay), v.SL
FROM (VALUES
    ('DXM01', 'NV10', 'HH10', 20, 4),
    ('DXM02', 'NV12', 'HH12', 10, 12),
    ('DXM03', 'NV10', 'HH17', 5, 2)
) v(Ma, NV, HH, TruNgay, SL)
JOIN HANGHOA hh ON hh.MaHangHoa = v.HH
WHERE NOT EXISTS (SELECT 1 FROM DONXUAT x WHERE x.MaDonXuat = v.Ma);

INSERT INTO CHITIEU (MaChiTieu, MaTaiKhoan, SoTien, TaiKhoanChi, NgayChi, KhoanChi)
SELECT v.Ma, 'TK01', v.Tien, v.Nguon, DATEADD(day, -v.TruNgay, @ngay), v.Khoan FROM (VALUES
    ('CTM01', 8500000, N'Tiền mặt', 29, N'Tiền thuê mặt bằng'),
    ('CTM02', 1850000, N'Chuyển khoản', 27, N'Tiền điện'),
    ('CTM03', 420000, N'Chuyển khoản', 27, N'Tiền nước'),
    ('CTM04', 300000, N'Chuyển khoản', 25, N'Internet'),
    ('CTM05', 650000, N'Tiền mặt', 18, N'Mua ly nhựa, ống hút'),
    ('CTM06', 1200000, N'Tiền mặt', 12, N'Sửa máy xay sinh tố'),
    ('CTM07', 500000, N'Tiền mặt', 6, N'In menu mới'),
    ('CTM08', 350000, N'Tiền mặt', 2, N'Vệ sinh máy lạnh')
) v(Ma, Tien, Nguon, TruNgay, Khoan)
WHERE NOT EXISTS (SELECT 1 FROM CHITIEU x WHERE x.MaChiTieu = v.Ma);

DROP TABLE #hd;
DROP TABLE #ct;

COMMIT;
PRINT N'Đã nạp dữ liệu mẫu 002';
