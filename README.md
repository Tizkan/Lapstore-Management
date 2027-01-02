# Lapstore Management (Java Spring Boot MVC)

Hệ thống web quản lý cửa hàng thiết bị máy tính Lapstore (chuột, bàn phím, RAM, ổ cứng), hoàn thiện đầy đủ 10 Use Case (`UC001`–`UC010`), 19 yêu cầu chức năng (`FR-01`–`FR-19`), giao diện theo mẫu Figma Lapstore và đồng bộ trọn vẹn 6 tài liệu trong `docs/docx/`.

## Tài liệu dự án

- [Tài liệu tổng hợp đầy đủ từ 6 file DOCX](docs/00_TONG_HOP_TAI_LIEU_LAPSTORE.md)
- [Hướng dẫn chạy Unit Test và Auto Test cho Tester](docs/HUONG_DAN_TESTER.md)
- Thư mục gốc 6 file Word: `docs/docx/` (`XDBT OOSD.docx`, `SRS_Lapstore.docx`, `ProductBacklog_Lapstore.docx`, `MoHinhPhanTich_Lapstore.docx`, `architure.docx`, `Design_Lapstore.docx`)
- Script cơ sở dữ liệu MySQL 8.0+: `database/lapstore_schema.sql`, `database/lapstore_demo_data.sql`, `database/lapstore_queries.sql`

## Chạy ứng dụng ngay trên PowerShell

Yêu cầu JDK 21+ và Maven 3.9+. Mặc định ứng dụng chạy bằng H2 (MySQL mode) kèm dữ liệu mẫu tạo sẵn nên mở lên dùng được ngay:

```powershell
mvn spring-boot:run
```

Chạy kiểm thử:

```powershell
# Chạy toàn bộ bộ Unit Test (src/test/java/lapstore/unit)
mvn test -Punit

# Chạy riêng bộ Auto Test khi Tester bổ sung vào src/test/java/lapstore/autotest
mvn test -Pautotest

# Chạy toàn bộ test và đóng gói ứng dụng
mvn -B clean verify
```

Chạy với MySQL 8.0+ thật (sau khi chạy `database/lapstore_schema.sql` trong MySQL Workbench):

```powershell
$env:LAPSTORE_DB_USERNAME="lapstore_app"
$env:LAPSTORE_DB_PASSWORD="your_password"
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Mở trình duyệt tại `http://localhost:8080/login`.

## Tài khoản mẫu (mật khẩu chung `123456`)

| Tên đăng nhập | Vai trò | Trạng thái |
|---|---|---|
| `admin.nam` | `ADMIN` | Hoạt động |
| `nv.minhanh` | `SALES_STAFF` | Hoạt động |
| `tuan.dm` | `SALES_STAFF` | Đã khóa (dùng kiểm thử chặn đăng nhập) |
