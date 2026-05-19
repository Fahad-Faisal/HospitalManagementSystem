-- ============================================================================
-- APPOINTMENT TABLE DDL
-- ============================================================================
CREATE TABLE appointment (
id                      BIGINT PRIMARY KEY AUTO_INCREMENT,
patient_id              BIGINT NOT NULL,
doctor_id               BIGINT NOT NULL,
appointment_date_time   DATETIME NOT NULL,
reason                  TEXT,
status                  VARCHAR(20) DEFAULT 'SCHEDULED',
created_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE CASCADE,
FOREIGN KEY (doctor_id) REFERENCES doctor(id) ON DELETE CASCADE
);

-- ============================================================================
-- SAMPLE APPOINTMENT DATA
-- ============================================================================
INSERT INTO appointment (patient_id, doctor_id, appointment_date_time, reason, status) VALUES
-- Past appointments (COMPLETED)
(1, 1, DATE_SUB(NOW(), INTERVAL 30 DAY), 'Chest pain and shortness of breath', 'COMPLETED'),
(2, 2, DATE_SUB(NOW(), INTERVAL 25 DAY), 'Severe headaches and migraines', 'COMPLETED'),
(3, 3, DATE_SUB(NOW(), INTERVAL 20 DAY), 'Fever and cough in child', 'COMPLETED'),
(4, 4, DATE_SUB(NOW(), INTERVAL 18 DAY), 'Knee pain after sports injury', 'COMPLETED'),
(5, 5, DATE_SUB(NOW(), INTERVAL 15 DAY), 'Skin rash and itching', 'COMPLETED'),
(6, 6, DATE_SUB(NOW(), INTERVAL 12 DAY), 'Annual gynecological checkup', 'COMPLETED'),
(7, 7, DATE_SUB(NOW(), INTERVAL 10 DAY), 'Anxiety and depression', 'COMPLETED'),
(8, 8, DATE_SUB(NOW(), INTERVAL 8 DAY), 'Vision problems and eye strain', 'COMPLETED'),

-- Today's appointments (SCHEDULED)
(1, 1, DATE_ADD(CURDATE(), INTERVAL 9 HOUR), 'Follow-up for heart condition', 'SCHEDULED'),
(2, 2, DATE_ADD(CURDATE(), INTERVAL 10 HOUR), 'Neurological evaluation', 'SCHEDULED'),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 11 HOUR), 'Child vaccination', 'SCHEDULED'),
(4, 4, DATE_ADD(CURDATE(), INTERVAL 14 HOUR), 'Back pain consultation', 'SCHEDULED'),
(5, 5, DATE_ADD(CURDATE(), INTERVAL 15 HOUR), 'Acne treatment follow-up', 'SCHEDULED'),

-- Future appointments (SCHEDULED)
(6, 6, DATE_ADD(CURDATE(), INTERVAL 3 DAY) + INTERVAL 10 HOUR, 'Pregnancy consultation', 'SCHEDULED'),
(7, 7, DATE_ADD(CURDATE(), INTERVAL 4 DAY) + INTERVAL 11 HOUR, 'Therapy session', 'SCHEDULED'),
(8, 8, DATE_ADD(CURDATE(), INTERVAL 5 DAY) + INTERVAL 14 HOUR, 'Cataract evaluation', 'SCHEDULED'),
(9, 1, DATE_ADD(CURDATE(), INTERVAL 6 DAY) + INTERVAL 9 HOUR, 'Heart checkup', 'SCHEDULED'),
(10, 2, DATE_ADD(CURDATE(), INTERVAL 7 DAY) + INTERVAL 10 HOUR, 'Migraine treatment', 'SCHEDULED'),

-- Cancelled appointments
(1, 3, DATE_SUB(NOW(), INTERVAL 5 DAY), 'Child fever', 'CANCELLED'),
(2, 4, DATE_SUB(NOW(), INTERVAL 3 DAY), 'Sports injury', 'CANCELLED');


-- ============================================================================
-- PATIENT DASHBOARD - APPOINTMENT QUERIES
-- ============================================================================

-- Get upcoming appointments for patient (for dashboard)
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

-- Count total appointments for patient
SELECT COUNT(*) as total_appointments FROM appointment WHERE patient_id = 1;

-- Count upcoming appointments for patient
SELECT COUNT(*) as upcoming_appointments
FROM appointment
WHERE patient_id = 1
  AND appointment_date_time > NOW()
  AND status != 'CANCELLED';

-- Count completed appointments for patient
SELECT COUNT(*) as completed_appointments
FROM appointment
WHERE patient_id = 1
  AND status = 'COMPLETED';

