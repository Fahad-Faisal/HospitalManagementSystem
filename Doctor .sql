-- ============================================================================
-- DOCTOR TABLE DDL
-- ============================================================================
CREATE TABLE doctor (
                        id              BIGINT PRIMARY KEY AUTO_INCREMENT,
                        doctor_id       VARCHAR(50) NOT NULL UNIQUE,
                        name            VARCHAR(100) NOT NULL,
                        email           VARCHAR(100) NOT NULL UNIQUE,
                        phone           VARCHAR(20) NOT NULL,
                        specialization  VARCHAR(100),
                        qualification   VARCHAR(200),
                        experience      INT,
                        password        VARCHAR(100) NOT NULL,
                        created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        deleted_at      TIMESTAMP NULL
);

-- ============================================================================
-- DOCTOR_AVAILABILITY TABLE DDL
-- ============================================================================
CREATE TABLE doctor_availability (
                                     id              BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     doctor_id       BIGINT NOT NULL,
                                     day_of_week     VARCHAR(20),
                                     start_time      DATETIME,
                                     end_time        DATETIME,
                                     is_available    BOOLEAN DEFAULT TRUE,
                                     FOREIGN KEY (doctor_id) REFERENCES doctor(id) ON DELETE CASCADE
);

-- ============================================================================
-- SAMPLE DOCTOR DATA
-- ============================================================================
INSERT INTO doctor (doctor_id, name, email, phone, specialization, qualification, experience, password) VALUES
('DOC001', 'Dr. John Smith', 'john.smith@cityhospital.com', '+1-555-0101', 'Cardiologist', 'MD, FACC', 15, 'doctor123'),
('DOC002', 'Dr. Sarah Johnson', 'sarah.johnson@cityhospital.com', '+1-555-0102', 'Neurologist', 'MD, PhD', 12, 'doctor123'),
('DOC003', 'Dr. Michael Brown', 'michael.brown@cityhospital.com', '+1-555-0103', 'Pediatrician', 'MD, FAAP', 10, 'doctor123'),
('DOC004', 'Dr. Emily Davis', 'emily.davis@cityhospital.com', '+1-555-0104', 'Orthopedic', 'MD, FACS', 8, 'doctor123'),
('DOC005', 'Dr. James Wilson', 'james.wilson@cityhospital.com', '+1-555-0105', 'Dermatologist', 'MD, FAAD', 7, 'doctor123');

-- ============================================================================
-- SAMPLE DOCTOR AVAILABILITY DATA
-- ============================================================================
INSERT INTO doctor_availability (doctor_id, start_time, end_time, day_of_week, is_available) VALUES
-- Dr. John Smith (Cardiologist) - Doctor ID 1
(1, '2024-12-16 09:00:00', '2024-12-16 17:00:00', 'MONDAY', TRUE),
(1, '2024-12-17 09:00:00', '2024-12-17 17:00:00', 'TUESDAY', TRUE),
(1, '2024-12-18 09:00:00', '2024-12-18 13:00:00', 'WEDNESDAY', TRUE),
(1, '2024-12-19 09:00:00', '2024-12-19 17:00:00', 'THURSDAY', TRUE),
-- Dr. Sarah Johnson (Neurologist) - Doctor ID 2
(2, '2024-12-16 10:00:00', '2024-12-16 18:00:00', 'MONDAY', TRUE),
(2, '2024-12-17 10:00:00', '2024-12-17 18:00:00', 'TUESDAY', TRUE),
(2, '2024-12-19 10:00:00', '2024-12-19 16:00:00', 'THURSDAY', TRUE),
(2, '2024-12-20 10:00:00', '2024-12-20 18:00:00', 'FRIDAY', TRUE);




-- ============================================================================
-- DOCTOR DASHBOARD QUERIES
-- ============================================================================

-- Get doctor details by ID
SELECT * FROM doctor WHERE id = 1;

-- Get doctor by doctor_id (for login)
SELECT * FROM doctor WHERE doctor_id = 'DOC001';

-- Get doctor by email
SELECT * FROM doctor WHERE email = 'john.smith@cityhospital.com';

-- Count total appointments for a doctor
SELECT COUNT(*) as total_appointments FROM appointment WHERE doctor_id = 1;

-- Count appointments by status for a doctor
SELECT
    COUNT(CASE WHEN status = 'SCHEDULED' THEN 1 END) as scheduled,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed,
    COUNT(CASE WHEN status = 'CANCELLED' THEN 1 END) as cancelled
FROM appointment
WHERE doctor_id = 1;

