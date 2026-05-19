-- ============================================================================
-- PATIENT TABLE DDL
-- ============================================================================
CREATE TABLE patient (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    patient_id      VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(20) NOT NULL,
    address         TEXT,
    date_of_birth   DATE,
    gender          VARCHAR(10),
    blood_group     VARCHAR(5),
    password        VARCHAR(100) NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMP NULL
);

-- ============================================================================
-- PATIENT_HISTORY TABLE DDL
-- ============================================================================
CREATE TABLE patient_history (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    patient_id      BIGINT NOT NULL,
    diagnosis       TEXT,
    treatment       TEXT,
    notes           TEXT,
    record_date     DATETIME,
    FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE CASCADE
);



-- ============================================================================
-- SAMPLE PATIENT DATA
-- ============================================================================
INSERT INTO patient (patient_id, name, email, phone, address, date_of_birth, gender, blood_group, password) VALUES
('PAT001', 'Alice Brown', 'alice.brown@email.com', '+1-555-1001', '123 Main St, New York, NY 10001', '1990-05-15', 'Female', 'A+', 'patient123'),
('PAT002', 'Bob Miller', 'bob.miller@email.com', '+1-555-1002', '456 Oak Ave, Los Angeles, CA 90001', '1985-08-22', 'Male', 'O+', 'patient123'),
('PAT003', 'Carol White', 'carol.white@email.com', '+1-555-1003', '789 Pine Rd, Chicago, IL 60601', '1992-03-10', 'Female', 'B+', 'patient123'),
('PAT004', 'David Green', 'david.green@email.com', '+1-555-1004', '321 Elm St, Houston, TX 77001', '1988-11-30', 'Male', 'AB+', 'patient123'),
('PAT005', 'Emma Black', 'emma.black@email.com', '+1-555-1005', '654 Maple Dr, Phoenix, AZ 85001', '1995-07-18', 'Female', 'A-', 'patient123');

-- ============================================================================
-- SAMPLE PATIENT HISTORY DATA
-- ============================================================================
INSERT INTO patient_history (patient_id, diagnosis, treatment, notes, record_date) VALUES
(1, 'Hypertension', 'Lifestyle changes and medication', 'BP under control with medication', DATE_SUB(NOW(), INTERVAL 30 DAY)),
(2, 'Chronic Migraine', 'Preventive and acute treatment', 'Reduced frequency of attacks', DATE_SUB(NOW(), INTERVAL 25 DAY)),
(3, 'Acute Bronchitis', 'Antibiotics and rest', 'Full recovery', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(4, 'ACL Sprain', 'Physical therapy', 'Improving gradually', DATE_SUB(NOW(), INTERVAL 18 DAY)),
(5, 'Contact Dermatitis', 'Topical steroids', 'Skin cleared', DATE_SUB(NOW(), INTERVAL 15 DAY));

-- ============================================================================
-- PATIENT DASHBOARD QUERIES
-- ============================================================================

-- Get patient details by ID (for dashboard)
SELECT * FROM patient WHERE id = 1;

-- Get patient by patient_id (for login)
SELECT * FROM patient WHERE patient_id = 'PAT001';

-- Get patient by email
SELECT * FROM patient WHERE email = 'alice.brown@email.com';

-- Get patient by phone
SELECT * FROM patient WHERE phone = '+1-555-1001';

-- Count total appointments for a patient
SELECT COUNT(*) as total_appointments FROM appointment WHERE patient_id = 1;

-- Count upcoming appointments (future appointments)
SELECT COUNT(*) as upcoming_appointments 
FROM appointment 
WHERE patient_id = 1 
AND appointment_date_time > NOW() 
AND status != 'CANCELLED';

-- Count completed appointments
SELECT COUNT(*) as completed_appointments 
FROM appointment 
WHERE patient_id = 1 
AND status = 'COMPLETED';

-- Count cancelled appointments
SELECT COUNT(*) as cancelled_appointments 
FROM appointment 
WHERE patient_id = 1 
AND status = 'CANCELLED';

-- Get upcoming appointments with doctor details (for dashboard)
SELECT 
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    d.id as doctor_id,
    d.name as doctor_name,
    d.specialization,
    d.phone as doctor_phone,
    d.email as doctor_email
FROM appointment a
JOIN doctor d ON a.doctor_id = d.id
WHERE a.patient_id = 1 
AND a.appointment_date_time > NOW() 
AND a.status != 'CANCELLED'
ORDER BY a.appointment_date_time ASC
LIMIT 5;

-- Count pending bills for a patient
SELECT COUNT(*) as pending_bills 
FROM billing 
WHERE patient_id = 1 
AND status = 'PENDING';

-- Count paid bills
SELECT COUNT(*) as paid_bills 
FROM billing 
WHERE patient_id = 1 
AND status = 'PAID';

-- Get total amount spent by patient
SELECT SUM(net_amount) as total_spent 
FROM billing 
WHERE patient_id = 1 
AND status = 'PAID';

-- Get pending bills with details (for dashboard)
SELECT 
    b.id,
    b.bill_number,
    b.bill_date,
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
-- ADMIN - ADD PATIENT QUERIES
-- ============================================================================

-- Add new patient
INSERT INTO patient (
    patient_id, 
    name, 
    email, 
    phone, 
    address, 
    date_of_birth, 
    gender, 
    blood_group, 
    password, 
    created_at
) VALUES (
    'PAT011',
    'New Patient Name',
    'new.patient@email.com',
    '+1-555-1111',
    '123 New Street, City, State 12345',
    '1990-01-01',
    'Male',
    'O+',
    'patient123',
    NOW()
);

-- Get the last inserted patient ID
SELECT LAST_INSERT_ID();

-- Check if patient_id already exists
SELECT COUNT(*) FROM patient WHERE patient_id = 'PAT011';

-- Check if email already exists
SELECT COUNT(*) FROM patient WHERE email = 'new.patient@email.com';


-- Search patients by name
SELECT * FROM patient WHERE name LIKE '%Alice%';

-- Search patients by patient_id
SELECT * FROM patient WHERE patient_id LIKE '%PAT%';

-- Search patients by email
SELECT * FROM patient WHERE email LIKE '%@email.com%';

-- Search patients by phone
SELECT * FROM patient WHERE phone LIKE '%555%';

-- Search patients by blood group
SELECT * FROM patient WHERE blood_group = 'A+';

-- Search patients by gender
SELECT * FROM patient WHERE gender = 'Female';

-- Get patient count
SELECT COUNT(*) as total_patients FROM patient WHERE deleted_at IS NULL;

-- Get recent patients (last 30 days)
SELECT * FROM patient 
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)
ORDER BY created_at DESC;
-- ============================================================================
-- ADMIN - EDIT PATIENT QUERIES
-- ============================================================================

