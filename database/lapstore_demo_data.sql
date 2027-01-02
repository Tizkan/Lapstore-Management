-- Lapstore Demo Data (MySQL 8.0+)
-- Mat khau mac dinh cua tat ca tai khoan mau: "123456" (BCrypt cost 10)
-- Dong bo day du voi bo DataInitializer trong ma nguon Java (6 tai khoan, 5 hang, 8 san pham, 1 phieu nhap, 5 hoa don, 5 bao hanh)
USE lapstore;

INSERT INTO user_account (full_name, username, password_hash, role, status) VALUES
('Nguyễn Hoàng Nam', 'admin.nam', '$2a$10$eo39ZvObcEATtWxmOoDVwe2MzG21V07AZi9xBvwzcFFhz9Ssh7FLe', 'ADMIN', 'ACTIVE'),
('Đỗ Minh Tuấn', 'tuan.dm', '$2a$10$eo39ZvObcEATtWxmOoDVwe2MzG21V07AZi9xBvwzcFFhz9Ssh7FLe', 'SALES_STAFF', 'LOCKED'),
('Lê Văn Hải', 'hai.lv', '$2a$10$eo39ZvObcEATtWxmOoDVwe2MzG21V07AZi9xBvwzcFFhz9Ssh7FLe', 'SALES_STAFF', 'ACTIVE'),
('Vũ Thu Hà', 'ha.vt', '$2a$10$eo39ZvObcEATtWxmOoDVwe2MzG21V07AZi9xBvwzcFFhz9Ssh7FLe', 'ADMIN', 'ACTIVE'),
('Trần Thị Minh Anh', 'nv.minhanh', '$2a$10$eo39ZvObcEATtWxmOoDVwe2MzG21V07AZi9xBvwzcFFhz9Ssh7FLe', 'SALES_STAFF', 'ACTIVE'),
('Hoàng Gia Huy', 'huy.hg', '$2a$10$eo39ZvObcEATtWxmOoDVwe2MzG21V07AZi9xBvwzcFFhz9Ssh7FLe', 'SALES_STAFF', 'ACTIVE');

INSERT INTO manufacturer (name, description) VALUES
('Kingston', 'Hãng bộ nhớ RAM và ổ cứng SSD'),
('Samsung', 'Hãng ổ cứng SSD NVMe và linh kiện lưu trữ'),
('Logitech', 'Hãng chuột và bàn phím máy tính'),
('Keychron', 'Hãng bàn phím cơ không dây'),
('Corsair', 'Hãng RAM gaming và phụ kiện PC');

INSERT INTO product (code, name, category, selling_price, warranty_months, active, manufacturer_id) VALUES
('SP-001', 'RAM Kingston Fury Beast 16GB DDR4 3200', 'RAM', 950000.00, 36, 1, 1),
('SP-002', 'RAM Kingston Fury Impact 16GB DDR4 SO-DIMM', 'RAM', 1050000.00, 36, 1, 1),
('SP-003', 'RAM Corsair Vengeance LPX 16GB DDR4 3200', 'RAM', 1120000.00, 36, 1, 5),
('SP-004', 'RAM Kingston Fury Beast RGB 16GB DDR4 3200', 'RAM', 1190000.00, 36, 1, 1),
('SP-005', 'Ổ cứng SSD Samsung 980 512GB NVMe', 'STORAGE', 1350000.00, 60, 1, 2),
('SP-006', 'Ổ cứng SSD Kingston NV2 1TB NVMe', 'STORAGE', 1590000.00, 36, 1, 1),
('SP-007', 'Chuột Logitech G304 Lightspeed Wireless', 'MOUSE', 790000.00, 24, 1, 3),
('SP-008', 'Bàn phím cơ Keychron K2 Pro Wireless', 'KEYBOARD', 2150000.00, 12, 1, 4);

