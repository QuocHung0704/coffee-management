# Quy tắc nghiệp vụ

## Phân quyền (chỉ 2 quyền)
| QuyenHan trong DB | Role | Được làm |
|---|---|---|
| `Admin` | Quản lý (`ROLE_ADMIN`) | Tất cả, gồm mọi URL `/admin/**` |
| còn lại (`NhanVien`, `Bep` cũ...) | Nhân viên (`ROLE_NHANVIEN`) | Bán hàng `/ban-hang/**`, xem hóa đơn `/hoa-don/**`, dashboard |

Quản lý-only (`/admin/...`): thêm/xóa bàn, thực đơn, hàng hóa, đơn vị tính, kho, thiết bị, nhân viên, chức vụ, tài khoản, khuyến mãi, chi tiêu, thống kê, cài đặt in. Sửa bàn (`/ban-hang/{ma}/sua`) dùng cho cả 2 quyền: nhân viên chỉ đổi trạng thái, quản lý sửa được tên.

## Giá trị trạng thái (dùng hằng số trong `constant/`)
| Cột | Giá trị |
|---|---|
| BAN.TrangThai | `Trống` · `Có khách` · `Đã đặt` |
| HOADON.TrangThai | `Chưa thanh toán` · `Đã thanh toán` · `Đã hủy` |
| THUCDON.TrangThai | `Còn món` · `Hết món` (NULL = Còn món) · `Đã xóa` (xóa mềm, chỉ hệ thống đặt) |
| KHUYENMAI.TrangThai | `Đang áp dụng` · `Ngừng áp dụng` |
| KHUYENMAI.LoaiKhuyenMai | `Phần trăm` · `Tiền mặt` |
| TAIKHOAN.TrangThai | `Hoạt động` · `Đã khóa` |
| THIETBI.TrangThai | `Đang sử dụng` · `Đang sửa chữa` · `Hỏng` · `Đã thanh lý` |

## Nhân viên & tài khoản
- Không có tự đăng ký. Quản lý tạo nhân viên tại `/admin/nhan-vien`: mỗi NHANVIEN đi kèm đúng 1 TAIKHOAN.
- Bắt buộc: họ tên, chức vụ, SĐT, tên đăng nhập (duy nhất), mật khẩu (khi thêm; khi sửa để trống = giữ nguyên). Quyền mặc định Nhân viên.
- Ảnh lưu file trong `app.upload-dir`, cột `TAIKHOAN.Anh` chỉ chứa tên file (JPG/PNG/WEBP/GIF, ≤ 2MB).
- Tài khoản `Đã khóa` không đăng nhập được. Quản lý không được tự khóa, tự hạ quyền, tự đổi tên đăng nhập hay tự xóa mình.
- Xóa nhân viên chỉ khi chưa có THUCDON, CHITIETDATBAN, DONNHAP, DONXUAT, CHITIEU tham chiếu; còn lại → khóa tài khoản. Xóa thì xóa cả TAIKHOAN và ảnh.
- `NHANVIEN.MaChucVu` cho phép NULL ở DB (dữ liệu cũ), nhưng form luôn bắt chọn chức vụ.
- Quên mật khẩu: hiện chỉ có link trên giao diện, chưa có chức năng.
- Danh sách nhân viên mặc định lọc trạng thái `Hoạt động`; chọn "Tất cả trạng thái" để xem cả tài khoản đã khóa.

