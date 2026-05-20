-- ============================================================================
-- ADMIN TABLE DDL
-- ============================================================================
CREATE TABLE admin (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    name        VARCHAR(100),
    email       VARCHAR(100),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- ============================================================================
-- TREATMENT TABLE DDL
-- ============================================================================
CREATE TABLE treatment (
                           id              BIGINT PRIMARY KEY AUTO_INCREMENT,
                           appointment_id  BIGINT UNIQUE,
                           doctor_id       BIGINT NOT NULL,
                           patient_id      BIGINT NOT NULL,
                           diagnosis       TEXT,
                           symptoms        TEXT,
                           treatment_plan  TEXT,
                           treatment_date  DATETIME,
                           notes           TEXT,
                           FOREIGN KEY (appointment_id) REFERENCES appointment(id) ON DELETE SET NULL,
                           FOREIGN KEY (doctor_id) REFERENCES doctor(id),
                           FOREIGN KEY (patient_id) REFERENCES patient(id)
);

-- ============================================================================
-- PRESCRIPTION TABLE DDL
-- ============================================================================
CREATE TABLE prescription (
                              id                      BIGINT PRIMARY KEY AUTO_INCREMENT,
                              treatment_id            BIGINT NOT NULL,
                              patient_id              BIGINT NOT NULL,
                              doctor_id               BIGINT NOT NULL,
                              medicine_name           VARCHAR(200) NOT NULL,
                              dosage                  VARCHAR(100),
                              frequency               VARCHAR(100),
                              duration                INT,
                              instructions            TEXT,
                              prescription_date       DATETIME,
                              prescription_number     VARCHAR(50) UNIQUE,
                              status                  VARCHAR(20) DEFAULT 'ACTIVE',
                              refill_count            INT DEFAULT 0,
                              additional_notes        TEXT,
                              dispensing_instructions TEXT,
                              FOREIGN KEY (treatment_id) REFERENCES treatment(id) ON DELETE CASCADE,
                              FOREIGN KEY (patient_id) REFERENCES patient(id),
                              FOREIGN KEY (doctor_id) REFERENCES doctor(id)
);
-- ============================================================================
-- SAMPLE ADMIN DATA
-- ============================================================================
INSERT INTO admin (username, password, name, email) VALUES
('admin', 'admin123', 'System Administrator', 'admin@cityhospital.com'),
('admin2', 'admin123', 'John Admin', 'john.admin@cityhospital.com'),
('superadmin', 'admin123', 'Super Admin', 'super.admin@cityhospital.com');

-- ============================================================================
-- SAMPLE TREATMENT DATA
-- ============================================================================
INSERT INTO treatment (appointment_id, doctor_id, patient_id, diagnosis, symptoms, treatment_plan, treatment_date, notes) VALUES
                                                                                                                              (1, 1, 1, 'Hypertension and Mild Angina', 'Chest pain, shortness of breath, high BP', 'Prescribed Lisinopril 10mg daily, regular exercise, low sodium diet', DATE_SUB(NOW(), INTERVAL 30 DAY), 'Patient responded well to medication'),
                                                                                                                              (2, 2, 2, 'Chronic Migraine', 'Severe headaches, sensitivity to light, nausea', 'Prescribed Sumatriptan for acute attacks, Propranolol for prevention', DATE_SUB(NOW(), INTERVAL 25 DAY), 'Recommended stress management'),
                                                                                                                              (3, 3, 3, 'Acute Bronchitis', 'Fever, persistent cough, chest congestion', 'Prescribed Amoxicillin 500mg three times daily for 7 days', DATE_SUB(NOW(), INTERVAL 20 DAY), 'Advise rest and fluids'),
                                                                                                                              (4, 4, 4, 'ACL Sprain', 'Knee swelling, pain on movement, difficulty walking', 'RICE therapy, prescribed Ibuprofen 400mg, physical therapy referral', DATE_SUB(NOW(), INTERVAL 18 DAY), 'Follow-up in 2 weeks'),
                                                                                                                              (5, 5, 5, 'Contact Dermatitis', 'Red rash, itching, skin inflammation', 'Prescribed topical corticosteroid, antihistamines', DATE_SUB(NOW(), INTERVAL 15 DAY), 'Avoid identified irritants'),
                                                                                                                              (6, 6, 6, 'Routine Gynecological Checkup', 'No symptoms, routine annual exam', 'All tests normal, advised regular checkups', DATE_SUB(NOW(), INTERVAL 12 DAY), 'Pap smear results normal'),
                                                                                                                              (7, 7, 7, 'Generalized Anxiety Disorder', 'Excessive worry, difficulty sleeping, restlessness', 'Prescribed Sertraline 50mg daily, CBT therapy recommended', DATE_SUB(NOW(), INTERVAL 10 DAY), 'Follow-up in 4 weeks'),
                                                                                                                              (8, 8, 8, 'Computer Vision Syndrome', 'Eye strain, dry eyes, blurred vision', 'Prescribed lubricating eye drops, 20-20-20 rule', DATE_SUB(NOW(), INTERVAL 8 DAY), 'Recommended blue light glasses');

-- Additional treatments without appointment association
(9, 1, 9, 'Seasonal Allergies', 'Sneezing, runny nose, itchy eyes', 'Prescribed antihistamines, nasal spray', DATE_SUB(NOW(), INTERVAL 5 DAY), NULL),
(10, 2, 10, 'Back Pain', 'Lower back pain, muscle stiffness', 'Prescribed muscle relaxants, physical therapy', DATE_SUB(NOW(), INTERVAL 3 DAY), 'Follow-up in 1 week');


-- ============================================================================
-- SAMPLE PRESCRIPTION DATA
-- ============================================================================
INSERT INTO prescription (treatment_id, patient_id, doctor_id, medicine_name, dosage, frequency, duration, instructions, prescription_date, prescription_number, status, refill_count, additional_notes, dispensing_instructions) VALUES
(1, 1, 1, 'Lisinopril', '10mg', 'Once daily', 30, 'Take in the morning with food', DATE_SUB(NOW(), INTERVAL 30 DAY), 'RX202412001-1', 'ACTIVE', 2, 'Monitor blood pressure regularly', 'Dispense 30 tablets'),
(1, 1, 1, 'Aspirin', '81mg', 'Once daily', 30, 'Take with food to prevent stomach upset', DATE_SUB(NOW(), INTERVAL 30 DAY), 'RX202412001-2', 'ACTIVE', 1, NULL, 'Dispense 30 tablets'),
(2, 2, 2, 'Sumatriptan', '50mg', 'As needed for migraine', 10, 'Take at first sign of migraine', DATE_SUB(NOW(), INTERVAL 25 DAY), 'RX202412002-1', 'ACTIVE', 1, 'Maximum 2 tablets per day', 'Dispense 10 tablets'),
(2, 2, 2, 'Propranolol', '40mg', 'Twice daily', 30, 'Take consistently for prevention', DATE_SUB(NOW(), INTERVAL 25 DAY), 'RX202412002-2', 'ACTIVE', 3, 'Do not stop abruptly', 'Dispense 60 tablets'),
(3, 3, 3, 'Amoxicillin', '500mg', 'Three times daily', 7, 'Complete full course even if feeling better', DATE_SUB(NOW(), INTERVAL 20 DAY), 'RX202412003-1', 'ACTIVE', 0, NULL, 'Dispense 21 capsules'),
(3, 3, 3, 'Acetaminophen', '500mg', 'As needed for fever', 5, 'Take every 6 hours for fever', DATE_SUB(NOW(), INTERVAL 20 DAY), 'RX202412003-2', 'ACTIVE', 0, NULL, 'Dispense 10 tablets'),
(4, 4, 4, 'Ibuprofen', '400mg', 'Three times daily', 10, 'Take with food, not on empty stomach', DATE_SUB(NOW(), INTERVAL 18 DAY), 'RX202412004-1', 'ACTIVE', 1, 'Avoid if allergic to NSAIDs', 'Dispense 30 tablets'),
(5, 5, 5, 'Hydrocortisone Cream', '1%', 'Apply twice daily', 14, 'Apply thin layer to affected area', DATE_SUB(NOW(), INTERVAL 15 DAY), 'RX202412005-1', 'ACTIVE', 1, 'For external use only', 'Dispense 1 tube'),
(5, 5, 5, 'Cetirizine', '10mg', 'Once daily', 10, 'Take at bedtime if drowsiness occurs', DATE_SUB(NOW(), INTERVAL 15 DAY), 'RX202412005-2', 'ACTIVE', 2, NULL, 'Dispense 10 tablets'),
(6, 6, 6, 'Prenatal Vitamins', '1 tablet', 'Once daily', 90, 'Take with food for better absorption', DATE_SUB(NOW(), INTERVAL 12 DAY), 'RX202412006-1', 'ACTIVE', 2, 'Contains folic acid and iron', 'Dispense 90 tablets'),
(7, 7, 7, 'Sertraline', '50mg', 'Once daily', 30, 'Take in the morning, may take 2-4 weeks for full effect', DATE_SUB(NOW(), INTERVAL 10 DAY), 'RX202412007-1', 'ACTIVE', 3, 'Monitor for side effects', 'Dispense 30 tablets'),
(7, 7, 7, 'Melatonin', '3mg', 'As needed for sleep', 30, 'Take 30 minutes before bedtime', DATE_SUB(NOW(), INTERVAL 10 DAY), 'RX202412007-2', 'ACTIVE', 1, NULL, 'Dispense 30 tablets'),
(8, 8, 8, 'Artificial Tears', '2 drops', 'As needed', 30, 'Use 1-2 drops per eye as needed for dryness', DATE_SUB(NOW(), INTERVAL 8 DAY), 'RX202412008-1', 'ACTIVE', 2, 'Preservative-free formula', 'Dispense 1 bottle');
-- ============================================================================
-- ADMIN LOGIN & AUTHENTICATION QUERIES
-- ============================================================================

-- Validate admin login (used in AuthController)
SELECT id, username, name, email 
FROM admin 
WHERE username = 'admin' 
AND password = 'admin123';

-- Get admin by username for session
SELECT id, username, name, email, created_at 
FROM admin 
WHERE username = 'admin';

-- Get admin by ID
SELECT id, username, name, email, created_at 
FROM admin 
WHERE id = 1;

-- Check if username exists (for validation)
SELECT COUNT(*) as user_exists 
FROM admin 
WHERE username = 'admin';

-- Update admin password
UPDATE admin 
SET password = 'newpassword123' 
WHERE id = 1 AND username = 'admin';

-- Update admin profile
UPDATE admin 
SET name = 'Updated Admin Name', email = 'updated.admin@cityhospital.com' 
WHERE id = 1;
-- ============================================================================
-- DOCTOR ADD TREATMENT QUERIES
-- ============================================================================

-- Insert new treatment (from appointment)
INSERT INTO treatment (
    appointment_id,
    doctor_id,
    patient_id,
    diagnosis,
    symptoms,
    treatment_plan,
    treatment_date,
    notes
) VALUES (
             5, 1, 1,
             'Acute Bronchitis',
             'Persistent cough, chest congestion, mild fever',
             'Prescribed antibiotics, rest, and increased fluid intake',
             NOW(),
             'Follow-up in 1 week'
         );

-- Insert new treatment (without appointment)
INSERT INTO treatment (
    doctor_id,
    patient_id,
    diagnosis,
    symptoms,
    treatment_plan,
    treatment_date,
    notes
) VALUES (
             1, 5,
             'Seasonal Allergies',
             'Sneezing, runny nose, itchy eyes',
             'Prescribed antihistamines, nasal spray',
             NOW(),
             'Avoid known allergens'
         );

-- Get the last inserted treatment ID
SELECT LAST_INSERT_ID() as treatment_id;

-- Update appointment status to COMPLETED after treatment
UPDATE appointment
SET status = 'COMPLETED'
WHERE id = 5;



-- ============================================================================
-- DOCTOR VIEW ALL TREATMENTS
-- ============================================================================

-- Get all treatments given by a doctor
SELECT
    t.id,
    t.diagnosis,
    t.symptoms,
    t.treatment_plan,
    t.treatment_date,
    DATE_FORMAT(t.treatment_date, '%d/%m/%Y') as formatted_date,
    t.notes,
    p.id as patient_id,
    p.name as patient_name,
    p.patient_id,
    p.phone as patient_phone,
    p.email as patient_email,
    p.date_of_birth,
    TIMESTAMPDIFF(YEAR, p.date_of_birth, CURDATE()) as patient_age,
    p.gender,
    p.blood_group,
    a.appointment_date_time
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
         LEFT JOIN appointment a ON t.appointment_id = a.id
WHERE t.doctor_id = 1
ORDER BY t.treatment_date DESC;

-- Get treatment by ID with full details
SELECT
    t.*,
    p.name as patient_name,
    p.patient_id,
    p.phone,
    p.email,
    p.address,
    p.date_of_birth,
    p.gender,
    p.blood_group,
    d.name as doctor_name,
    d.specialization,
    a.appointment_date_time,
    a.reason as appointment_reason
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
         JOIN doctor d ON t.doctor_id = d.id
         LEFT JOIN appointment a ON t.appointment_id = a.id
WHERE t.id = 3 AND t.doctor_id = 1;

-- Get treatments by date range
SELECT
    t.*,
    p.name as patient_name,
    p.patient_id
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
WHERE t.doctor_id = 1
  AND t.treatment_date BETWEEN '2024-12-01' AND '2024-12-31'
ORDER BY t.treatment_date DESC;

-- Get treatments by patient
SELECT
    t.id,
    t.diagnosis,
    t.treatment_date,
    t.treatment_plan,
    p.name as patient_name,
    p.patient_id
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
WHERE t.doctor_id = 1
  AND p.id = 5
ORDER BY t.treatment_date DESC;

-- Get treatments by diagnosis search
SELECT
    t.id,
    t.diagnosis,
    t.treatment_date,
    p.name as patient_name,
    p.patient_id
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
WHERE t.doctor_id = 1
  AND t.diagnosis LIKE '%Hypertension%'
ORDER BY t.treatment_date DESC;
-- ============================================================================
-- DOCTOR UPDATE/DELETE TREATMENT QUERIES
-- ============================================================================

-- Update treatment
UPDATE treatment
SET
    diagnosis = 'Updated Diagnosis',
    symptoms = 'Updated symptoms',
    treatment_plan = 'Updated treatment plan',
    notes = 'Updated notes'
WHERE id = 3 AND doctor_id = 1;

-- Update treatment plan only
UPDATE treatment
SET treatment_plan = 'New treatment plan with additional medications'
WHERE id = 3 AND doctor_id = 1;

-- Update notes
UPDATE treatment
SET notes = CONCAT(notes, ' | Follow-up scheduled for next month')
WHERE id = 3 AND doctor_id = 1;

-- Delete treatment (check prescriptions first)
SELECT COUNT(*) as prescription_count FROM prescription WHERE treatment_id = 3;

-- Delete prescriptions first
DELETE FROM prescription WHERE treatment_id = 3;

-- Then delete treatment
DELETE FROM treatment WHERE id = 3 AND doctor_id = 1;


-- ============================================================================
-- DOCTOR ADD PRESCRIPTION QUERIES
-- ============================================================================

-- Generate unique prescription number
SELECT CONCAT('RX', DATE_FORMAT(NOW(), '%Y%m%d'), LPAD(FLOOR(RAND() * 1000), 3, '0')) as prescription_number;

-- Insert new prescription
INSERT INTO prescription (
    treatment_id,
    patient_id,
    doctor_id,
    medicine_name,
    dosage,
    frequency,
    duration,
    instructions,
    prescription_date,
    prescription_number,
    status,
    refill_count,
    additional_notes,
    dispensing_instructions
) VALUES (
             3, 1, 1,
             'Amoxicillin',
             '500mg',
             'Three times daily',
             7,
             'Take after meals',
             NOW(),
             'RX20241225001',
             'ACTIVE',
             1,
             'Complete full course even if feeling better',
             'Dispense 21 capsules'
         );




-- ============================================================================
-- DOCTOR UPDATE/DELETE PRESCRIPTION QUERIES
-- ============================================================================

-- Update prescription
UPDATE prescription
SET
    medicine_name = 'Amoxicillin 500mg',
    dosage = '500mg',
    frequency = 'Twice daily',
    duration = 10,
    instructions = 'Take with food',
    additional_notes = 'Complete full course'
WHERE id = 8 AND doctor_id = 1;

-- Update prescription status
UPDATE prescription
SET status = 'EXPIRED'
WHERE prescription_date < DATE_SUB(NOW(), INTERVAL 30 DAY)
  AND status = 'ACTIVE';

-- Cancel prescription
UPDATE prescription
SET status = 'CANCELLED'
WHERE id = 8 AND doctor_id = 1;

-- Update refill count
UPDATE prescription
SET refill_count = refill_count - 1
WHERE id = 8 AND refill_count > 0;

-- Delete prescription
DELETE FROM prescription WHERE id = 8 AND doctor_id = 1;


-- ============================================================================
-- ADMIN VIEW ALL TREATMENTS
-- ============================================================================

-- Get all treatments with details
SELECT
    t.id,
    t.diagnosis,
    t.symptoms,
    t.treatment_plan,
    t.treatment_date,
    DATE_FORMAT(t.treatment_date, '%d/%m/%Y') as formatted_date,
    t.notes,
    p.id as patient_id,
    p.name as patient_name,
    p.patient_id,
    d.id as doctor_id,
    d.name as doctor_name,
    d.specialization,
    COUNT(pr.id) as prescription_count,
    GROUP_CONCAT(DISTINCT pr.medicine_name SEPARATOR ', ') as medicines
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
         JOIN doctor d ON t.doctor_id = d.id
         LEFT JOIN prescription pr ON t.id = pr.treatment_id
GROUP BY t.id
ORDER BY t.treatment_date DESC;

-- Get treatment by ID (admin)
SELECT
    t.*,
    p.name as patient_name,
    p.patient_id,
    d.name as doctor_name,
    d.specialization
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
         JOIN doctor d ON t.doctor_id = d.id
WHERE t.id = 3;

-- Get treatments by patient (admin)
SELECT
    t.id,
    t.diagnosis,
    t.treatment_date,
    d.name as doctor_name
FROM treatment t
         JOIN doctor d ON t.doctor_id = d.id
WHERE t.patient_id = 1
ORDER BY t.treatment_date DESC;

-- Get treatments by doctor (admin)
SELECT
    t.id,
    t.diagnosis,
    t.treatment_date,
    p.name as patient_name
FROM treatment t
         JOIN patient p ON t.patient_id = p.id
WHERE t.doctor_id = 1
ORDER BY t.treatment_date DESC;


-- ============================================================================
-- ADMIN DELETE TREATMENT/PRESCRIPTION QUERIES
-- ============================================================================

-- Get treatment details before deletion
SELECT
    t.id,
    t.diagnosis,
    COUNT(pr.id) as prescription_count
FROM treatment t
         LEFT JOIN prescription pr ON t.id = pr.treatment_id
WHERE t.id = 3
GROUP BY t.id;

-- Delete all prescriptions for a treatment
DELETE FROM prescription WHERE treatment_id = 3;

-- Delete treatment
DELETE FROM treatment WHERE id = 3;

-- Delete prescription only
DELETE FROM prescription WHERE id = 8;

\

