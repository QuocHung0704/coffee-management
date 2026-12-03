# Quy tắc nghiệp vụ

## Phân quyền (chỉ 2 quyền)
| QuyenHan trong DB | Role | Được làm |
|---|---|---|
| `Admin` | Quản lý (`ROLE_ADMIN`) | Tất cả, gồm mọi URL `/admin/**` |
| còn lại (`NhanVien`, `Bep` cũ...) | Nhân viên (`ROLE_NHANVIEN`) | Bán hàng `/ban-hang/**`, xem hóa đơn `/hoa-don/**`, dashboard |

Quản lý-only (`/admin/...`): bàn, thực đơn, hàng hóa, đơn vị tính, kho, thiết bị, nhân viên, chức vụ, tài khoản, khuyến mãi, chi tiêu, thống kê, cài đặt in.

## Giá trị trạng thái (dùng hằng số trong `constant/`)
| Cột | Giá trị |
|---|---|
| BAN.TrangThai | `Trống` · `Có khách` · `Đã đặt` |
| HOADON.TrangThai | `Chưa thanh toán` · `Đã thanh toán` · `Đã hủy` |
| THUCDON.TrangThai | `Còn món` · `Hết món` (NULL = Còn món) |
| KHUYENMAI.TrangThai | `Đang áp dụng` · `Ngừng áp dụng` |
| KHUYENMAI.LoaiKhuyenMai | `Phần trăm` · `Tiền mặt` |
| TAIKHOAN.TrangThai | `Hoạt động` · `Chờ duyệt` |

## Đăng ký tài khoản
- Trang `/dang-ky` (không cần đăng nhập): nhập họ tên, SĐT, tên đăng nhập, mật khẩu. Không chọn chức vụ/quyền.
- Tạo TAIKHOAN (`QuyenHan = NhanVien`, `Chờ duyệt`, mật khẩu BCrypt) + NHANVIEN (`MaChucVu = NULL`).
- Tài khoản `Chờ duyệt` không đăng nhập được. Quản lý duyệt tại `/admin/tai-khoan/cho-duyet` → `Hoạt động`; từ chối → xóa cả NHANVIEN và TAIKHOAN.
- Chức vụ do Quản lý phân trong module Nhân viên.
- Quên mật khẩu: hiện chỉ có link trên giao diện, chưa có chức năng.

## Luồng bán hàng
1. **Mở bàn**: chọn bàn → tạo HOADON (`Chưa thanh toán`, TongGiaTien = 0, NgayGio = now) + 1 dòng CHITIETDATBAN (bàn, nhân viên đang đăng nhập, tên/SĐT khách tùy chọn) → BAN = `Có khách`. Nếu bàn đã có hóa đơn `Chưa thanh toán` thì mở hóa đơn đó, không tạo mới.
2. **Gọi món**: chỉ món `Còn món`. Món đã có trong hóa đơn → cộng dồn số lượng. Lưu `GiaTaiThoiDiemBan` = giá hiện tại của món (snapshot, không đổi khi sửa giá sau này). `ThanhTien = SoLuong × GiaTaiThoiDiemBan`. Số lượng ≤ 0 → xóa dòng.
3. **Khuyến mãi**: chỉ chọn KM `Đang áp dụng` và hôm nay nằm trong [NgayBatDau, NgayKetThuc] (NULL = không giới hạn). Mỗi hóa đơn tối đa 1 KM.
4. **Tính tiền** (tính lại sau mỗi thay đổi):
   - `tamTinh = Σ ThanhTien`
   - `Phần trăm`: `giam = tamTinh × GiaTriGiam / 100`; `Tiền mặt`: `giam = GiaTriGiam`
   - `giam` không vượt quá `tamTinh`; `TongGiaTien = tamTinh − giam` (làm tròn 0 chữ số thập phân)
   - Kiểm chứng với dữ liệu mẫu HD01: (250.000 + 165.000) × 85% = 352.750 ✔
5. **Thanh toán**: hóa đơn phải có ≥ 1 món → `Đã thanh toán`; bàn về `Trống` nếu không còn hóa đơn mở nào khác.
6. **Hủy**: chỉ hủy hóa đơn `Chưa thanh toán` → `Đã hủy`; bàn về `Trống`.
7. Hóa đơn `Đã thanh toán`/`Đã hủy` không được sửa.

## Kho
- Đơn nhập: `HANGHOA.SoLuongTon += SoLuong`. Đơn xuất: `SoLuongTon -= SoLuong`, không cho âm.
- Sửa/xóa đơn nhập/xuất phải hoàn tác số lượng tồn tương ứng (trong cùng transaction).

## Xóa dữ liệu
- Không xóa bản ghi đang được tham chiếu (vd bàn đã có CHITIETDATBAN, món đã có trong hóa đơn) → báo lỗi tiếng Việt, gợi ý đổi trạng thái thay vì xóa.

## Mã tự sinh
`CodeGenerator.generate(prefix)` → `prefix + yyMMddHHmmss + 2 số`. Prefix: `HD`, `DN`, `DX`, `CT`, `TD`, `HH`, `TK`, `NV`, `KM`, `TB`.
