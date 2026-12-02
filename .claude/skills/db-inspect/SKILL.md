---
name: db-inspect
description: Xem cấu trúc hoặc dữ liệu thật trong SQL Server QuanLyNhaHang (chỉ đọc) và đồng bộ docs/schema.md. Dùng khi cần kiểm tra cột/dữ liệu thực tế, sau khi chạy migration, hoặc khi app báo lỗi schema validation.
argument-hint: [bảng hoặc câu hỏi, vd "HOADON" | "sync-schema"]
allowed-tools: Bash(sqlcmd:*), Read, Edit
---

# Xem DB: $ARGUMENTS

## Kết nối
```bash
sqlcmd -S ".\\SQLEXPRESS" -E -C -l 60 -d QuanLyNhaHang -W -s "|" -Q "SET NOCOUNT ON; <SELECT ...>"
```
- Chỉ SELECT. Thay đổi DB → viết `docs/sql/NNN_mo_ta.sql`, đưa người dùng duyệt (hook sẽ chặn `-Q` có DROP/DELETE/UPDATE...).
- Lỗi `Login timeout expired` → chạy lại, thường lần 2 thành công.
- Trong Git Bash KHÔNG dùng `-o file` (lỗi parse); dùng `> file`.
- Luôn thêm `TOP 20` khi xem dữ liệu để tiết kiệm token.

## Tiếng Việt bị lỗi hiển thị (Có khách → C� kh�ch)
Terminal không hiện được Unicode. Muốn biết chuỗi chính xác (vd giá trị trạng thái), đọc dạng hex rồi giải mã:
```bash
sqlcmd ... -h -1 -Q "SET NOCOUNT ON; SELECT DISTINCT CONVERT(varbinary(200), TrangThai) FROM BAN" > "$TMP/hex.txt"
PYTHONIOENCODING=utf-8 python -c "import sys;[print(bytes.fromhex(l.strip()[2:]).decode('utf-16-le')) for l in open(sys.argv[1]) if l.strip().startswith('0x')]" "$TMP/hex.txt"
```

## Query hay dùng
- Cột của bảng: `SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME='X' ORDER BY ORDINAL_POSITION`
- Khóa ngoại: `SELECT OBJECT_NAME(f.parent_object_id), COL_NAME(fc.parent_object_id, fc.parent_column_id), OBJECT_NAME(f.referenced_object_id) FROM sys.foreign_keys f JOIN sys.foreign_key_columns fc ON f.object_id = fc.constraint_object_id`
- Số dòng mỗi bảng: `SELECT t.name, SUM(p.rows) FROM sys.tables t JOIN sys.partitions p ON t.object_id = p.object_id AND p.index_id < 2 GROUP BY t.name`

## Khi đối số là `sync-schema`
1. Lấy toàn bộ cột + PK + FK của mọi bảng.
2. So với `docs/schema.md`; chỉ sửa những dòng khác biệt, giữ nguyên định dạng ký hiệu, cập nhật ngày ở đầu file.
3. Báo người dùng: bảng/cột nào thay đổi, entity nào cần sửa theo.