## Luồng bán hàng
1. **Mở bàn**: chọn bàn → tạo HOADON (`Chưa thanh toán`, TongGiaTien = 0, NgayGio = now) + 1 dòng CHITIETDATBAN (bàn, nhân viên đang đăng nhập, tên/SĐT khách tùy chọn) → BAN = `Có khách`. Nếu bàn đã có hóa đơn `Chưa thanh toán` thì mở hóa đơn đó, không tạo mới.
2. **Gọi món**: chỉ món `Còn món`. Món đã có trong hóa đơn → cộng dồn số lượng. Lưu `GiaTaiThoiDiemBan` = giá hiện tại của món (snapshot, không đổi khi sửa giá sau này). `ThanhTien = SoLuong × GiaTaiThoiDiemBan`. Số lượng ≤ 0 → xóa dòng.
3. **Khuyến mãi**: chỉ chọn KM `Đang áp dụng` và hôm nay nằm trong [NgayBatDau, NgayKetThuc] (NULL = không giới hạn). Mỗi hóa đơn tối đa 1 KM. KM đã áp vào hóa đơn trước khi bị ngừng/hết hạn vẫn giữ nguyên (vẫn giảm giá, vẫn hiện trong ô chọn kèm chữ "đã ngừng áp dụng"); bỏ KM đó thì không chọn lại được.
4. **Tính tiền** (tính lại sau mỗi thay đổi):
   - `tamTinh = Σ ThanhTien`
   - `Phần trăm`: `giam = tamTinh × GiaTriGiam / 100`; `Tiền mặt`: `giam = GiaTriGiam`
   - `giam` không vượt quá `tamTinh`; `TongGiaTien = tamTinh − giam` (làm tròn 0 chữ số thập phân)
   - Kiểm chứng với dữ liệu mẫu HD01: (250.000 + 165.000) × 85% = 352.750 ✔
5. **Thanh toán**: hóa đơn phải có ≥ 1 món → `Đã thanh toán`, `NgayGio` = giờ thanh toán (hóa đơn mở dùng NgayGio là giờ mở bàn; đã thanh toán thì là giờ thu tiền → doanh thu tính theo ngày thu tiền); bàn **vẫn `Có khách`** (khách còn ngồi) cho đến khi nhân viên vào **Sửa bàn** đổi về `Trống`; bàn chờ dọn mà khách gọi thêm thì mở hóa đơn mới. Danh sách `/hoa-don` sắp xếp `NgayGio` giảm dần nên hóa đơn vừa thanh toán nằm đầu.
6. **Không có nút Hủy bàn.** Khách vãng lai bỏ hết món (xóa món cuối ở Chọn thực đơn) → hóa đơn trống tự `Đã hủy` (lý do `Bỏ hết món`), bàn về `Trống`. Hóa đơn của khách đặt bỏ hết món thì trở lại thành lượt đặt. **Hủy lượt đặt**: từng lượt có nút ✕ riêng trong thẻ thông tin bàn (theo mã hóa đơn của lượt đặt).
   - Mọi lần hủy ghi `HOADON.LyDoHuy` (hằng `LyDoHuy`): hủy tay bắt buộc chọn `Khách không đến` / `Khách đổi ý` / `Nhập nhầm` / `Khác` (Khác phải ghi chi tiết ≤ 200 ký tự, lưu `Khác: …`); tách bàn làm nguồn hết món → `Tách bàn`; gộp bàn → `Gộp bàn`; bỏ hết món → `Bỏ hết món`. Lý do hiện ở danh sách và chi tiết hóa đơn.
