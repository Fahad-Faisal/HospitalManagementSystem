-- ============================================================================
-- BILLING TABLE DDL
-- ============================================================================
CREATE TABLE billing (
                         id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
                         bill_number         VARCHAR(50) NOT NULL UNIQUE,
                         patient_id          BIGINT NOT NULL,
                         consultation_fee    DECIMAL(10,2) DEFAULT 0,
                         medicine_fee        DECIMAL(10,2) DEFAULT 0,
                         lab_fee             DECIMAL(10,2) DEFAULT 0,
                         other_charges       DECIMAL(10,2) DEFAULT 0,
                         total_amount        DECIMAL(10,2) DEFAULT 0,
                         tax                 DECIMAL(10,2) DEFAULT 0,
                         discount            DECIMAL(10,2) DEFAULT 0,
                         net_amount          DECIMAL(10,2) DEFAULT 0,
                         bill_date           DATETIME,
                         status              VARCHAR(20) DEFAULT 'PENDING',
                         notes               TEXT,
                         FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE CASCADE
);

-- ============================================================================
-- PAYMENT TABLE DDL
-- ============================================================================
CREATE TABLE payment (
                         id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
                         billing_id          BIGINT NOT NULL UNIQUE,
                         amount              DECIMAL(10,2),
                         payment_method      VARCHAR(20),
                         transaction_id      VARCHAR(100),
                         payment_date        DATETIME,
                         status              VARCHAR(20),
                         FOREIGN KEY (billing_id) REFERENCES billing(id) ON DELETE CASCADE
);

-- ============================================================================
-- SAMPLE BILLING DATA
-- ============================================================================
INSERT INTO billing (bill_number, patient_id, consultation_fee, medicine_fee, lab_fee, other_charges, total_amount, tax, discount, net_amount, bill_date, status) VALUES
                                                                                                                                                                      ('BILL2024001', 1, 150.00, 45.00, 100.00, 0, 295.00, 29.50, 0, 324.50, DATE_SUB(NOW(), INTERVAL 30 DAY), 'PAID'),
                                                                                                                                                                      ('BILL2024002', 2, 200.00, 60.00, 150.00, 0, 410.00, 41.00, 20.00, 431.00, DATE_SUB(NOW(), INTERVAL 25 DAY), 'PAID'),
                                                                                                                                                                      ('BILL2024003', 3, 120.00, 35.00, 50.00, 0, 205.00, 20.50, 0, 225.50, DATE_SUB(NOW(), INTERVAL 20 DAY), 'PAID'),
                                                                                                                                                                      ('BILL2024004', 4, 180.00, 25.00, 200.00, 50.00, 455.00, 45.50, 50.00, 450.50, DATE_SUB(NOW(), INTERVAL 18 DAY), 'PAID'),
                                                                                                                                                                      ('BILL2024005', 5, 130.00, 40.00, 0, 0, 170.00, 17.00, 0, 187.00, DATE_SUB(NOW(), INTERVAL 15 DAY), 'PAID'),
                                                                                                                                                                      ('BILL2024006', 6, 250.00, 30.00, 300.00, 0, 580.00, 58.00, 100.00, 538.00, DATE_SUB(NOW(), INTERVAL 12 DAY), 'PAID'),
                                                                                                                                                                      ('BILL2024007', 7, 200.00, 55.00, 0, 0, 255.00, 25.50, 0, 280.50, DATE_SUB(NOW(), INTERVAL 10 DAY), 'PENDING'),
                                                                                                                                                                      ('BILL2024008', 8, 150.00, 20.00, 100.00, 0, 270.00, 27.00, 0, 297.00, DATE_SUB(NOW(), INTERVAL 8 DAY), 'PENDING'),
                                                                                                                                                                      ('BILL2024009', 1, 150.00, 0, 0, 0, 150.00, 15.00, 0, 165.00, NOW(), 'PENDING'),
                                                                                                                                                                      ('BILL2024010', 2, 200.00, 0, 0, 0, 200.00, 20.00, 0, 220.00, NOW(), 'PENDING');

-- ============================================================================
-- SAMPLE PAYMENT DATA
-- ============================================================================
INSERT INTO payment (billing_id, amount, payment_method, transaction_id, payment_date, status) VALUES
                                                                                                   (1, 324.50, 'CARD', 'TXN001234', DATE_SUB(NOW(), INTERVAL 30 DAY), 'SUCCESS'),
                                                                                                   (2, 431.00, 'CASH', NULL, DATE_SUB(NOW(), INTERVAL 25 DAY), 'SUCCESS'),
                                                                                                   (3, 225.50, 'ONLINE', 'ONLINE12345', DATE_SUB(NOW(), INTERVAL 20 DAY), 'SUCCESS'),
                                                                                                   (4, 450.50, 'CARD', 'TXN005678', DATE_SUB(NOW(), INTERVAL 18 DAY), 'SUCCESS'),
                                                                                                   (5, 187.00, 'CASH', NULL, DATE_SUB(NOW(), INTERVAL 15 DAY), 'SUCCESS'),
                                                                                                   (6, 538.00, 'ONLINE', 'ONLINE67890', DATE_SUB(NOW(), INTERVAL 12 DAY), 'SUCCESS');


