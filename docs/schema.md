# Schema DB `QuanLyNhaHang` (SQL Server)

Cập nhật: 2026-12-03, sau migration 003. Nguồn chuẩn là DB; sửa schema thì cập nhật file này (skill `/db-inspect`).

Ký hiệu: `PK` khóa chính · `→BANG` khóa ngoại · `!` NOT NULL · `nv` = nvarchar (cần `@Nationalized`) · `v` = varchar · `dec` = decimal(18,2)

## Danh mục
| Bảng → Entity | Cột |
|---|---|
| BAN → `Ban` | MaBan v20 PK · TenBan nv100! · TrangThai nv50 |
| DONVITINH → `DonViTinh` | MaDonViTinh v20 PK · TenDonVi nv50! |
| CHUCVU → `ChucVu` | MaChucVu v20 PK · TenChucVu nv100! · Luong dec! |
| KHUYENMAI → `KhuyenMai` | MaKhuyenMai v20 PK · TenKhuyenMai nv150! · NgayBatDau date · NgayKetThuc date · LoaiKhuyenMai nv50 · GiaTriGiam dec · TrangThai nv50 · MoTa nv255 |
| THIETBI → `ThietBi` | MaThietBi v20 PK (quản lý tự nhập) · TenThietBi nv150! · SoLuong int! (luôn 1, mỗi dòng 1 chiếc, migration 006) · GhiChu nv255 · NgayMua date · DonGiaMua dec · TrangThai nv50! (mặc định `Đang sử dụng`, migration 006) |
| CAIDATINAN → `CaiDatIn` | MaCaiDat v20 PK · KhoGiay v20! · MayIn nv100! · GioiHanIn int! |

## Nhân sự
| Bảng → Entity | Cột |
|---|---|
| TAIKHOAN → `TaiKhoan` | MaTaiKhoan v20 PK · TenDangNhap v50! UNIQUE · SoDienThoai v15 · QuyenHan nv50 · Anh nv255 · MatKhau v255! (BCrypt) · TrangThai nv50! (mặc định `Hoạt động`) |
| NHANVIEN → `NhanVien` | MaNhanVien v20 PK · MaChucVu →CHUCVU (NULL = chưa phân chức vụ) · MaTaiKhoan →TAIKHOAN! · HoVaTen nv100! · DiaChi nv255 · SoDienThoai v15 |
| CHITIEU → `ChiTieu` | MaChiTieu v20 PK · MaTaiKhoan →TAIKHOAN! · SoTien dec! · TaiKhoanChi nv100 (nguồn tiền) · NgayChi date · KhoanChi nv100 (nội dung) |

## Bán hàng
| Bảng → Entity | Cột |
|---|---|
| THUCDON → `ThucDon` | MaThucDon v20 PK · MaNhanVien →NHANVIEN! (người tạo) · TenMon nv150! · GiaTien dec! · TrangThai nv50 |
| HOADON → `HoaDon` | MaHoaDon v20 PK · MaKhuyenMai →KHUYENMAI · TongGiaTien dec! (đã trừ KM) · NgayGio datetime! · TrangThai nv50 · SoLanIn int! (mặc định 0, migration 004) · LyDoHuy nv255 (lý do khi `Đã hủy`, migration 005) |
| CHITIETHOADON → `ChiTietHoaDon` | PK(MaThucDon →THUCDON, MaHoaDon →HOADON) · SoLuong int! · GiaTaiThoiDiemBan dec! · ThanhTien dec! |
| CHITIETDATBAN → `ChiTietDatBan` | PK(MaBan →BAN, MaNhanVien →NHANVIEN, MaHoaDon →HOADON) · TenKhachHang nv100 · SdtKhachHang v15 · NgayGioDatBan datetime! |

## Kho
| Bảng → Entity | Cột |
|---|---|
| HANGHOA → `HangHoa` | MaHangHoa v20 PK · MaDonViTinh →DONVITINH! · TenHangHoa nv150! · SoLuongTon int! · DonGia dec! |
| CHITIETTHUCDON → `ChiTietThucDon` | PK(MaHangHoa →HANGHOA, MaThucDon →THUCDON) · KhoiLuong float · DonViTinh nv50 |
| DONNHAP → `DonNhap` | MaDonNhap v20 PK · MaThietBi →THIETBI! · MaNhanVien →NHANVIEN! · MaHangHoa →HANGHOA! · NgayNhap date! · TongTien dec! · SoLuong int! |
| DONXUAT → `DonXuat` | MaDonXuat v20 PK · MaNhanVien →NHANVIEN! · MaHangHoa →HANGHOA! · TongTienXuat dec! · NgayXuat date! · SoLuong int! |

## Ghi chú mapping
- Bảng PK ghép dùng `@EmbeddedId` (class lồng `Id`) + `@MapsId` cho từng quan hệ.
- `@ManyToOne` để mặc định (EAGER), không khai báo `@OneToMany`; lấy danh sách con bằng repository.
- Kiểu Java: dec → `BigDecimal`, date → `LocalDate`, datetime → `LocalDateTime`, float → `Double`, int → `Integer`.
- Prefix mã tự sinh đang dùng: `HD` hóa đơn, `DN` đơn nhập, `DX` đơn xuất, `CT` chi tiêu.