7. Hóa đơn `Đã thanh toán`/`Đã hủy` không được sửa.
8. **Đặt bàn theo ngày**: tạo HOADON `Chưa thanh toán` chưa có món + CHITIETDATBAN (tên, SĐT khách, `NgayGioDatBan` = giờ khách đến).
   - HOADON của lượt đặt chỉ là bản ghi nội bộ (vì `MaHoaDon` nằm trong PK của CHITIETDATBAN): `NgayGio` = giờ khách đến; **không hiện** ở `/hoa-don` và dashboard cho tới khi khách tới gọi món đầu tiên, lúc đó `NgayGio` = giờ gọi món. Bỏ hết món thì `NgayGio` trở lại giờ đặt. Lượt đặt bị hủy khi chưa gọi món cũng không hiện (`HoaDonRepository.KHONG_PHAI_LUOT_DAT_CHUA_PHUC_VU`). Một bàn nhận **nhiều lượt đặt trong cùng ngày**, hệ thống không kiểm tra trùng hay khoảng cách giờ (quản lý tự quyết khi nhận đặt); chỉ bắt giờ đến phải sau hiện tại. Đặt bàn không đổi `BAN.TrangThai`.
   - **Lượt đặt** = hóa đơn mở chưa có món và có tên khách. **Phiên phục vụ** = hóa đơn mở còn lại (đã có món, hoặc khách vãng lai); phiên thuộc về ngày của `NgayGioDatBan` (khách vãng lai = lúc mở bàn).
   - **Qua ngày mới mọi bàn trống**: phiên của ngày cũ chưa thanh toán không chiếm bàn hôm nay; chọn đúng ngày đó mới thấy (bàn hiện `Có khách`, chỉ Thanh toán/In được, không gọi món/chuyển/tách/gộp). Thanh toán hóa đơn ngày cũ không đổi `BAN.TrangThai`. Hóa đơn ngày cũ còn thanh toán được ngay ở chi tiết hóa đơn (`POST /hoa-don/{ma}/thanh-toan`, cả 2 quyền); hóa đơn hôm nay thì thanh toán ở màn Bán hàng. Nút "Mở ở màn bán hàng" mở đúng ngày của hóa đơn.
   - Lúc 0h mỗi ngày và khi app khởi động, bàn `Có khách` không có phiên hôm nay và chưa có hóa đơn thanh toán hôm nay được đưa về `Trống` (`DonBanQuaNgayScheduler`).
   - Trạng thái hiển thị ở `/ban-hang?ngay=yyyy-MM-dd` (mặc định hôm nay) được tính: ngày đó có phiên phục vụ, hoặc là hôm nay và `BAN.TrangThai = Có khách` (đã thanh toán, chờ dọn) → `Có khách`; có lượt đặt ngày đó → `Đã đặt`; còn lại `Trống`. Ô bàn hiện giờ đặt sớm nhất và số lượt còn lại (vd `Đặt 10:00 (+2)`).
   - **Giữ bàn** (`QuyDinhDatBan.SO_GIO_GIU_BAN` = 2 giờ): từ 2 giờ trước giờ đến, bàn chưa có phiên phục vụ thì gọi món sẽ ghi vào hóa đơn của lượt đặt sớm nhất đang trong khung giữ (khách đặt đã đến); ngoài khung giữ gọi món = khách vãng lai, mở hóa đơn mới, các lượt đặt vẫn giữ.
   - Ngày khác hôm nay chỉ xem, đặt, chuyển hoặc hủy lượt đặt; gọi món/tách/gộp/sửa bàn chỉ làm ở hôm nay (sửa bàn đổi trạng thái hiện tại nên ngày khác bị khóa). Ngày quá khứ không đặt mới (lượt đặt khách không đến vẫn hiện để hủy).
   - `BAN.TrangThai` phản ánh hiện tại: `Có khách` khi có phiên phục vụ hoặc đã thanh toán chờ dọn; về `Trống` khi hủy/chuyển/gộp hết hoặc nhân viên sửa bàn (dashboard đếm bàn có khách theo cột này). Sửa bàn chỉ chọn `Trống`/`Có khách`, bị chặn khi bàn còn phiên phục vụ.
9. **Chuyển bàn**: hôm nay có phiên phục vụ → chuyển hóa đơn sang bàn không có khách (kể cả bàn chờ dọn) và không đang giữ cho khách đặt; còn lại → chọn một lượt đặt của ngày đang xem và chuyển sang bàn bất kỳ (không kiểm tra trùng). Dòng CHITIETDATBAN được xóa và tạo lại với bàn mới (MaBan nằm trong PK).
10. **Tách bàn**: chọn món + số lượng chuyển từ bàn A sang bàn B (B có phiên phục vụ → cộng vào; B đang giữ cho khách đặt → ghi vào hóa đơn của lượt đặt đó, coi như khách đặt đã đến; còn lại → mở hóa đơn mới, lượt đặt giữ nguyên). Giữ nguyên giá snapshot. Nếu A hết món → hóa đơn A `Đã hủy`.
11. **Gộp bàn**: chỉ vào bàn đang có phiên phục vụ. Toàn bộ món của A cộng vào hóa đơn B; hóa đơn A `Đã hủy` (TongGiaTien = 0).
12. Màn `/ban-hang` dùng chung cho cả 2 quyền; Sửa bàn cho cả 2 quyền. Thêm/Xóa bàn (`/admin/ban/**`) nằm ở trang Cài đặt, chỉ Quản lý. Thêm bàn không chọn trạng thái (luôn `Trống`).
13. **Chọn thực đơn**: thêm/sửa/xóa món không hiện thông báo thành công (món vừa thêm được tô sáng), chỉ báo lỗi; danh sách món cuộn trong khung riêng; thanh toán chỉ làm ở màn Bán hàng.