-- Count cancelled appointments for patient
SELECT COUNT(*) as cancelled_appointments
FROM appointment
WHERE patient_id = 1
  AND status = 'CANCELLED';

-- ============================================================================
-- PATIENT VIEW ALL APPOINTMENTS
-- ============================================================================

-- Get all appointments for a patient
SELECT
    a.id,
    a.appointment_date_time,
    DATE_FORMAT(a.appointment_date_time, '%d/%m/%Y %h:%i %p') as formatted_datetime,
    a.reason,
    a.status,
    a.created_at as booking_date,
    d.id as doctor_id,
    d.name as doctor_name,
    d.specialization,
    d.qualification,
    d.experience,
    d.phone as doctor_phone,
    d.email as doctor_email
FROM appointment a
         JOIN doctor d ON a.doctor_id = d.id
WHERE a.patient_id = 1
ORDER BY a.appointment_date_time DESC;

-- Get appointment by ID with full details
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    a.created_at,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    d.name as doctor_name,
    d.specialization,
    d.phone as doctor_phone
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE a.id = 5 AND a.patient_id = 1;

-- ============================================================================
-- PATIENT BOOK APPOINTMENT QUERIES
-- ============================================================================

-- Insert new appointment (booking)
INSERT INTO appointment (patient_id, doctor_id, appointment_date_time, reason, status)
VALUES (1, 2, '2024-12-25 10:30:00', 'Regular checkup and consultation', 'SCHEDULED');

-- Get the last inserted appointment ID
SELECT LAST_INSERT_ID();

-- Check for duplicate appointment (prevent double booking)
SELECT COUNT(*) as duplicate_count
FROM appointment
WHERE patient_id = 1
  AND doctor_id = 2
  AND DATE(appointment_date_time) = '2024-12-25'
  AND status != 'CANCELLED';

-- Check if time slot is already booked for doctor
SELECT COUNT(*) as slot_taken
FROM appointment
WHERE doctor_id = 2
  AND appointment_date_time = '2024-12-25 10:30:00'
  AND status != 'CANCELLED';

-- Get available time slots for a doctor on a specific date
SELECT TIME_FORMAT(appointment_date_time, '%H:%i') as booked_slots
FROM appointment
WHERE doctor_id = 2
  AND DATE(appointment_date_time) = '2024-12-25'
  AND status != 'CANCELLED';

-- ============================================================================
-- PATIENT CANCEL APPOINTMENT QUERIES
-- ============================================================================

-- Cancel appointment (update status)
UPDATE appointment
SET status = 'CANCELLED'
WHERE id = 5 AND patient_id = 1;

-- Check if appointment can be cancelled (status check)
SELECT status, appointment_date_time
FROM appointment
WHERE id = 5 AND patient_id = 1;

-- Verify appointment belongs to patient
SELECT COUNT(*) FROM appointment WHERE id = 5 AND patient_id = 1;

-- ============================================================================
-- PATIENT RESCHEDULE APPOINTMENT QUERIES
-- ============================================================================

-- Get appointment details for reschedule form
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    a.doctor_id,
    d.name as doctor_name,
    d.specialization
FROM appointment a
         JOIN doctor d ON a.doctor_id = d.id
WHERE a.id = 5 AND a.patient_id = 1;

-- Update appointment with new date/time and doctor
UPDATE appointment
SET
    doctor_id = 3,
    appointment_date_time = '2024-12-28 14:00:00',
    status = 'SCHEDULED'
WHERE id = 5 AND patient_id = 1;

-- Check if new time slot is available (before reschedule)
SELECT COUNT(*) as slot_taken
FROM appointment
WHERE doctor_id = 3
  AND appointment_date_time = '2024-12-28 14:00:00'
  AND status != 'CANCELLED'
AND id != 5;



-- ============================================================================
-- DOCTOR DASHBOARD - APPOINTMENT QUERIES
-- ============================================================================

-- Get today's appointments for doctor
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

-- Count today's appointments for doctor
SELECT COUNT(*) as today_appointments
FROM appointment
WHERE doctor_id = 1
  AND DATE(appointment_date_time) = CURDATE()
  AND status != 'CANCELLED';

-- Count total appointments by status for doctor
SELECT
    COUNT(CASE WHEN status = 'SCHEDULED' THEN 1 END) as scheduled,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed,
    COUNT(CASE WHEN status = 'CANCELLED' THEN 1 END) as cancelled
FROM appointment
WHERE doctor_id = 1;

-- Count total appointments for doctor
SELECT COUNT(*) as total_appointments FROM appointment WHERE doctor_id = 1;

