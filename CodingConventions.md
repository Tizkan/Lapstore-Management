# Coding conventions (Java Spring Boot MVC)

## 1. Định dạng code

- Mã hóa UTF-8, kết thúc file bằng một dòng trống, không để khoảng trắng cuối dòng.
- Java thụt lề 4 dấu cách; HTML, CSS, YAML và SQL thụt lề 2 dấu cách. Không dùng Tab.
- Mỗi file Java chứa một lớp `public` trùng tên file; xóa import thừa, không dùng wildcard (`import java.util.*;`).
- Thứ tự trong lớp Java: hằng số -> thuộc tính -> constructor -> phương thức `public` -> phương thức `private`.

## 2. Đặt tên

| Thành phần | Quy tắc | Ví dụ |
|---|---|---|
| Package | chữ thường dưới `lapstore` | `lapstore.service`, `lapstore.controller` |
| Lớp, interface, enum | PascalCase | `ProductService`, `ProductCategory` |
| Hàm, biến | camelCase | `searchBySpecs`, `totalAmount` |
| Hằng số, giá trị enum | UPPER_SNAKE_CASE | `SALES_STAFF`, `LOCKED` |
| Controller / Service / Repository | tên nghiệp vụ + vai trò | `InvoiceController`, `SalesService`, `ProductRepository` |
| Bảng / cột MySQL | `snake_case`, khóa ngoại kết thúc `_id` | `products`, `manufacturer_id`, `selling_price` |
| HTML / CSS | `kebab-case`, chia theo tính năng | `templates/product/list.html` |
| Unit test | tên lớp + `Test` | `SalesServiceTest` |

## 3. Phân trách nhiệm MVC

| Tầng | Làm gì | Cấm làm gì |
|---|---|---|
| View (Thymeleaf) | Hiển thị, nhập form cơ bản | Không tự tính giá chốt, không quyết định quyền |
| Controller | Nhận request, bật `@Valid`, gọi `Service`, trả view/redirect | Không chứa nghiệp vụ, không gọi thẳng `Repository` |
| Service | Kiểm tra nghiệp vụ, phân quyền dữ liệu, chạy `@Transactional` | Không phụ thuộc `HttpServletRequest` hay tên file HTML |
| Repository | Truy vấn và lưu dữ liệu JPA | Không điều phối nhiều nghiệp vụ |
| Entity | Ánh xạ bảng, giữ trạng thái hợp lệ | Không xử lý HTTP, không gọi `Repository` |
| DTO | Chuyển dữ liệu vào/ra giữa View và Service | Không chứa `passwordHash` |

- Tiêm phụ thuộc qua constructor (`private final`), không dùng `@Autowired` trên field.
- Tiền tệ dùng `BigDecimal` (so sánh bằng `compareTo`), không dùng `double`/`float`.
- Thao tác lập hóa đơn (lưu `Invoice`, trừ `InventoryItem`, tạo `WarrantyRecord`) bắt buộc đặt trong `@Transactional` tại `SalesService` để tồn kho không bao giờ âm.
- Mật khẩu băm bằng BCrypt; kiểm tra quyền phía máy chủ (`FR-02`, `FR-19`).
- Dùng SLF4J Logger, không dùng `System.out.println`.