-- ============================================================================
-- PATIENT DASHBOARD - BILLING QUERIES
-- ============================================================================

-- Count pending bills for patient
SELECT COUNT(*) as pending_bills
FROM billing
WHERE patient_id = 1
  AND status = 'PENDING';

-- Count paid bills for patient
SELECT COUNT(*) as paid_bills
FROM billing
WHERE patient_id = 1
  AND status = 'PAID';

-- Get total amount spent by patient
SELECT COALESCE(SUM(net_amount), 0) as total_spent
FROM billing
WHERE patient_id = 1
  AND status = 'PAID';

-- Get pending bills with details (for dashboard)
SELECT
    b.id,
    b.bill_number,
    b.bill_date,
    DATE_FORMAT(b.bill_date, '%d/%m/%Y') as formatted_date,
    b.total_amount,
    b.discount,
    b.tax,
    b.net_amount,
    b.status
FROM billing b
WHERE b.patient_id = 1
  AND b.status = 'PENDING'
ORDER BY b.bill_date DESC;


-- ============================================================================
-- PATIENT VIEW ALL BILLS
-- ============================================================================

-- Get all bills for a patient
SELECT
    b.id,
    b.bill_number,
    b.bill_date,
    DATE_FORMAT(b.bill_date, '%d/%m/%Y') as formatted_date,
    b.consultation_fee,
    b.medicine_fee,
    b.lab_fee,
    b.other_charges,
    b.total_amount,
    b.discount,
    b.tax,
    b.net_amount,
    b.status,
    b.notes
FROM billing b
WHERE b.patient_id = 1
ORDER BY b.bill_date DESC;



-- Get bill by ID with full details (for receipt)
SELECT
    b.*,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    p.email as patient_email,
    p.address as patient_address,
    pay.amount as paid_amount,
    pay.payment_method,
    pay.transaction_id,
    pay.payment_date,
    pay.status as payment_status
FROM billing b
         JOIN patient p ON b.patient_id = p.id
         LEFT JOIN payment pay ON b.id = pay.billing_id
WHERE b.id = 10 AND b.patient_id = 1;

-- Get bills by date range (patient)
SELECT
    bill_number,
    bill_date,
    DATE_FORMAT(bill_date, '%d/%m/%Y') as formatted_date,
    total_amount,
    discount,
    tax,
    net_amount,
    status
FROM billing
WHERE patient_id = 1
  AND bill_date BETWEEN '2024-01-01' AND '2024-12-31'
ORDER BY bill_date DESC;




-- ============================================================================
-- PATIENT PAYMENT QUERIES
-- ============================================================================

-- Insert payment record
INSERT INTO payment (
    billing_id,
    amount,
    payment_method,
    transaction_id,
    payment_date,
    status
) VALUES (
             10,
             324.50,
             'CARD',
             'TXN123456789',
             NOW(),
             'SUCCESS'
         );

-- Update bill status after payment
UPDATE billing
SET status = 'PAID'
WHERE id = 10 AND patient_id = 1;

-- Get payment history for patient
SELECT
    p.id as payment_id,
    p.amount,
    p.payment_method,
    p.transaction_id,
    p.payment_date,
    DATE_FORMAT(p.payment_date, '%d/%m/%Y %h:%i %p') as formatted_payment_date,
    p.status as payment_status,
    b.bill_number,
    b.net_amount as bill_amount,
    b.bill_date
FROM payment p
         JOIN billing b ON p.billing_id = b.id
WHERE b.patient_id = 1
ORDER BY p.payment_date DESC;

-- Get payment by billing ID
SELECT * FROM payment WHERE billing_id = 10;

-- Check if bill is already paid
SELECT status FROM billing WHERE id = 10;


-- ============================================================================
-- ADMIN VIEW ALL BILLS
-- ============================================================================

-- Get bills by status (admin)
SELECT
    b.bill_number,
    b.bill_date,
    b.net_amount,
    b.status,
    p.name as patient_name
FROM billing b
         JOIN patient p ON b.patient_id = p.id
WHERE b.status = 'PENDING'
ORDER BY b.bill_date ASC;

-- Get bills by date range (admin)
SELECT
    b.bill_number,
    b.bill_date,
    b.net_amount,
    b.status,
    p.name as patient_name
FROM billing b
         JOIN patient p ON b.patient_id = p.id
WHERE b.bill_date BETWEEN '2024-12-01' AND '2024-12-31'
ORDER BY b.bill_date DESC;

-- Search bills by patient name or bill number
SELECT
    b.id,
    b.bill_number,
    b.bill_date,
    b.net_amount,
    b.status,
    p.name as patient_name
