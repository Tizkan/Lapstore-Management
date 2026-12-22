# Lapstore Management

Hệ thống web quản lý cửa hàng thiết bị máy tính (chuột, bàn phím, RAM, ổ cứng), xây dựng bằng Java Spring Boot theo mô hình MVC.

## Tài liệu quy ước của nhóm

Đọc hai tài liệu sau trước khi tạo nhánh hoặc viết code:

- [Quy ước làm việc nhóm và luồng Git (CONTRIBUTING.md)](CONTRIBUTING.md)
- [Quy ước viết code và kiến trúc MVC (CodingConventions.md)](CodingConventions.md)

## Công nghệ sử dụng

- **Backend**: Java 21, Spring Boot 3.5.x, Maven, Spring MVC, Spring Security, Spring Data JPA.
- **Frontend**: Thymeleaf, Bootstrap 5.
- **Cơ sở dữ liệu**: MySQL >= 8.0.
- **Kiểm thử**: JUnit 5, Spring Boot Test.

## Cấu trúc thư mục dự kiến

```text
Lapstore-Management/
├── .github/
│   ├── CODEOWNERS
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/ci.yml
├── database/
│   ├── migrations/
│   ├── schema.sql
│   └── seed.sql
├── docs/
│   ├── requirements/             # XDBT, SRS, Product Backlog
│   ├── design/                   # Mô hình phân tích, ERD
│   └── reviews/                  # Ghi chú review cuối sprint
└── src/
    ├── main/
    │   ├── java/lapstore/
    │   │   ├── config/           # SecurityConfig, MVC config
    │   │   ├── controller/       # MVC Controller
    │   │   ├── service/          # Nghiệp vụ, kiểm tra quyền, transaction
    │   │   ├── repository/       # Spring Data JPA Repository
    │   │   ├── entity/           # Entity và Enum
    │   │   ├── dto/              # Form, SpecFilter, WarrantyView
    │   │   └── exception/        # Exception nghiệp vụ và @ControllerAdvice
    │   └── resources/
    │       ├── templates/        # Giao diện Thymeleaf (.html)
    │       ├── static/           # CSS, JS, hình ảnh
    │       └── application-example.properties
    └── test/java/lapstore/
```

## Cấu hình và chạy cục bộ (PowerShell)

1. Tạo file `src/main/resources/application-local.properties` (đã có trong `.gitignore`, không commit lên Git) chứa thông tin kết nối MySQL cục bộ.
2. Chạy ứng dụng:

```powershell
mvn spring-boot:run
```

3. Kiểm tra build và chạy toàn bộ unit test trước khi tạo Pull Request:

```powershell
mvn -B verify
```

## Phân quyền và phạm vi hệ thống

Mọi người dùng bắt buộc đăng nhập. Hệ thống không mở tự đăng ký; Admin cấp tài khoản nhân viên và mật khẩu được băm bằng BCrypt.

| Vai trò | Phạm vi chức năng |
|---|---|
| `SALES_STAFF` (Nhân viên bán hàng) | Xem sản phẩm và tồn kho, lọc sản phẩm theo thông số kỹ thuật, lập hóa đơn bán hàng, tra cứu lịch sử hóa đơn và kiểm tra bảo hành |
| `ADMIN` (Quản lý / Chủ cửa hàng) | Toàn bộ quyền của nhân viên, cộng thêm quản lý hãng, sản phẩm và thông số, nhập hàng, thống kê doanh thu/bán chạy/tồn kho và quản lý tài khoản |

Ngoài phạm vi: bán hàng trực tuyến, thanh toán online, ứng dụng di động riêng, gửi SMS/email, quản lý công nợ nhà cung cấp và triển khai trên Internet.