## Cài đặt
- Một bản ghi CAIDATINAN dùng chung (lấy dòng có `MaCaiDat` nhỏ nhất; chưa có thì mặc định giới hạn in 3, lưu lần đầu sinh mã `CD`).
- Trang `/admin/cai-dat` (mục "Cài đặt" ở menu trái, dưới Thống kê), chỉ Quản lý, gồm 2 phần:
  - **Cài đặt in ấn**: chỉ còn **Giới hạn in** (1–99), lưu bằng POST `/admin/cai-dat/in/save`.
  - **Quản lý bàn**: danh sách bàn, nút Thêm bàn (`/admin/ban/new`) và Xóa bàn từng dòng; thêm/xóa xong quay về trang Cài đặt.
- Cột `KhoGiay`/`MayIn` vẫn còn trong DB nhưng không dùng nữa.
- Khổ giấy (`A4`, `A5`, `K80`, `K58`, hằng `KhoGiay`) chọn ngay trên trang in, quyết định `@page size` và bề rộng; không còn ô máy in (máy thật chọn trong hộp thoại in của trình duyệt).
- In hóa đơn `/ban-hang/hoa-don/{ma}/in`: mở trang chỉ xem trước + chọn khổ (mặc định K80), **không** tính lần in. Bấm **In** → `?khoGiay=…` → tăng `HOADON.SoLanIn` rồi mở hộp thoại in; bấm In lần nữa tính thêm một lần. Đạt `GioiHanIn` thì chặn in và báo lỗi; Quản lý tăng giới hạn để in thêm.

## Thống kê (`/admin/thong-ke`)
- Chọn khoảng ngày (mặc định 30 ngày qua, tối đa 366 ngày); so sánh với cùng số ngày liền trước.
- Doanh thu = Σ `HOADON.TongGiaTien` (đã trừ KM) của hóa đơn `Đã thanh toán`, theo `NgayGio`. Hóa đơn `Chưa thanh toán`/`Đã hủy` không tính.
- Tổng chi = Σ `CHITIEU.SoTien` (theo `NgayChi`) + Σ `DONNHAP.TongTien` (theo `NgayNhap`). Lợi nhuận = Doanh thu − Tổng chi.
- Món bán chạy: top 10 theo Σ `CHITIETHOADON.SoLuong` của hóa đơn đã thanh toán; thành tiền theo `ThanhTien` (trước KM).

## Báo cáo (`/admin/thong-ke/bao-cao`)
- Chọn mục (`MucBaoCao`) + khoảng ngày (mặc định 7 ngày qua, tối đa 366 ngày; có nút chọn nhanh Hôm nay / 7 ngày qua / 30 ngày qua / Tháng này / Tháng trước như trang Tổng quan, `KhoangNhanh`). Bảng theo từng ngày + dòng Tổng.
- `Bán hàng`: Thu = Σ `HOADON.TongGiaTien` đã thanh toán. `Nhập`: Chi = Σ `DONNHAP.TongTien`. `Xuất`: Chi = Σ `DONXUAT.TongTienXuat`. `Nhập-xuất`: 2 cột chi nhập / chi xuất. `Phí khác`: Chi = Σ `CHITIEU.SoTien`.
- Không có mục Lương (chưa có dữ liệu trả lương thật).
- `Tất cả`: các cột Thu bán hàng · Chi nhập hàng · Phí khác · Tổng chi (= nhập + phí khác). **Không cộng xuất kho** (hàng xuất đã được tính tiền lúc nhập).
- `TT nhân viên`: danh sách nhân viên (chức vụ, SĐT, trạng thái, lương tháng, số hóa đơn đã thanh toán mà nhân viên là người mở bàn/nhận đặt trong khoảng ngày).
- Xuất file (đều ghi "Lập lúc: HH:mm dd/MM/yyyy"): `.txt` (tab, UTF-8 BOM), `.xlsx` (Apache POI), `.sql` (CREATE TABLE `BAOCAO_<MUC>` + INSERT, dòng tổng để trong comment).
- In: form chỉ chọn số lượng 1–20 bản (lặp báo cáo, mỗi bản một trang); trang in riêng có nút chọn khổ giấy (mặc định A4) và nút In.

