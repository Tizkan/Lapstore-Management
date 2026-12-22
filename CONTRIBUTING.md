# Quy ước làm việc nhóm

Mọi thành viên đọc tài liệu này trước khi tạo nhánh hoặc viết code. Muốn thay đổi quy ước, trao đổi với nhóm rồi cập nhật file này bằng một Pull Request (PR).

## 1. Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Giao diện | Thymeleaf, Bootstrap 5 |
| Máy chủ | Java 21, Spring Boot, mô hình MVC (`Controller`, `Service`, `Repository`) |
| Cơ sở dữ liệu | MySQL >= 8.0 |
| Kiểm thử | JUnit 5, Spring Boot Test |

## 2. Quy tắc nhánh (Branch)

| Nhánh | Vai trò | Quyền gộp |
|---|---|---|
| `main` | Bản ổn định để nộp/demo | Chỉ nhóm trưởng (`@Tizkan`) gộp từ `develop` cuối mỗi sprint |
| `develop` | Nhánh tích hợp chung (nhánh mặc định) | Chỉ nhóm trưởng (`@Tizkan`) gộp qua PR sau khi pass CI |
| `feature/...`, `fix/...`, `docs/...`, `test/...`, `refactor/...`, `chore/...` | Nhánh công việc của từng thành viên | Tách từ `develop`; **không xóa nhánh sau khi gộp** |

**Quy tắc cứng:**

1. Không push trực tiếp vào `main` và `develop`.
2. Mỗi tính năng hoặc mỗi lỗi nằm trên một nhánh riêng tách từ `develop`.
3. **Chỉ nhóm trưởng (`@Tizkan`) mới được bấm Merge pull request** vào `develop` và `main`.
4. **Không xóa nhánh** khi tạo PR hay sau khi PR đã được gộp.

**Đặt tên nhánh**: `loại/mô-tả-ngắn`, chữ thường, không dấu, nối bằng dấu gạch ngang:
`feature/uc003-product-specs`, `feature/uc005-create-invoice`, `fix/warranty-expiry-date`, `docs/update-analysis-model`, `test/sales-service-unit`, `chore/setup-maven`.

## 3. Quy trình chuẩn: Tạo nhánh, Commit, Pull, Push và mở PR

```powershell
# 1. Lấy bản mới nhất từ develop và tạo nhánh mới
git switch develop
git pull --ff-only origin develop
git switch -c feature/uc003-product-specs

# 2. Code, chạy kiểm thử và commit nhỏ theo từng việc (viết tiếng Việt có dấu)
git add .
git commit -m "feat: thêm kiểm tra thông số kỹ thuật theo loại sản phẩm"

# 3. Kéo thay đổi mới nhất từ develop để tránh conflict rồi push
git fetch origin
git merge origin/develop
git push -u origin feature/uc003-product-specs
```

Sau khi push:
1. Vào tab **Pull requests -> New pull request**, chọn **base: `develop`** `<-` **compare: nhánh của bạn**.
2. Điền đầy đủ mẫu PR, gắn **`@Tizkan`** ở mục **Reviewers** -> bấm **Create pull request**.
3. Chờ CI xanh và nhóm trưởng duyệt + bấm **Merge pull request** (bỏ qua nút `Delete branch`, không xóa nhánh).

## 4. Quy ước Commit (tiếng Việt)

Định dạng: `loại: mô tả ngắn bằng tiếng Việt có dấu` (bắt đầu bằng động từ, rõ việc đã làm).

| Loại | Dùng khi | Ví dụ |
|---|---|---|
| `feat` | Thêm tính năng mới | `feat: thêm bộ lọc tìm kiếm RAM theo dung lượng và bus` |
| `fix` | Sửa lỗi | `fix: chặn trừ tồn kho âm khi xác nhận hóa đơn` |
| `docs` | Sửa tài liệu | `docs: cập nhật mô hình phân tích Lapstore` |
| `test` | Thêm hoặc sửa test | `test: thêm kiểm thử đơn vị cho tính hạn bảo hành` |
| `refactor` | Dọn cấu trúc code, không đổi chức năng | `refactor: tách bộ lọc thông số sang lớp SpecFilter` |
| `chore` | Cấu hình Maven, CI, database script | `chore: cập nhật cấu hình kiểm tra CI trên nhánh develop` |

Mỗi commit làm một việc rõ ràng. Không commit code đang lỗi build.

## 5. Xử lý sự cố

- **Conflict khi merge**: không xóa bừa code của người khác; mở file xung đột, giữ đúng logic cả hai bên và trao đổi với người sửa nhánh kia trước khi commit merge.
- **Lỡ commit mật khẩu hoặc `application-local.properties`**: báo ngay cho nhóm trưởng, đổi mật khẩu ngay lập tức rồi mới gỡ file khỏi lịch sử Git.
