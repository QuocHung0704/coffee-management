# Phần mềm quản lý quán cà phê – Hướng dẫn chạy bằng Docker

## 1. Cần chuẩn bị
- Máy tính cài **Docker Desktop** (Windows/macOS) hoặc Docker Engine + Docker Compose (Linux): https://www.docker.com/products/docker-desktop/
- Mở Docker Desktop và đợi đến khi báo **Engine running**.
- Có kết nối Internet ở **lần chạy đầu tiên** (tải SQL Server khoảng 1,5 GB).
- Máy Mac chip Apple (M1/M2/M3…): bật *Settings → General → Use Rosetta for x86_64/amd64 emulation* trong Docker Desktop.

## 2. Thư mục nhận được
| Tệp | Nội dung |
|---|---|
| `coffee-management-1.0.tar` | Ứng dụng đã đóng gói |
| `docker-compose.yml`, `.env` | Cấu hình chạy |
| `db/QuanLyNhaHang.bak` | Dữ liệu mẫu |
| `uploads/` | Ảnh đại diện nhân viên |
| `chay.bat`, `dung.bat` | Chạy / dừng nhanh trên Windows |

## 3. Chạy ứng dụng
**Windows:** bấm đúp `chay.bat`.

**macOS / Linux / dòng lệnh:** mở terminal tại thư mục này và chạy:
```
docker load -i coffee-management-1.0.tar
docker compose up -d
```

Lần đầu mất vài phút (tải SQL Server, khôi phục dữ liệu). Sau đó mở trình duyệt:

**http://localhost:8080**

| Vai trò | Tài khoản | Mật khẩu |
|---|---|---|
| Quản lý | `admin01` | `123456` |
| Nhân viên | `nv01` | `123456` |

## 4. Dừng / chạy lại
- Dừng: bấm `dung.bat` hoặc `docker compose down`. Dữ liệu vẫn được giữ.
- Chạy lại: bấm `chay.bat` hoặc `docker compose up -d`.
- Xóa toàn bộ dữ liệu để quay về dữ liệu mẫu ban đầu: `docker compose down -v` rồi chạy lại.

## 5. Xử lý sự cố
- **Cổng 8080 đã bị dùng:** mở `.env`, đổi `APP_PORT=8080` thành số khác (ví dụ `8090`), chạy lại và truy cập `http://localhost:8090`.
- **Trang chưa mở được:** đợi thêm 1–2 phút rồi tải lại; xem nhật ký bằng `docker compose logs app`.
- **Báo lỗi `docker` không tồn tại / không kết nối được:** kiểm tra Docker Desktop đã mở và đang chạy.