## Kho
- Đơn nhập: `HANGHOA.SoLuongTon += SoLuong`. Đơn xuất: `SoLuongTon -= SoLuong`, không cho âm.
- Sửa/xóa đơn nhập/xuất phải hoàn tác số lượng tồn tương ứng (trong cùng transaction).
- Màn hình `/admin/kho/nhap` và `/admin/kho/xuat` (Quản lý). Mã tự sinh `DN`/`DX`; người lập = nhân viên đang đăng nhập; ngày không được sau hôm nay; số lượng 1–1.000.000.
- Phiếu nhập: bắt buộc chọn nơi bảo quản (THIETBI, chỉ thiết bị `Đang sử dụng`; sửa phiếu cũ vẫn giữ được thiết bị đã gán dù nay đã đổi trạng thái; hiển thị kèm mã); nhập giá nhập/đơn vị (mặc định = đơn giá hàng hóa), `TongTien = SoLuong × giá nhập`; không tự đổi `HANGHOA.DonGia`.
- Phiếu xuất: nhập **đơn giá xuất/đơn vị** (chọn hàng hóa thì tự điền `HANGHOA.DonGia`, cho phép sửa vì giá xuất có thể khác giá nhập), `TongTienXuat = SoLuong × đơn giá xuất`; sửa phiếu hiện lại đơn giá đã lưu (`TongTienXuat ÷ SoLuong`). Không tự đổi `HANGHOA.DonGia`.
- Sửa/xóa phiếu nhập bị chặn nếu làm tồn kho âm (hàng đã được xuất bớt); kiểm tra trên kết quả cuối (sửa ngày/giá không bị chặn oan).

