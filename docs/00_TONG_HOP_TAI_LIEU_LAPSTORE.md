# TÀI LIỆU TỔNG HỢP HỆ THỐNG QUẢN LÝ CỬA HÀNG THIẾT BỊ MÁY TÍNH LAPSTORE

Tài liệu hợp nhất toàn bộ 6 hồ sơ đồ án trong thư mục `docs/docx/`:
1. `XDBT OOSD.docx` (Xác định bài toán)
2. `SRS_Lapstore.docx` (Đặc tả yêu cầu phần mềm)
3. `ProductBacklog_Lapstore.docx` (Product Backlog & Acceptance Criteria)
4. `MoHinhPhanTich_Lapstore.docx` (Mô hình phân tích UML)
5. `architure.docx` (Kiến trúc phần mềm)
6. `Design_Lapstore.docx` (Thiết kế cơ sở dữ liệu MySQL 8.0+)

---

## 1. Xác định bài toán và phạm vi (`XDBT OOSD.docx`)

- **Bối cảnh**: Cửa hàng Lapstore kinh doanh bốn nhóm linh kiện máy tính: **Chuột (`MOUSE`)**, **Bàn phím (`KEYBOARD`)**, **RAM (`RAM`)** và **Ổ cứng (`STORAGE`)**. Mỗi sản phẩm thuộc một hãng sản xuất, mang bộ thông số kỹ thuật riêng theo loại và có thời hạn bảo hành tính theo tháng kể từ ngày bán.
- **Các bên liên quan**:
  - **Admin / Quản lý**: Quản trị tài khoản nhân viên, hãng, sản phẩm và thông số, nhập hàng và tồn kho, xem thống kê doanh thu/bán chạy/tồn kho; đồng thời có toàn quyền bán hàng của nhân viên.
  - **Nhân viên bán hàng (`SALES_STAFF`)**: Đăng nhập, xem danh sách sản phẩm và tồn kho, tìm kiếm sản phẩm theo thông số để tư vấn, lập hóa đơn bán hàng, tra cứu bảo hành và xem lịch sử hóa đơn.
  - **Khách hàng**: Bên gián tiếp, không đăng nhập hệ thống; được tư vấn, mua hàng và tra cứu bảo hành thông qua nhân viên.
- **7 Mục tiêu cốt lõi**:
  - `G1`: Quản lý thông tin sản phẩm (chuột, bàn phím, RAM, ổ cứng) cùng hãng và thông số kỹ thuật theo từng loại.
  - `G2`: Quản lý nhập hàng, tồn kho và tự động trừ số lượng khi bán.
  - `G3`: Lập hóa đơn bán hàng và lưu lịch sử bán bất biến.
  - `G4`: Theo dõi bảo hành: tự ghi nhận hạn bảo hành khi bán và tra cứu tình trạng còn/hết hạn.
  - `G5`: Tìm kiếm nhanh sản phẩm theo thông số kỹ thuật (loại, hãng, dung lượng, chuẩn kết nối, bus...).
  - `G6`: Thống kê doanh thu theo thời gian, sản phẩm bán chạy (theo sản phẩm và hãng) và hàng tồn kho.
  - `G7`: Phân quyền truy cập theo vai trò (`ADMIN`, `SALES_STAFF`) ở phía máy chủ.
- **Ngoài phạm vi**: Bán hàng trực tuyến, thanh toán online, ứng dụng di động riêng, gửi SMS/email, công nợ nhà cung cấp, kế toán chuyên sâu và triển khai trên Internet.

---

## 2. Yêu cầu chức năng, Use Case và Product Backlog (`SRS` + `ProductBacklog`)

| Mã UC / Chức năng | Tên chức năng | Epic / User Story (MoSCoW) | Yêu cầu chức năng (FR) | Quyền truy cập |
|---|---|---|---|---|
| `UC001` / `F01` | Đăng nhập | Epic 1: `US 1.1` (Must) | `FR-01`, `FR-02`, `FR-19` | `ADMIN`, `SALES_STAFF` |
| `UC002` / `F02` | Quản lý hãng sản xuất | Epic 2: `US 2.1` (Must) | `FR-04` | `ADMIN` |
| `UC003` / `F03` | Quản lý sản phẩm & thông số | Epic 3: `US 3.1` (Must) | `FR-05`, `FR-06`, `FR-07` | `ADMIN` (QL); `SALES_STAFF` (Xem) |
| `UC004` / `F04` | Nhập hàng & quản lý tồn kho | Epic 4: `US 4.1` (Must), `US 4.2` (Should) | `FR-08`, `FR-09` | `ADMIN` (Nhập/Xem); `SALES_STAFF` (Xem tồn) |
| `UC005` / `F05, F06` | Lập hóa đơn bán hàng | Epic 5: `US 5.1` (Must); Epic 6: `US 6.1` (Must) | `FR-10`, `FR-11`, `FR-12` | `ADMIN`, `SALES_STAFF` |
| `UC006` / `F06` | Tra cứu bảo hành | Epic 6: `US 6.2` (Must) | `FR-13` | `ADMIN`, `SALES_STAFF` |
| `UC007` / `F07` | Tìm kiếm theo thông số | Epic 7: `US 7.1` (Should) | `FR-15` | `ADMIN`, `SALES_STAFF` |
| `UC008` / `F08` | Thống kê | Epic 8: `US 8.1`, `US 8.2` (Should) | `FR-16`, `FR-17`, `FR-18` | `ADMIN` |
| `UC009` / `F09` | Quản lý tài khoản & phân quyền | Epic 1: `US 1.2` (Must) | `FR-03` | `ADMIN` |
| `UC010` / `F10` | Tra cứu lịch sử bán hàng | Epic 5: `US 5.2` (Must) | `FR-14` | `ADMIN`, `SALES_STAFF` |

