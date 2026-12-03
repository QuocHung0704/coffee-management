# Coffee Management

Website quản lý quán cafe. Spring Boot 4.2 + Thymeleaf (server-side render, KHÔNG REST API), Java 21, SQL Server, Spring Security, Lombok, Bootstrap 5 (CDN).

## Lệnh
- Compile: `./mvnw -q compile`
- Chạy app: `./mvnw spring-boot:run` → http://localhost:8080 (tài khoản mẫu `admin01` / `123456`, `nv01` / `123456`)
- Test: `./mvnw -q test`
- Xem DB: dùng skill `/db-inspect` (chỉ SELECT)

## Tài liệu (đọc khi cần, không đọc hết mỗi lần)
- `docs/schema.md` — bảng, cột, khóa, FK. Đọc trước khi viết entity/query.
- `docs/business-rules.md` — luồng bán hàng, giá trị trạng thái, phân quyền, khuyến mãi, kho.
- `docs/sql/` — migration đã chạy, đánh số `NNN_mo_ta.sql`.

## Cấu trúc package `coffeemanagement`
`entity/` · `repository/` · `service/` · `controller/` · `dto/` (form + view) · `constant/` (chuỗi trạng thái) · `config/` · `security/` · `exception/` · `util/`
Templates: `src/main/resources/templates/<module>/list.html|form.html`, layout chung `layout/base.html`.

## Quy tắc bắt buộc
- DB là nguồn chuẩn: `ddl-auto=validate`, KHÔNG đổi sang update/create. Đổi schema = viết file `docs/sql/NNN_*.sql` + cập nhật `docs/schema.md`.
- Mọi PK là `varchar(20)` tự sinh bằng `CodeGenerator.generate("PREFIX")`, trừ bảng danh mục cho người dùng nhập mã.
- Cột `nvarchar` → thêm `@Nationalized`. Luôn ghi `@Column(name = "TenCot")` đúng tên DB.
- Không hard-code chuỗi trạng thái; dùng class trong `constant/`.
- Chỉ 2 quyền: Quản lý (`ROLE_ADMIN`, URL `/admin/**`) và Nhân viên (`ROLE_NHANVIEN`). Không tạo quyền khác.
- Controller: `@Controller` + form POST + `redirect:` + flash `success`/`error`. Validate bằng DTO `XxxForm` + `@Valid`, không bind entity trực tiếp.
- Service tách 2 lớp: interface `service/XxxService` + class `service/impl/XxxServiceImpl implements XxxService` (`@Service`). Controller chỉ inject interface.
- Logic nghiệp vụ nằm trong `XxxServiceImpl` có `@Transactional`; lỗi nghiệp vụ ném `BusinessException` (tự chuyển thành flash error).
- Giao diện, thông báo, validation message: tiếng Việt có dấu.
- Code KHÔNG viết comment/Javadoc. Đặt tên rõ ràng thay cho comment.
- Commit message tiếng Việt, ngắn: 1 tiêu đề + vài gạch đầu dòng ý chính.
- Git: nhánh mặc định `main`, không commit thẳng vào `main`. Tạo nhánh `feature/<ten>` (hoặc `fix/<ten>`, `docs/<ten>`) → commit → push nhánh → merge vào `main` (`git merge --no-ff`) → push `main`.
- Không đọc/ghi `application-local.properties` (chứa mật khẩu DB).

## Module mẫu
Module **Bàn** (`BanController`, `BanService`, `BanForm`, `templates/ban/`) là chuẩn để copy pattern. Tạo module mới bằng skill `/new-module`.

## Xong việc nghĩa là
Compile sạch, app khởi động không lỗi validate, đã thử thao tác trên trình duyệt hoặc test pass.
