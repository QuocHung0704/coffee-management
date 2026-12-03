---
name: new-module
description: Tạo một module CRUD hoàn chỉnh (service, form DTO, controller, templates list/form, menu) cho một entity có sẵn, theo pattern module Bàn. Dùng khi người dùng muốn thêm trang quản lý cho một bảng.
argument-hint: <TenEntity> [mô tả yêu cầu thêm]
---

# Tạo module CRUD: $ARGUMENTS

## 0. Chuẩn bị (đọc đúng những file này, không đọc thêm)
- `docs/schema.md` → dòng của bảng tương ứng (cột, NOT NULL, FK)
- `docs/business-rules.md` → mục liên quan (trạng thái, quyền, ràng buộc xóa)
- Entity `src/main/java/coffeemanagement/entity/<TenEntity>.java` và repository của nó
- Pattern mẫu: `BanService` + `BanServiceImpl` (mẫu nhỏ đã có: `DashboardService` + `impl/DashboardServiceImpl`), `BanForm`, `BanController`, `templates/ban/list.html`, `templates/ban/form.html`

Nếu yêu cầu còn mơ hồ (URL, quyền, trường nào cho sửa) → hỏi người dùng 1 lần, gom mọi câu hỏi lại.

## 1. Repository
Thêm query `search(keyword, ...)` nếu cần lọc; dùng `(:p is null or ...)` cho tham số tùy chọn. Thêm `existsBy...` để kiểm tra ràng buộc trước khi xóa.

## 2. DTO `dto/<TenEntity>Form.java`
- `@Data`, field kiểu đơn giản (FK dùng `String maXxx`), validation tiếng Việt (`@NotBlank`, `@Size` khớp độ dài cột, `@Positive`, `@PastOrPresent`...).
- `static <TenEntity>Form from(<TenEntity> e)` để đổ dữ liệu vào form sửa.

## 3. Service: interface + impl
- Interface `service/<TenEntity>Service.java`: khai báo `search`, `findById`, `create`, `update`, `delete`.
- `service/impl/<TenEntity>ServiceImpl.java`: `@Service @RequiredArgsConstructor`, `implements <TenEntity>Service`, mỗi hàm có `@Override`. `findById` ném `NotFoundException`.
- `@Transactional` cho ghi, `@Transactional(readOnly = true)` cho đọc (đặt ở impl).
- Controller chỉ inject interface `<TenEntity>Service`.
- Mã PK: bảng danh mục cho người dùng nhập → kiểm tra trùng; còn lại → `CodeGenerator.generate("PREFIX")` (prefix trong `docs/business-rules.md`).
- Vi phạm nghiệp vụ → `throw new BusinessException("thông điệp tiếng Việt")`.

## 4. Controller `controller/<TenEntity>Controller.java`
- Quản lý-only → `@RequestMapping("/admin/<ten-module-kebab>")`.
- `GET ""` list (+ tham số lọc) · `GET "/new"` · `GET "/{id}/edit"` · `POST "/save"` (`@Valid` + `BindingResult`, lỗi → trả lại form) · `POST "/{id}/delete"`.
- Thành công → `redirectAttributes.addFlashAttribute("success", "...")` + `redirect:`.
- Dữ liệu dropdown (FK, trạng thái từ `constant/`) đưa vào model qua `@ModelAttribute`.

## 5. Templates `templates/<ten-module>/list.html`, `form.html`
- `layout:decorate="~{layout/base}"`, nội dung trong `layout:fragment="content"`.
- Bootstrap 5; bảng `table table-hover`; nút xóa là form POST có `onsubmit="return confirm(...)"`.
- Tiền: `${#numbers.formatDecimal(x, 1, 'POINT', 0, 'COMMA')} + ' đ'`; ngày: `${#temporals.format(d, 'dd/MM/yyyy')}`.
- Lỗi field: `th:errors` + class `is-invalid`.

## 6. Menu
Thêm mục vào sidebar trong `templates/layout/base.html` (đặt trong khối `sec:authorize="hasRole('ADMIN')"` nếu Quản lý-only).

## 7. Kiểm tra trước khi báo xong
- [ ] `./mvnw -q compile` sạch
- [ ] Không comment trong code; không hard-code chuỗi trạng thái
- [ ] Mọi cột nvarchar mới có `@Nationalized`
- [ ] Liệt kê ngắn cho người dùng: file đã tạo/sửa, URL để thử, tài khoản dùng để thử