## Xóa dữ liệu
- Không xóa bản ghi đang được tham chiếu (vd món đã có trong hóa đơn) → báo lỗi tiếng Việt, gợi ý đổi trạng thái thay vì xóa.
- **Thực đơn**: mã tự sinh `TD`, người tạo = nhân viên đang đăng nhập, tên món không trùng (không phân biệt hoa thường), giá 1.000–10.000.000 đ. Xóa món: chặn nếu món đang có trong hóa đơn `Chưa thanh toán`; món đã có trong hóa đơn khác thì xóa mềm (TrangThai = `Đã xóa`, ẩn khỏi thực đơn và bán hàng, hóa đơn cũ giữ nguyên); món chưa từng bán thì xóa hẳn. Xóa món (kể cả xóa mềm) thì xóa luôn công thức (CHITIETTHUCDON). Tên món chỉ cần không trùng với món chưa xóa.
- **Hàng hóa** (`/admin/hang-hoa`): mã tự sinh `HH`, tên không trùng (không phân biệt hoa thường), đơn giá > 0. Số lượng tồn chỉ nhập khi thêm mới (tồn ban đầu); sau đó chỉ đổi qua phiếu nhập/xuất kho. Tồn ≤ 10 → nhãn `Sắp hết`, = 0 → `Hết hàng`. Không xóa hàng hóa đã có phiếu nhập/xuất hoặc đang nằm trong công thức món (báo tên các món).
- **Đơn vị tính** (`/admin/hang-hoa/don-vi-tinh`): mã tự sinh `DVT`, tên không trùng (không phân biệt hoa thường). Không xóa đơn vị đang có hàng hóa sử dụng.
- **Thiết bị** (`/admin/thiet-bi`): **mỗi dòng là 1 chiếc** (cột `SoLuong` luôn = 1). Mã do quản lý nhập (chữ không dấu, số, `_`, `-`; ≤ 20 ký tự; tự viết hoa; không trùng; không đổi sau khi tạo); form thêm mới tự gợi ý mã kế tiếp dạng `TBnn` (số lớn nhất trong các mã `TB<số>` + 1). Thêm mới có ô **Số lượng chiếc** (1–50): tạo N chiếc cùng thông tin với mã liên tiếp tăng từ mã đã nhập (vd TB13 → TB13, TB14, TB15; mã phải kết thúc bằng số khi N > 1; trùng bất kỳ mã nào thì không tạo chiếc nào). Tên được trùng (nhiều chiếc cùng loại). Trạng thái (`TrangThaiThietBi`): `Đang sử dụng` · `Đang sửa chữa` · `Hỏng` · `Đã thanh lý`. Ngày mua không sau hôm nay, đơn giá mua tùy chọn (> 0 nếu nhập); tổng giá trị = Σ đơn giá mua. Thiết bị là nơi bảo quản của phiếu nhập kho → không xóa được khi đã có phiếu nhập dùng nó (chuyển `Đã thanh lý` thay vì xóa). Migration 006 tách dữ liệu cũ có số lượng N thành N dòng (mã gốc + `-2`, `-3`…). Migration 007 đánh lại toàn bộ mã thành `TB01`, `TB02`… theo thứ tự tên → ngày mua → mã cũ (máy cùng loại có mã liền nhau), cập nhật `DONNHAP.MaThietBi` theo.
- **Chức vụ** (`/admin/nhan-vien/chuc-vu`): mã tự sinh `CV`, tên không trùng (không phân biệt hoa thường), lương > 0 và ≤ 1.000.000.000 đ (lương gắn theo chức vụ, đổi là áp cho mọi nhân viên giữ chức vụ đó). Không xóa chức vụ đang có nhân viên.
- **Chi tiêu** (`/admin/chi-tieu`): mã tự sinh `CT`, người ghi = tài khoản đang đăng nhập (`MaTaiKhoan`). `KhoanChi` = nội dung, `TaiKhoanChi` = nguồn tiền (Tiền mặt, Chuyển khoản, tên ngân hàng…; gợi ý từ dữ liệu đã có). Form bắt buộc nội dung, số tiền > 0, ngày chi (không sau hôm nay), nguồn tiền; dữ liệu cũ thiếu nội dung hiển thị "Chưa ghi nội dung". Xóa khoản chi không bị chặn.
- **Công thức món** (`/admin/thuc-don/{ma}/cong-thuc`): mỗi nguyên liệu (HANGHOA) chỉ xuất hiện 1 lần trong công thức của 1 món; khối lượng > 0 và ≤ 100.000; đơn vị tính nhập tự do (gram, ml…), không bắt buộc trùng đơn vị của hàng hóa. Sửa dòng thì không đổi được nguyên liệu (xóa rồi thêm lại).
- **Khuyến mãi**: mã tự sinh `KM`. `Phần trăm` ≤ 100; ngày kết thúc ≥ ngày bắt đầu; ngày để trống = không giới hạn. KM đã dùng trong hóa đơn không xóa được → chuyển `Ngừng áp dụng`.
- **Hóa đơn đã thanh toán** hiển thị/in theo `TongGiaTien` đã lưu (giảm giá = tạm tính − TongGiaTien), nên sửa khuyến mãi sau này không làm đổi số liệu cũ.
- **Hủy bàn / Xóa bàn**: bàn đã gọi món (hóa đơn `Chưa thanh toán` có CHITIETHOADON) thì không hủy, không xóa được; phải thanh toán hoặc bỏ hết món trước.
- **Xóa bàn**: chặn khi bàn đã gọi món, đang có khách vãng lai, hoặc còn lượt đặt từ hôm nay trở đi. Lượt đặt ngày đã qua (khách không đến) được chuyển `Đã hủy`. Sau đó xóa các dòng CHITIETDATBAN của bàn rồi xóa BAN; HOADON/CHITIETHOADON giữ nguyên nên doanh thu không đổi.

## Mã tự sinh
`CodeGenerator.generate(prefix)` → `prefix + yyMMddHHmmss + 2 số`. Prefix: `HD`, `DN`, `DX`, `CT`, `TD`, `HH`, `DVT`, `CV`, `TK`, `NV`, `KM`, `TB`, `CD`.

## Giao diện chung
- Phân trang mọi trang danh sách: 10 dòng/trang (tham số `page`, bắt đầu từ 0, giữ nguyên bộ lọc). Dùng `PhanTrang.cat(...)` + fragment `fragments/phan-trang`. Tổng tiền ở chân bảng tính trên toàn bộ kết quả lọc.
- Validation: ô nhập → "Vui lòng nhập …", ô chọn → "Vui lòng chọn …"; trường bắt buộc ghi `Tên trường (*)` màu đen. Ô không sửa được (readonly) có nền xám.
- Form thêm/sửa gắn `data-autofocus` → tự focus ô lỗi đầu tiên, nếu không có lỗi thì ô sửa được đầu tiên.
