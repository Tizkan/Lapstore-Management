-- Lapstore Demo Data (MySQL 8.0+)
-- Mat khau mac dinh cua tat ca tai khoan mau: "123456" (BCrypt cost 10)
USE lapstore;

INSERT INTO user_account (full_name, username, password_hash, role, status) VALUES
('Nguyễn Hoàng Nam', 'admin.nam', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'ACTIVE'),
('Đỗ Minh Tuấn', 'tuan.dm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SALES_STAFF', 'LOCKED'),
('Lê Văn Hải', 'hai.lv', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SALES_STAFF', 'ACTIVE'),
('Vũ Thu Hà', 'ha.vt', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'ACTIVE'),
('Trần Thị Minh Anh', 'nv.minhanh', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SALES_STAFF', 'ACTIVE');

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
('SP-004', 'Ổ cứng SSD Samsung 980 512GB NVMe', 'STORAGE', 1350000.00, 60, 1, 2),
('SP-005', 'Ổ cứng SSD Kingston NV2 1TB NVMe', 'STORAGE', 1590000.00, 36, 1, 1),
('SP-006', 'Chuột Logitech G304 Lightspeed Wireless', 'MOUSE', 790000.00, 24, 1, 3),
('SP-007', 'Bàn phím cơ Keychron K2 Pro Wireless', 'KEYBOARD', 2150000.00, 12, 1, 4);

INSERT INTO product_specification (product_id, spec_key, spec_value) VALUES
(1, 'Chuẩn DDR', 'DDR4'), (1, 'Dung lượng', '16GB'), (1, 'Bus', '3200'), (1, 'Độ trễ', 'CL16'),
(2, 'Chuẩn DDR', 'DDR4'), (2, 'Dung lượng', '16GB'), (2, 'Bus', '3200'), (2, 'Form', 'SO-DIMM'),
(3, 'Chuẩn DDR', 'DDR4'), (3, 'Dung lượng', '16GB'), (3, 'Bus', '3200'), (3, 'Độ trễ', 'CL16'),
(4, 'Dung lượng', '512GB'), (4, 'Chuẩn kết nối', 'NVMe PCIe 3.0'), (4, 'Loại ổ', 'SSD M.2'),
(5, 'Dung lượng', '1TB'), (5, 'Chuẩn kết nối', 'NVMe PCIe 4.0'), (5, 'Loại ổ', 'SSD M.2'),
(6, 'DPI', '12000'), (6, 'Kết nối', 'Wireless 2.4GHz'), (6, 'Trọng lượng', '99g'),
(7, 'Layout', '75%'), (7, 'Switch', 'Gateron Brown'), (7, 'Kết nối', 'Bluetooth / USB-C');

INSERT INTO inventory_item (product_id, quantity_on_hand, low_stock_threshold, updated_at) VALUES
(1, 12, 5, NOW()),
(2, 3, 5, NOW()),
(3, 8, 5, NOW()),
(4, 4, 5, NOW()),
(5, 15, 5, NOW()),
(6, 2, 5, NOW()),
(7, 9, 4, NOW());
