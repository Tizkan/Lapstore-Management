-- Lapstore Database Schema (MySQL 8.0.16+ InnoDB)
-- Dong bo 100% voi Design_Lapstore.docx (11 bang, 11 FK, UNIQUE, CHECK, 4 chi muc)

CREATE DATABASE IF NOT EXISTS lapstore
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE lapstore;

CREATE TABLE user_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT UQ_user_account_username UNIQUE (username),
    CONSTRAINT CK_user_role CHECK (role IN ('ADMIN', 'SALES_STAFF')),
    CONSTRAINT CK_user_status CHECK (status IN ('ACTIVE', 'LOCKED'))
) ENGINE=InnoDB;

CREATE TABLE manufacturer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    CONSTRAINT UQ_manufacturer_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(20) NOT NULL,
    selling_price DECIMAL(15, 2) NOT NULL,
    warranty_months INT NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    manufacturer_id BIGINT NOT NULL,
    CONSTRAINT UQ_product_code UNIQUE (code),
    CONSTRAINT CK_product_category CHECK (category IN ('MOUSE', 'KEYBOARD', 'RAM', 'STORAGE')),
    CONSTRAINT CK_product_price CHECK (selling_price > 0),
    CONSTRAINT CK_product_warranty CHECK (warranty_months > 0),
    CONSTRAINT FK_product_manufacturer FOREIGN KEY (manufacturer_id) REFERENCES manufacturer(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX IX_product_name ON product (name);

CREATE TABLE product_specification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    spec_key VARCHAR(50) NOT NULL,
    spec_value VARCHAR(100) NOT NULL,
    CONSTRAINT FK_spec_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX IX_spec_key_value ON product_specification (spec_key, spec_value);

CREATE TABLE inventory_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    quantity_on_hand INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 5,
    updated_at DATETIME NULL,
    CONSTRAINT UQ_inventory_product UNIQUE (product_id),
    CONSTRAINT CK_inventory_qty CHECK (quantity_on_hand >= 0),
    CONSTRAINT CK_inventory_threshold CHECK (low_stock_threshold >= 0),
    CONSTRAINT FK_inventory_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE import_receipt (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    receipt_code VARCHAR(50) NOT NULL,
    imported_at DATETIME NOT NULL,
    note VARCHAR(255) NULL,
    created_by BIGINT NOT NULL,
    CONSTRAINT UQ_import_receipt_code UNIQUE (receipt_code),
    CONSTRAINT FK_import_receipt_user FOREIGN KEY (created_by) REFERENCES user_account(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE import_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    receipt_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_cost DECIMAL(15, 2) NOT NULL,
    CONSTRAINT CK_import_item_qty CHECK (quantity > 0 AND unit_cost >= 0),
    CONSTRAINT FK_import_item_receipt FOREIGN KEY (receipt_id) REFERENCES import_receipt(id) ON DELETE CASCADE,
    CONSTRAINT FK_import_item_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(11) NOT NULL
) ENGINE=InnoDB;

CREATE INDEX IX_customer_name ON customer (full_name);
CREATE INDEX IX_customer_phone ON customer (phone);

CREATE TABLE invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_code VARCHAR(50) NOT NULL,
    sold_at DATETIME NOT NULL,
    total_amount DECIMAL(15, 2) NOT NULL,
    customer_id BIGINT NOT NULL,
    sold_by BIGINT NOT NULL,
    CONSTRAINT UQ_invoice_code UNIQUE (invoice_code),
    CONSTRAINT CK_invoice_total CHECK (total_amount >= 0),
    CONSTRAINT FK_invoice_customer FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE RESTRICT,
    CONSTRAINT FK_invoice_user FOREIGN KEY (sold_by) REFERENCES user_account(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX IX_invoice_sold_at ON invoice (sold_at);

CREATE TABLE invoice_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(15, 2) NOT NULL,
    line_total DECIMAL(15, 2) NOT NULL,
    CONSTRAINT CK_invoice_item_val CHECK (quantity > 0 AND unit_price > 0 AND line_total > 0),
    CONSTRAINT FK_invoice_item_invoice FOREIGN KEY (invoice_id) REFERENCES invoice(id) ON DELETE RESTRICT,
    CONSTRAINT FK_invoice_item_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE warranty_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_item_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    warranty_months INT NOT NULL,
    expiry_date DATE NOT NULL,
    CONSTRAINT UQ_warranty_invoice_item UNIQUE (invoice_item_id),
    CONSTRAINT CK_warranty_months CHECK (warranty_months > 0),
    CONSTRAINT FK_warranty_invoice_item FOREIGN KEY (invoice_item_id) REFERENCES invoice_item(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX IX_warranty_expiry ON warranty_record (expiry_date);
