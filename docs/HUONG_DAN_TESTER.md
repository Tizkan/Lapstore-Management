# Hướng dẫn cấu trúc kiểm thử Lapstore Management

Thư mục `src/test/java/lapstore/` chia thành hai nhánh riêng: `unit/` chứa toàn bộ Unit Test do nhóm phát triển viết, còn `autotest/` để trống cho tester tự bổ sung kịch bản kiểm thử tự động.

## 1. Cấu trúc thư mục test

```text
src/test/java/lapstore/
├── unit/                  # Toàn bộ Unit Test thuần (50 file, @Tag("unit"))
│   ├── config/            # AuthUserDetailsService, GlobalModelAdvice, SecurityConfig, DataInitializer
│   │   └── seed/          # 5 lớp Seeder dữ liệu mẫu
│   ├── controller/        # 11 lớp Controller (kiểm tra view, redirect, model, flash)
│   ├── dto/               # 5 lớp DTO
│   ├── entity/            # 15 lớp Entity và Enum
│   ├── exception/         # BusinessException
│   └── service/           # 9 lớp Service (toàn bộ nghiệp vụ và nhánh lỗi)
└── autotest/              # Thư mục trống dành cho Tester đặt file Auto Test (@Tag("autotest"))
```

## 2. Lệnh chạy kiểm thử

Mở terminal tại thư mục gốc `Lapstore-Management`:

- Chạy toàn bộ **Unit Test** (nhanh, không cần khởi động Spring Boot):
  ```powershell
  mvn test -Punit
  ```
- Chạy một lớp Unit Test cụ thể (ví dụ `SalesServiceTest`):
  ```powershell
  mvn test "-Dtest=SalesServiceTest"
  ```
- Khi tester đã thêm các file gắn `@Tag("autotest")` vào `src/test/java/lapstore/autotest/`, chạy riêng bộ Auto Test bằng:
  ```powershell
  mvn test -Pautotest
  ```
- Chạy toàn bộ test và đóng gói:
  ```powershell
  mvn clean verify
  ```

## 3. Báo cáo kết quả và tài khoản mẫu

Kết quả chạy test được Maven xuất tại `target/surefire-reports/`.

Khi khởi chạy ứng dụng bằng `mvn spring-boot:run` để tester thao tác thủ công hoặc chạy Auto Test trên trình duyệt tại `http://localhost:8080/login`:

| Tài khoản | Mật khẩu | Vai trò | Trạng thái |
| --- | --- | --- | --- |
| `admin.nam` | `123456` | Quản trị viên (Admin) | Hoạt động |
| `nv.minhanh` | `123456` | Nhân viên bán hàng | Hoạt động |
| `tuan.dm` | `123456` | Nhân viên bán hàng | Đã khóa |
