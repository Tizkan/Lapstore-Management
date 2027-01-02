-- Lapstore Reference Queries (Design_Lapstore.docx Section 9.1)
USE lapstore;

-- 1. Loc san pham RAM DDR4 16GB (UC007)
SELECT p.code, p.name, m.name AS manufacturer, p.selling_price, i.quantity_on_hand, p.warranty_months
FROM product p
JOIN manufacturer m ON p.manufacturer_id = m.id
JOIN inventory_item i ON i.product_id = p.id
WHERE p.active = 1
  AND p.category = 'RAM'
  AND EXISTS (SELECT 1 FROM product_specification s WHERE s.product_id = p.id AND s.spec_key = 'Chuẩn DDR' AND s.spec_value = 'DDR4')
  AND EXISTS (SELECT 1 FROM product_specification s WHERE s.product_id = p.id AND s.spec_key = 'Dung lượng' AND s.spec_value = '16GB');

-- 2. Tra cuu tinh trang bao hanh dong theo ngay hien tai (UC006)
SELECT inv.invoice_code, c.full_name, c.phone, p.code AS product_code, p.name AS product_name,
       w.start_date, w.expiry_date,
       CASE WHEN CURRENT_DATE <= w.expiry_date THEN 'VALID' ELSE 'EXPIRED' END AS warranty_status
FROM warranty_record w
JOIN invoice_item ii ON w.invoice_item_id = ii.id
JOIN invoice inv ON ii.invoice_id = inv.id
JOIN customer c ON inv.customer_id = c.id
JOIN product p ON ii.product_id = p.id
WHERE inv.invoice_code = 'HD0001' OR c.phone = '0912345678';

-- 3. Bao cao doanh thu theo khoang thoi gian (UC008)
SELECT DATE(sold_at) AS sale_date, COUNT(*) AS invoice_count, SUM(total_amount) AS revenue
FROM invoice
WHERE sold_at BETWEEN '2026-01-01 00:00:00' AND '2026-12-31 23:59:59'
GROUP BY DATE(sold_at)
ORDER BY sale_date DESC;

-- 4. Bao cao san pham ban chay theo san pham va theo hang (UC008)
SELECT p.code, p.name, m.name AS manufacturer, SUM(ii.quantity) AS total_sold, SUM(ii.line_total) AS total_revenue
FROM invoice_item ii
JOIN invoice inv ON ii.invoice_id = inv.id
JOIN product p ON ii.product_id = p.id
JOIN manufacturer m ON p.manufacturer_id = m.id
WHERE inv.sold_at BETWEEN '2026-01-01 00:00:00' AND '2026-12-31 23:59:59'
GROUP BY p.id, p.code, p.name, m.name
ORDER BY total_sold DESC;