-- Count unique patients for doctor
SELECT COUNT(DISTINCT patient_id) as total_patients FROM appointment WHERE doctor_id = 1;



-- ============================================================================
-- DOCTOR VIEW ALL APPOINTMENTS
-- ============================================================================

-- Get all appointments for a doctor with patient details
SELECT
    a.id,
    a.appointment_date_time,
    DATE_FORMAT(a.appointment_date_time, '%d/%m/%Y %h:%i %p') as formatted_datetime,
    a.reason,
    a.status,
    a.created_at as booking_date,
    p.id as patient_id,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    p.email as patient_email,
    p.date_of_birth,
    TIMESTAMPDIFF(YEAR, p.date_of_birth, CURDATE()) as patient_age,
    p.gender,
    p.blood_group,
    p.address as patient_address
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
ORDER BY a.appointment_date_time DESC;

-- Get filtered appointments by status
SELECT
    a.*,
    p.name as patient_name,
    p.patient_id,
    p.phone
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
  AND a.status = 'SCHEDULED'
ORDER BY a.appointment_date_time ASC;

-- Get filtered appointments by patient name
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    p.patient_id,
    p.phone
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
  AND p.name LIKE '%John%'
ORDER BY a.appointment_date_time ASC;

-- Get filtered appointments by date range
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    p.patient_id,
    p.phone
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
  AND a.appointment_date_time BETWEEN '2024-12-01 00:00:00' AND '2024-12-31 23:59:59'
ORDER BY a.appointment_date_time ASC;

-- Get appointment by ID for doctor
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    p.patient_id,
    p.phone,
    p.email
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.id = 5 AND a.doctor_id = 1;

-- ============================================================================
-- DOCTOR APPOINTMENT MANAGEMENT (UPDATE)
-- ============================================================================

-- Mark appointment as COMPLETED
UPDATE appointment
SET status = 'COMPLETED'
WHERE id = 5 AND doctor_id = 1;

-- Cancel appointment (doctor)
UPDATE appointment
SET status = 'CANCELLED'
WHERE id = 5 AND doctor_id = 1;

-- Edit appointment date and time
UPDATE appointment
SET appointment_date_time = '2024-12-28 14:00:00'
WHERE id = 5 AND doctor_id = 1;

-- Edit appointment reason
UPDATE appointment
SET reason = 'Updated reason for visit'
WHERE id = 5 AND doctor_id = 1;

-- Edit multiple appointment fields
UPDATE appointment
SET
    appointment_date_time = '2024-12-30 11:00:00',
    reason = 'Follow-up consultation after test results'
WHERE id = 5 AND doctor_id = 1;

-- ============================================================================
-- DOCTOR FILTER APPOINTMENTS (AJAX Queries)
-- ============================================================================

-- Filter by status and patient name
SELECT
    a.id,
    a.appointment_date_time,
    DATE_FORMAT(a.appointment_date_time, '%Y-%m-%d %H:%i') as date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    p.email as patient_email
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
  AND a.status = 'SCHEDULED'
  AND p.name LIKE '%Alice%'
ORDER BY a.appointment_date_time ASC;

-- Filter by date range
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    p.patient_id
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
  AND a.appointment_date_time BETWEEN '2024-12-01 00:00:00' AND '2024-12-31 23:59:59'
ORDER BY a.appointment_date_time ASC;

-- Combined filter (status, patient name, date range)
SELECT
    a.id,
    a.appointment_date_time,
    DATE_FORMAT(a.appointment_date_time, '%Y-%m-%d %H:%i') as date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    p.email as patient_email
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
WHERE a.doctor_id = 1
  AND (a.status = 'SCHEDULED' OR 'all' = 'all')
  AND (p.name LIKE '%Alice%' OR '' = '')
  AND (a.appointment_date_time >= '2024-12-01' OR '' = '')
  AND (a.appointment_date_time <= '2024-12-31' OR '' = '')
ORDER BY a.appointment_date_time ASC;


-- ============================================================================
-- ADMIN VIEW ALL APPOINTMENTS
-- ============================================================================

-- Get all appointments with patient and doctor details
SELECT
    a.id,
    a.appointment_date_time,
    DATE_FORMAT(a.appointment_date_time, '%d/%m/%Y %h:%i %p') as formatted_datetime,
    a.reason,
    a.status,
    a.created_at as booking_date,
    p.id as patient_id,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    p.email as patient_email,
    d.id as doctor_id,
    d.name as doctor_name,
    d.specialization,
    d.phone as doctor_phone,
    t.id as treatment_id,
    t.diagnosis
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
         LEFT JOIN treatment t ON a.id = t.appointment_id