INSERT INTO product_specification (product_id, spec_key, spec_value) VALUES
(1, 'Chuẩn DDR', 'DDR4'), (1, 'Dung lượng', '16GB'), (1, 'Bus', '3200'), (1, 'Độ trễ', 'CL16'),
(2, 'Chuẩn DDR', 'DDR4'), (2, 'Dung lượng', '16GB'), (2, 'Bus', '3200'), (2, 'Form', 'SO-DIMM'),
(3, 'Chuẩn DDR', 'DDR4'), (3, 'Dung lượng', '16GB'), (3, 'Bus', '3200'), (3, 'Độ trễ', 'CL16'),
(4, 'Chuẩn DDR', 'DDR4'), (4, 'Dung lượng', '16GB'), (4, 'Bus', '3200'), (4, 'LED', 'RGB'),
(5, 'Dung lượng', '512GB'), (5, 'Chuẩn kết nối', 'NVMe PCIe 3.0'), (5, 'Loại ổ', 'SSD M.2'),
(6, 'Dung lượng', '1TB'), (6, 'Chuẩn kết nối', 'NVMe PCIe 4.0'), (6, 'Loại ổ', 'SSD M.2'),
(7, 'DPI', '12000'), (7, 'Kết nối', 'Wireless 2.4GHz'), (7, 'Trọng lượng', '99g'),
(8, 'Layout', '75%'), (8, 'Switch', 'Gateron Brown'), (8, 'Kết nối', 'Bluetooth / USB-C');

INSERT INTO inventory_item (product_id, quantity_on_hand, low_stock_threshold, updated_at) VALUES
(1, 12, 5, NOW()),
(2, 3, 5, NOW()),
(3, 8, 5, NOW()),
(4, 10, 5, NOW()),
(5, 4, 5, NOW()),
(6, 15, 5, NOW()),
(7, 2, 5, NOW()),
(8, 9, 4, NOW());

INSERT INTO import_receipt (receipt_code, imported_at, note, created_by) VALUES
('PN0001', DATE_SUB(NOW(), INTERVAL 10 DAY), 'Nhập lô hàng tháng 12', 1);

INSERT INTO import_item (receipt_id, product_id, quantity, unit_cost) VALUES
(1, 1, 14, 700000.00),
(1, 5, 5, 1020000.00);

INSERT INTO customer (full_name, phone) VALUES
('Nguyễn Văn Minh', '0912345678'),
('Trần Quốc Bảo', '0987654321'),
('Phạm Thị Lan', '0905112233');

INSERT INTO invoice (invoice_code, sold_at, total_amount, customer_id, sold_by) VALUES
('HD0001', DATE_SUB(NOW(), INTERVAL 5 DAY), 1900000.00, 1, 5),
('HD0002', DATE_SUB(NOW(), INTERVAL 3 DAY), 1350000.00, 2, 5),
('HD0003', DATE_SUB(NOW(), INTERVAL 1 DAY), 2150000.00, 3, 1),
('HD0004', DATE_SUB(NOW(), INTERVAL 30 MONTH), 2150000.00, 1, 5),
('HD0005', DATE_SUB(NOW(), INTERVAL 26 MONTH), 790000.00, 2, 5);

INSERT INTO invoice_item (invoice_id, product_id, quantity, unit_price, line_total) VALUES
(1, 1, 2, 950000.00, 1900000.00),
(2, 5, 1, 1350000.00, 1350000.00),
(3, 8, 1, 2150000.00, 2150000.00),
(4, 8, 1, 2150000.00, 2150000.00),
(5, 7, 1, 790000.00, 790000.00);

INSERT INTO warranty_record (invoice_item_id, start_date, warranty_months, expiry_date) VALUES
(1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 36, DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 5 DAY), INTERVAL 36 MONTH)),
(2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 60, DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 3 DAY), INTERVAL 60 MONTH)),
(3, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 12, DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 1 DAY), INTERVAL 12 MONTH)),
(4, DATE_SUB(CURDATE(), INTERVAL 30 MONTH), 12, DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 30 MONTH), INTERVAL 12 MONTH)),
(5, DATE_SUB(CURDATE(), INTERVAL 26 MONTH), 24, DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 26 MONTH), INTERVAL 24 MONTH));