**11 Yêu cầu phi chức năng (`NFR-01` đến `NFR-11`)**: Java + Spring Boot + MVC (`NFR-01`, `NFR-02`), ứng dụng web cục bộ (`NFR-03`, `NFR-11`), phân quyền phía máy chủ (`NFR-04`), ràng buộc hãng/loại/thông số (`NFR-05`), bảo hành từ ngày bán (`NFR-06`), tồn kho không âm (`NFR-07`), phản hồi lọc <= 3 giây và 10 phiên đồng thời (`NFR-08`, `NFR-09`), toàn vẹn dữ liệu CSDL (`NFR-10`).

---

## 3. Kiến trúc hệ thống (`architure.docx` & `MoHinhPhanTich_Lapstore.docx`)

- **Kiểu kiến trúc**: Client-Server + Layered Architecture (`View -> Controller -> Service -> Repository -> Database`) + MVC.
- **Bảo mật (RBAC)**:
  - Xác thực qua Spring Security Form Login + `BCryptPasswordEncoder`; kiểm tra trạng thái `ACTIVE`/`LOCKED` ở `UserDetailsService`.
  - Phân quyền ở cả tầng URL (`SecurityConfig`) và phương thức (`@PreAuthorize`), bật CSRF cho toàn bộ form POST (kể cả `/logout`).
- **Quy tắc giao dịch trọng yếu**:
  - `SalesService.createInvoice()` bọc trong `@Transactional`: kiểm tra tồn kho (`quantity <= quantityOnHand`), lưu `Customer`, `Invoice`, `InvoiceItem` (lưu bản sao `unitPrice` tại lúc bán), trừ `InventoryItem.quantityOnHand` và tạo `WarrantyRecord` (`expiryDate = soldAt.toLocalDate().plusMonths(warrantyMonths)`).
  - Hóa đơn đã lưu là bất biến (chỉ đọc ở `/sales/history`).
  - Hãng còn sản phẩm bị chặn xóa (`FR-04`); sản phẩm đã có trong hóa đơn bị ẩn (`active = false`) thay vì xóa cứng (`US 3.1`).

---

## 4. Thiết kế cơ sở dữ liệu (`Design_Lapstore.docx`)

11 bảng InnoDB (`utf8mb4_unicode_ci`), khóa chính `id BIGINT AUTO_INCREMENT`, tiền tệ `DECIMAL(15,2)`:
1. `user_account` (`username` UNIQUE, `role` IN `ADMIN`/`SALES_STAFF`, `status` IN `ACTIVE`/`LOCKED`)
2. `manufacturer` (`name` UNIQUE)
3. `product` (`code` UNIQUE, `category` IN `MOUSE`/`KEYBOARD`/`RAM`/`STORAGE`, `selling_price > 0`, `warranty_months > 0`, `active`, FK `manufacturer_id` RESTRICT)
4. `product_specification` (FK `product_id` CASCADE, `spec_key`, `spec_value`, index `IX_spec_key_value`)
5. `inventory_item` (1-1 `product_id` UNIQUE CASCADE, `quantity_on_hand >= 0`, `low_stock_threshold >= 0`)
6. `import_receipt` (`receipt_code` UNIQUE, `imported_at`, `note`, FK `created_by` RESTRICT)
7. `import_item` (FK `receipt_id` CASCADE, FK `product_id` RESTRICT, `quantity > 0`, `unit_cost >= 0`)
8. `customer` (`full_name`, `phone` 10–11 số, index `IX_customer_phone`)
9. `invoice` (`invoice_code` UNIQUE, `sold_at` indexed, `total_amount >= 0`, FK `customer_id`, FK `sold_by` RESTRICT)
10. `invoice_item` (FK `invoice_id`, FK `product_id` RESTRICT, `quantity > 0`, `unit_price > 0`, `line_total > 0`)
11. `warranty_record` (1-1 `invoice_item_id` UNIQUE RESTRICT, `start_date`, `warranty_months > 0`, `expiry_date` indexed)

Tệp SQL đi kèm:
- `database/lapstore_schema.sql`
- `database/lapstore_demo_data.sql`
- `database/lapstore_queries.sql`