-- Count today's appointments for a doctor
SELECT COUNT(*) as today_appointments
FROM appointment
WHERE doctor_id = 1
  AND DATE(appointment_date_time) = CURDATE()
  AND status != 'CANCELLED';

-- Get today's appointments with patient details (for dashboard)
SELECT
    a.id,
    a.appointment_date_time,
    TIME_FORMAT(a.appointment_date_time, '%h:%i %p') as appointment_time,
    a.reason,
    a.status,
    p.id as patient_id,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    p.email as patient_email,
    p.date_of_birth,
    TIMESTAMPDIFF(YEAR, p.date_of_birth, CURDATE()) as patient_age,
    p.gender,
    p.blood_group
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
  AND DATE(a.appointment_date_time) = CURDATE()
  AND a.status != 'CANCELLED'
ORDER BY a.appointment_date_time ASC;

-- Get total unique patients for a doctor
SELECT COUNT(DISTINCT patient_id) as total_patients
FROM appointment
WHERE doctor_id = 1;



-- ============================================================================
-- DOCTOR PROFILE QUERIES (INSERT, UPDATE, DELETE)
-- ============================================================================

-- INSERT - Add new doctor profile (Admin only)
INSERT INTO doctor (
    doctor_id,
    name,
    email,
    phone,
    specialization,
    qualification,
    experience,
    password,
    created_at
) VALUES (
             'DOC006',
             'Dr. New Doctor',
             'new.doctor@cityhospital.com',
             '+1-555-0110',
             'Cardiologist',
             'MD, FACC',
             10,
             'doctor123',
             NOW()
         );

-- UPDATE - Update doctor profile (Doctor self update)
UPDATE doctor
SET
    name = 'Dr. Johnathan Smith',
    email = 'johnathan.smith@cityhospital.com',
    phone = '+1-555-999-8888',
    specialization = 'Senior Cardiologist',
    qualification = 'MD, FACC, FSCAI',
    experience = 16
WHERE id = 1;

-- UPDATE - Change doctor password
UPDATE doctor
SET password = 'newdoctorpassword123'
WHERE id = 1 AND password = 'doctor123';

-- UPDATE - Admin updating doctor profile
UPDATE doctor
SET
    name = 'Dr. Updated Name',
    email = 'updated.email@hospital.com',
    phone = '+1-555-777-6666',
    specialization = 'Neurologist',
    qualification = 'MD, PhD, FAAN',
    experience = 15
WHERE id = 2;

-- SELECT - Get doctor profile for editing
SELECT
    id,
    doctor_id,
    name,
    email,
    phone,
    specialization,
    qualification,
    experience,
    DATE_FORMAT(created_at, '%Y-%m-%d') as joining_date
FROM doctor
WHERE id = 1;

-- SELECT - Validate doctor login
SELECT id, name, doctor_id, email, specialization, phone
FROM doctor
WHERE doctor_id = 'DOC001'
  AND password = 'doctor123';

-- DELETE - Soft delete doctor (Admin only)
UPDATE doctor
SET
    deleted_at = NOW(),
    email = CONCAT(email, '_deleted_', UNIX_TIMESTAMP()),
    doctor_id = CONCAT(doctor_id, '_DELETED')
WHERE id = 99;

-- DELETE - Hard delete doctor (Admin only - check dependencies first)
DELETE FROM doctor WHERE id = 99;



-- ============================================================================
-- DOCTOR AVAILABILITY QUERIES (INSERT, UPDATE, DELETE)
-- ============================================================================

-- INSERT - Add new availability slot
INSERT INTO doctor_availability (doctor_id, day_of_week, start_time, end_time, is_available)
VALUES (1, 'FRIDAY', '2024-12-20 09:00:00', '2024-12-20 17:00:00', TRUE);

-- INSERT - Add multiple availability slots at once
INSERT INTO doctor_availability (doctor_id, day_of_week, start_time, end_time, is_available) VALUES
 (1, 'MONDAY', '2024-12-23 09:00:00', '2024-12-23 17:00:00', TRUE),
    (1, 'TUESDAY', '2024-12-24 09:00:00', '2024-12-24 17:00:00', TRUE),
    (1, 'WEDNESDAY', '2024-12-25 09:00:00', '2024-12-25 13:00:00', TRUE);

-- DELETE - Remove availability slot
DELETE FROM doctor_availability WHERE id = 5 AND doctor_id = 1;

-- DELETE - Remove all availability slots for a doctor
DELETE FROM doctor_availability WHERE doctor_id = 1;

