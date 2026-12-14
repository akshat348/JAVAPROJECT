-- Run this file once in MySQL Workbench / MySQL command line
CREATE DATABASE IF NOT EXISTS return_desk;
USE return_desk;

DROP TABLE IF EXISTS exchanges;
DROP TABLE IF EXISTS refunds;
DROP TABLE IF EXISTS return_requests;
DROP TABLE IF EXISTS invoice_items;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS products;

CREATE TABLE products (
    product_id   INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category     VARCHAR(50),
    returnable   BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE invoices (
    invoice_id     INT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(30) NOT NULL UNIQUE,
    customer_name  VARCHAR(100),
    purchase_date  DATE NOT NULL
);

CREATE TABLE invoice_items (
    invoice_item_id INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id      INT NOT NULL,
    product_id      INT NOT NULL,
    quantity        INT NOT NULL CHECK (quantity > 0),
    unit_price      DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE return_requests (
    return_id          INT AUTO_INCREMENT PRIMARY KEY,
    invoice_item_id    INT NOT NULL,
    request_date       DATE NOT NULL,
    requested_quantity INT NOT NULL CHECK (requested_quantity > 0),
    reason             VARCHAR(255) NOT NULL,
    status             VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    decision_reason    VARCHAR(255),
    FOREIGN KEY (invoice_item_id) REFERENCES invoice_items(invoice_item_id)
);

CREATE TABLE refunds (
    refund_id    INT AUTO_INCREMENT PRIMARY KEY,
    return_id    INT NOT NULL UNIQUE,
    amount       DECIMAL(10,2) NOT NULL,
    method       VARCHAR(30),
    reference_no VARCHAR(50),
    refunded_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (return_id) REFERENCES return_requests(return_id)
);

CREATE TABLE exchanges (
    exchange_id            INT AUTO_INCREMENT PRIMARY KEY,
    return_id              INT NOT NULL UNIQUE,
    replacement_product_id INT NOT NULL,
    quantity               INT NOT NULL,
    exchanged_at           DATETIME DEFAULT CURRENT_TIMESTAMP,
    notes                  VARCHAR(255),
    FOREIGN KEY (return_id) REFERENCES return_requests(return_id),
    FOREIGN KEY (replacement_product_id) REFERENCES products(product_id)
);

-- ---------------- sample data (dates are relative to today) ----------------
INSERT INTO products (product_name, category, returnable) VALUES
 ('Wireless Mouse', 'Electronics', TRUE),
 ('Keyboard',       'Electronics', TRUE),
 ('USB Cable',      'Accessories', TRUE),
 ('Headphones',     'Electronics', TRUE),
 ('Earphones',      'Hygiene',     FALSE),   -- non-returnable product
 ('Laptop Bag',     'Accessories', TRUE);

INSERT INTO invoices (invoice_number, customer_name, purchase_date) VALUES
 ('INV-1001', 'Rahul Sharma', DATE_SUB(CURDATE(), INTERVAL 5 DAY)),    -- inside window
 ('INV-1002', 'Priya Singh',  DATE_SUB(CURDATE(), INTERVAL 60 DAY)),   -- window expired
 ('INV-1003', 'Amit Verma',   DATE_SUB(CURDATE(), INTERVAL 10 DAY));

INSERT INTO invoice_items (invoice_id, product_id, quantity, unit_price) VALUES
 (1, 1, 2, 450.00),
 (1, 2, 1, 1200.00),
 (1, 5, 1, 300.00),
 (2, 4, 1, 2500.00),
 (2, 3, 3, 150.00),
 (3, 6, 2, 899.00),
 (3, 1, 1, 450.00);
