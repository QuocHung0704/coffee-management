# Hướng dẫn dùng Claude Code cho dự án này

## 1. Bộ harness gồm những gì

```
coffee-management/
├── CLAUDE.md                      Nội quy — Claude tự nạp MỌI lượt. Giữ ngắn.
├── docs/
│   ├── schema.md                  Bản đồ DB — Claude đọc khi cần, thay vì query DB
│   ├── business-rules.md          Nghiệp vụ — trạng thái, công thức, phân quyền
│   ├── sql/NNN_*.sql              Migration đã chạy
│   └── HUONG-DAN-CLAUDE.md        File này (cho bạn)
└── .claude/
    ├── settings.json              Quyền (allow/deny) + hooks — commit lên git
    ├── settings.local.json        Quyền cá nhân của bạn — KHÔNG commit
    ├── hooks/
    │   ├── guard-sql.sh           Trước mỗi lệnh Bash: chặn SQL làm thay đổi dữ liệu
    │   └── compile-check.sh       Cuối mỗi lượt: compile, lỗi thì bắt Claude sửa
    └── skills/
        ├── new-module/SKILL.md    /new-module <Entity> — tạo module CRUD
        └── db-inspect/SKILL.md    /db-inspect <bảng|sync-schema> — xem DB
```

Ngoài ra Claude có **memory** riêng (ngoài thư mục dự án) ghi các sở thích của bạn: không comment code, commit ngắn, chỉ 2 quyền. Xem/sửa bằng lệnh `/memory`.

| Muốn Claude... | Đặt ở đâu |
|---|---|
| Luôn tuân theo, ngắn gọn | `CLAUDE.md` |
| Biết thông tin dài, thỉnh thoảng cần | `docs/` + 1 dòng trỏ tới trong `CLAUDE.md` |
| Làm một quy trình nhiều bước lặp lại | Skill |
| Chắc chắn 100% xảy ra / bị chặn | Hook hoặc `permissions.deny` |

## 2. Quy trình làm một module

1. `/clear` — bắt đầu phiên sạch (không mang context module trước).
2. Bật **Plan mode** (`Shift+Tab` tới khi thấy "plan mode") với việc lớn → Claude chỉ đọc và đề xuất, chưa sửa code.
3. Gõ prompt (mẫu ở mục 4). Đọc plan, sửa nếu sai, rồi duyệt.
4. Claude code → hook tự compile. Bạn chạy app, thử trên trình duyệt.
5. `/code-review` để soát lỗi trước khi commit.
6. Nhờ commit: "commit và push". Rồi `/clear` cho module tiếp theo.

## 3. Tiết kiệm token

| Thói quen | Vì sao |
|---|---|
| **1 việc = 1 phiên**, xong thì `/clear` | Mỗi lượt Claude đọc lại TOÀN BỘ hội thoại. Phiên càng dài, mỗi câu hỏi càng đắt. |
| `/compact` khi phiên dài mà chưa xong việc | Tóm tắt hội thoại, giữ ý chính, bỏ chi tiết. |
| `/context` để xem đang tốn bao nhiêu | Biết khi nào nên clear/compact. |
| Chỉ đúng file bằng `@duong/dan/File.java` | Claude khỏi phải tìm kiếm cả dự án. |
| Nói "theo pattern module Bàn" | Thay cho giải thích lại từ đầu. |
| Dán lỗi **gọn**: dòng lỗi đầu + dòng `Caused by:` cuối | Stack trace 300 dòng tốn token mà ít thông tin. |
| Gom yêu cầu vào 1 tin nhắn rõ ràng | 1 prompt tốt rẻ hơn 5 lần sửa qua lại. |
| Ngắt sớm bằng `Esc` khi thấy đi sai hướng | Đừng đợi Claude làm xong một việc sai. `Esc Esc` để quay lại điểm trước. |
| Chọn model hợp việc (`/model`) | Sonnet: CRUD lặp lại, sửa nhỏ. Opus: thiết kế, nghiệp vụ phức tạp, bug khó. |

## 4. Viết prompt tốt

Công thức: **Mục tiêu → Phạm vi → Ràng buộc → Thế nào là xong**

**Tạo module**
```
/new-module KhuyenMai
URL /admin/khuyen-mai, chỉ Quản lý.
Lọc theo trạng thái và khoảng ngày. Validate NgayKetThuc ≥ NgayBatDau,
GiaTriGiam ≤ 100 khi loại Phần trăm. Không cho xóa KM đã dùng trong hóa đơn.
Xong khi: compile sạch, thêm/sửa/xóa/lọc chạy được với admin01.
```

**Sửa lỗi**
```
Lỗi khi bấm Thanh toán ở /ban-hang/HD...:
<dòng lỗi đầu tiên>
Caused by: <dòng cuối>
Tìm nguyên nhân gốc rồi sửa, không bọc try/catch để giấu lỗi.
```

**Hỏi/khám phá (không sửa code)**
```
Chỉ giải thích, chưa sửa: luồng tính TongGiaTien khi áp khuyến mãi chạy qua những class nào?
```

Tránh: "làm trang khuyến mãi đẹp đẹp", "fix lỗi", "làm hết các module còn lại" — mơ hồ hoặc quá lớn → kết quả khó kiểm soát và tốn token.

## 5. Bảo trì harness (quan trọng nhất)

Harness tốt lên dần theo thời gian:
- Claude **lặp lại một lỗi lần thứ 2** → thêm 1 dòng quy tắc vào `CLAUDE.md` (hoặc nói "nhớ là ..." để lưu vào memory).
- Bạn **giải thích một quy trình lần thứ 2** → biến thành skill.
- Một quy tắc **bắt buộc tuyệt đối** → chuyển thành hook/deny thay vì chỉ ghi chữ.
- Đổi schema → `/db-inspect sync-schema`.
- Đổi nghiệp vụ → sửa `docs/business-rules.md` trước, rồi mới nhờ sửa code.
- Mỗi tháng đọc lại `CLAUDE.md`, xóa dòng lỗi thời — càng ngắn càng tốt.

## 6. Lệnh hay dùng

| Lệnh | Tác dụng |
|---|---|
| `/clear` | Xóa hội thoại, bắt đầu phiên mới |
| `/compact` | Tóm tắt hội thoại để giảm token |
| `/context` | Xem context đang dùng bao nhiêu |
| `/model` | Đổi model |
| `/memory` | Xem/sửa CLAUDE.md và memory |
| `/code-review` | Review thay đổi hiện tại |
| `Shift+Tab` | Đổi chế độ (thường / tự động sửa / plan) |
| `Esc` / `Esc Esc` | Ngắt / quay lại tin nhắn trước |
| `@file` | Đính kèm file vào prompt |