-- Update patient basic information
UPDATE patient 
SET 
    name = 'Updated Patient Name',
    email = 'updated.email@email.com',
    phone = '+1-555-999-8888',
    address = '456 Updated Address, City, State 12345'
WHERE id = 1;

-- Update patient with all fields
UPDATE patient 
SET 
    name = 'Complete Update Name',
    email = 'complete.update@email.com',
    phone = '+1-555-777-6666',
    address = '789 Complete Address, City, State 12345',
    date_of_birth = '1985-05-20',
    gender = 'Female',
    blood_group = 'B+'
WHERE id = 2;

-- Update patient password (admin reset)
UPDATE patient 
SET password = 'newresetpassword123' 
WHERE id = 3;

-- Get patient data for edit form
SELECT 
    id,
    patient_id,
    name,
    email,
    phone,
    address,
    DATE_FORMAT(date_of_birth, '%Y-%m-%d') as date_of_birth,
    gender,
    blood_group
FROM patient 
WHERE id = 1;
-- ============================================================================
-- ADMIN - DELETE PATIENT QUERIES
-- ============================================================================

-- Check patient dependencies before deletion
SELECT 
    (SELECT COUNT(*) FROM appointment WHERE patient_id = 1) as appointments,
    (SELECT COUNT(*) FROM treatment WHERE patient_id = 1) as treatments,
    (SELECT COUNT(*) FROM billing WHERE patient_id = 1) as bills,
    (SELECT COUNT(*) FROM patient_history WHERE patient_id = 1) as history_records;

-- Hard delete patient (cascade will handle related records)
DELETE FROM patient WHERE id = 99;

-- Soft delete patient (mark as deleted)
UPDATE patient 
SET 
    deleted_at = NOW(),
    email = CONCAT(email, '_deleted_', UNIX_TIMESTAMP()),
    patient_id = CONCAT(patient_id, '_DELETED')
WHERE id = 99;

-- Get only active patients (not deleted)
SELECT * FROM patient WHERE deleted_at IS NULL;

-- Restore soft-deleted patient
UPDATE patient 
SET 
    deleted_at = NULL,
    email = REPLACE(email, CONCAT('_deleted_', SUBSTRING_INDEX(email, '_deleted_', -1)), ''),
    patient_id = REPLACE(patient_id, '_DELETED', '')
WHERE id = 99;

-- Permanently delete soft-deleted patients older than 90 days
DELETE FROM patient 
WHERE deleted_at IS NOT NULL 
AND deleted_at < DATE_SUB(NOW(), INTERVAL 90 DAY);