ORDER BY a.appointment_date_time DESC;

-- Get appointment by ID for admin
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    p.patient_id,
    d.name as doctor_name,
    d.specialization
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE a.id = 5;

-- Get appointments by date range (admin)
SELECT
    a.*,
    p.name as patient_name,
    d.name as doctor_name
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE a.appointment_date_time BETWEEN '2024-12-01 00:00:00' AND '2024-12-31 23:59:59'
ORDER BY a.appointment_date_time;

-- Get appointments by status (admin)
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    d.name as doctor_name
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE a.status = 'SCHEDULED'
ORDER BY a.appointment_date_time ASC;

-- Get appointment statistics by hour (admin analytics)
SELECT
    HOUR(appointment_date_time) as hour_of_day,
    COUNT(*) as total_appointments,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed,
    COUNT(CASE WHEN status = 'CANCELLED' THEN 1 END) as cancelled
FROM appointment
GROUP BY HOUR(appointment_date_time)
ORDER BY hour_of_day;

-- Get appointment statistics by day of week
SELECT
    DAYNAME(appointment_date_time) as day_of_week,
    COUNT(*) as total_appointments,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM appointment), 2) as percentage
FROM appointment
GROUP BY DAYNAME(appointment_date_time)
ORDER BY FIELD(day_of_week, 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday');
-- ============================================================================
-- ADMIN APPOINTMENT MANAGEMENT (UPDATE/DELETE)
-- ============================================================================

-- Cancel appointment (admin)
UPDATE appointment
SET status = 'CANCELLED',
    notes = CONCAT(COALESCE(notes, ''), ' | Cancelled by admin on ', NOW())
WHERE id = 5;

-- Delete appointment (admin)
DELETE FROM appointment WHERE id = 99;

-- Update appointment (admin)
UPDATE appointment
SET
    appointment_date_time = '2024-12-30 15:00:00',
    reason = 'Updated by admin',
    status = 'SCHEDULED'
WHERE id = 5;

-- Update appointment status only
UPDATE appointment SET status = 'COMPLETED' WHERE id = 5;

-- ============================================================================
-- ADMIN DASHBOARD APPOINTMENT STATISTICS
-- ============================================================================

-- Get total appointments count
SELECT COUNT(*) as total_appointments FROM appointment;

-- Get appointments by status distribution
SELECT
    status,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM appointment), 2) as percentage
FROM appointment
GROUP BY status;

-- Get recent appointments (for dashboard)
SELECT
    a.id,
    a.appointment_date_time,
    DATE_FORMAT(a.appointment_date_time, '%d/%m/%Y %h:%i %p') as formatted_datetime,
    p.name as patient_name,
    d.name as doctor_name,
    a.status
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
ORDER BY a.appointment_date_time DESC
    LIMIT 10;

-- Get monthly appointment trend
SELECT
    DATE_FORMAT(appointment_date_time, '%Y-%m') as month,
    COUNT(*) as total_appointments,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed,
    COUNT(CASE WHEN status = 'CANCELLED' THEN 1 END) as cancelled
FROM appointment
WHERE appointment_date_time >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
GROUP BY DATE_FORMAT(appointment_date_time, '%Y-%m')
ORDER BY month DESC;

-- ============================================================================
-- ADMIN APPOINTMENT FILTERING
-- ============================================================================

-- Filter by patient name
SELECT
    a.id,
    a.appointment_date_time,
    a.status,
    p.name as patient_name,
    d.name as doctor_name
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE p.name LIKE '%Alice%'
ORDER BY a.appointment_date_time DESC;

-- Filter by doctor name
SELECT
    a.id,
    a.appointment_date_time,
    a.status,
    p.name as patient_name,
    d.name as doctor_name
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE d.name LIKE '%Smith%'
ORDER BY a.appointment_date_time DESC;

-- Filter by date
SELECT
    a.id,
    a.appointment_date_time,
    a.status,
    p.name as patient_name,
    d.name as doctor_name
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE DATE(a.appointment_date_time) = '2024-12-25'
ORDER BY a.appointment_date_time;

-- Combined filter (status + patient + date range)
SELECT
    a.id,
    a.appointment_date_time,
    a.reason,
    a.status,
    p.name as patient_name,
    d.name as doctor_name
FROM appointment a
         JOIN patient p ON a.patient_id = p.id
         JOIN doctor d ON a.doctor_id = d.id
WHERE a.status = 'SCHEDULED'
  AND p.name LIKE '%A%'
  AND a.appointment_date_time BETWEEN '2024-12-01' AND '2024-12-31'
ORDER BY a.appointment_date_time;