-- SELECT - Get weekly schedule summary
SELECT
    day_of_week,
    COUNT(*) as total_slots,
    SUM(TIMESTAMPDIFF(HOUR, start_time, end_time)) as total_hours
FROM doctor_availability
WHERE doctor_id = 1
  AND is_available = TRUE
GROUP BY day_of_week
ORDER BY FIELD(day_of_week, 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY');


-- ============================================================================
-- ADMIN - ADD DOCTOR QUERIES
-- ============================================================================

-- INSERT - Add new doctor
INSERT INTO doctor (
    doctor_id,
    name,
    email,
    phone,
    specialization,
    qualification,
    experience,
    password,
    created_at
) VALUES (
             'DOC009',
             'Dr. New Doctor Name',
             'new.doctor@hospital.com',
             '+1-555-2001',
             'Cardiologist',
             'MD, FACC',
             12,
             'doctor123',
             NOW()
         );

-- INSERT - Add multiple doctors at once
INSERT INTO doctor (doctor_id, name, email, phone, specialization, qualification, experience, password) VALUES
                                                                                                            ('DOC010', 'Dr. Alice Wonder', 'alice.wonder@hospital.com', '+1-555-2002', 'Neurologist', 'MD, PhD', 8, 'doctor123'),
                                                                                                            ('DOC011', 'Dr. Bob Builder', 'bob.builder@hospital.com', '+1-555-2003', 'Orthopedic', 'MD, FACS', 10, 'doctor123');

-- SELECT - Get the last inserted doctor ID
SELECT LAST_INSERT_ID();

-- SELECT - Check if doctor_id already exists
SELECT COUNT(*) FROM doctor WHERE doctor_id = 'DOC009';

-- SELECT - Check if email already exists
SELECT COUNT(*) FROM doctor WHERE email = 'new.doctor@hospital.com';



-- ============================================================================
-- ADMIN - EDIT DOCTOR QUERIES
-- ============================================================================

-- UPDATE - Update doctor basic information
UPDATE doctor
SET
    name = 'Dr. Updated Name',
    email = 'updated.email@hospital.com',
    phone = '+1-555-999-8888'
WHERE id = 1;

-- UPDATE - Update doctor with all fields
UPDATE doctor
SET
    name = 'Dr. Complete Update',
    email = 'complete.update@hospital.com',
    phone = '+1-555-777-6666',
    specialization = 'Senior Cardiologist',
    qualification = 'MD, FACC, FSCAI',
    experience = 18
WHERE id = 2;

-- UPDATE - Reset doctor password (admin)
UPDATE doctor
SET password = 'resetpassword123'
WHERE id = 3;

-- SELECT - Get doctor data for edit form
SELECT
    id,
    doctor_id,
    name,
    email,
    phone,
    specialization,
    qualification,
    experience
FROM doctor
WHERE id = 1;


-- ============================================================================
-- ADMIN - DELETE DOCTOR QUERIES
-- ============================================================================

-- SELECT - Check doctor dependencies before deletion
SELECT
    (SELECT COUNT(*) FROM appointment WHERE doctor_id = 1) as appointments,
    (SELECT COUNT(*) FROM treatment WHERE doctor_id = 1) as treatments,
    (SELECT COUNT(*) FROM prescription WHERE doctor_id = 1) as prescriptions,
    (SELECT COUNT(*) FROM doctor_availability WHERE doctor_id = 1) as availability_slots;

-- DELETE - Hard delete doctor (cascade will handle related records)
DELETE FROM doctor WHERE id = 99;

-- UPDATE - Soft delete doctor (mark as deleted)
UPDATE doctor
SET
    deleted_at = NOW(),
    email = CONCAT(email, '_deleted_', UNIX_TIMESTAMP()),
    doctor_id = CONCAT(doctor_id, '_DELETED')
WHERE id = 99;

-- SELECT - Get only active doctors (not deleted)
SELECT * FROM doctor WHERE deleted_at IS NULL;

-- UPDATE - Restore soft-deleted doctor
UPDATE doctor
SET
    deleted_at = NULL,
    email = REPLACE(email, CONCAT('_deleted_', SUBSTRING_INDEX(email, '_deleted_', -1)), ''),
    doctor_id = REPLACE(doctor_id, '_DELETED', '')
WHERE id = 99;

-- DELETE - Permanently delete soft-deleted doctors older than 90 days
DELETE FROM doctor
WHERE deleted_at IS NOT NULL
  AND deleted_at < DATE_SUB(NOW(), INTERVAL 90 DAY);