FROM billing b
         JOIN patient p ON b.patient_id = p.id
WHERE p.name LIKE '%Alice%' OR b.bill_number LIKE '%BILL%'
ORDER BY b.bill_date DESC;

-- ============================================================================
-- ADMIN CREATE BILL QUERIES
-- ============================================================================


-- Insert new bill
INSERT INTO billing (
    bill_number,
    patient_id,
    consultation_fee,
    medicine_fee,
    lab_fee,
    other_charges,
    total_amount,
    tax,
    discount,
    net_amount,
    bill_date,
    status,
    notes
) VALUES (
             'BILL2024011',
             1,
             150.00,
             45.00,
             100.00,
             0,
             295.00,
             29.50,
             0,
             324.50,
             NOW(),
             'PENDING',
             'Regular consultation bill'
         );

-- Get patient details for bill creation
SELECT id, name, patient_id, phone, email FROM patient WHERE id = 1;

-- Calculate total amount
SELECT
    (consultation_fee + medicine_fee + lab_fee + other_charges) as total_amount,
    ((consultation_fee + medicine_fee + lab_fee + other_charges) * tax / 100) as tax_amount,
    (consultation_fee + medicine_fee + lab_fee + other_charges) - discount + ((consultation_fee + medicine_fee + lab_fee + other_charges) * tax / 100) as net_amount
FROM billing
WHERE id = 1;

-- ============================================================================
-- ADMIN UPDATE BILL QUERIES
-- ============================================================================

-- Update bill amounts
UPDATE billing
SET
    consultation_fee = 200.00,
    medicine_fee = 60.00,
    lab_fee = 150.00,
    other_charges = 25.00,
    total_amount = consultation_fee + medicine_fee + lab_fee + other_charges,
    net_amount = total_amount - discount + (total_amount * tax / 100)
WHERE id = 10;

-- Apply discount to bill
UPDATE billing
SET
    discount = 50.00,
    net_amount = total_amount - discount + (total_amount * tax / 100)
WHERE id = 10;

-- Update tax percentage
UPDATE billing
SET
    tax = 18.00,
    net_amount = total_amount - discount + (total_amount * tax / 100)
WHERE id = 10;

-- Update bill status
UPDATE billing SET status = 'PAID' WHERE id = 10;

-- Update bill notes
UPDATE billing SET notes = 'Updated bill with new charges' WHERE id = 10;

-- ============================================================================
-- ADMIN DELETE BILL QUERIES
-- ============================================================================

-- Check if bill has payment before deletion
SELECT COUNT(*) as has_payment FROM payment WHERE billing_id = 10;

-- Delete payment first (if exists)
DELETE FROM payment WHERE billing_id = 10;

-- Delete bill
DELETE FROM billing WHERE id = 10 AND status = 'PENDING';

-- Delete bill with payment (cascade)
DELETE FROM billing WHERE id = 10;


-- ============================================================================
-- ADMIN PAYMENT PROCESSING QUERIES
-- ============================================================================

-- Process payment for a bill
INSERT INTO payment (
    billing_id,
    amount,
    payment_method,
    transaction_id,
    payment_date,
    status
) VALUES (
             7,
             280.50,
             'CARD',
             'TXN987654321',
             NOW(),
             'SUCCESS'
         );

-- Update bill status after payment
UPDATE billing SET status = 'PAID' WHERE id = 7;

-- Get payment details for receipt
SELECT
    p.*,
    b.bill_number,
    b.bill_date,
    b.net_amount,
    p.name as patient_name
FROM payment p
         JOIN billing b ON p.billing_id = b.id
WHERE p.billing_id = 7;

-- Update payment status
UPDATE payment SET status = 'FAILED' WHERE id = 5;

-- Update transaction ID for payment
UPDATE payment SET transaction_id = 'TXN_UPDATED_12345' WHERE id = 2;



-- ============================================================================
-- ADMIN PENDING BILLS QUERIES
-- ============================================================================

-- Get all pending bills
SELECT
    b.id,
    b.bill_number,
    b.bill_date,
    b.net_amount,
    p.name as patient_name,
    p.patient_id,
    p.phone,
    DATEDIFF(NOW(), b.bill_date) as days_overdue
FROM billing b
         JOIN patient p ON b.patient_id = p.id
WHERE b.status = 'PENDING'
ORDER BY b.bill_date ASC;

-- Get unpaid bills older than 30 days
SELECT
    b.bill_number,
    p.name as patient_name,
    b.bill_date,
    b.net_amount,
    DATEDIFF(NOW(), b.bill_date) as days_overdue
FROM billing b
         JOIN patient p ON b.patient_id = p.id
WHERE b.status = 'PENDING'
  AND b.bill_date < DATE_SUB(NOW(), INTERVAL 30 DAY)
ORDER BY b.bill_date ASC;

-- Count pending bills
SELECT COUNT(*) as pending_bills_count FROM billing WHERE status = 'PENDING';

