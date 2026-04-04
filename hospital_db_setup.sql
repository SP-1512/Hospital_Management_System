-- ════════════════════════════════════════════════════════════
--  HMS — Hospital Management System: MySQL Database Setup
--  Run this script ONCE in MySQL before launching the app.
--
--  How to run:
--    mysql -u root -p < hospital_db_setup.sql
--  OR paste into MySQL Workbench / DBeaver and execute.
-- ════════════════════════════════════════════════════════════

-- Step 1: Create and select the database
CREATE DATABASE IF NOT EXISTS hospital_db;
USE hospital_db;

-- ── Table: patients ──────────────────────────────────────────
-- Stores all patient records.
-- bed_no = -1 means no bed assigned yet.
CREATE TABLE IF NOT EXISTS patients (
    id       INT          PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    age      INT          NOT NULL,
    disease  VARCHAR(150) NOT NULL,
    admitted BOOLEAN      DEFAULT FALSE,
    bed_no   INT          DEFAULT -1
);

-- ── Table: medicines ─────────────────────────────────────────
-- Stores all medicine/pharmacy records.
CREATE TABLE IF NOT EXISTS medicines (
    id       INT          PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    qty      INT          NOT NULL,
    exp_date DATE         NOT NULL
);

-- ── Table: beds ──────────────────────────────────────────────
-- Stores occupancy status for all 20 hospital beds.
-- is_occupied = TRUE means a patient is using that bed.
CREATE TABLE IF NOT EXISTS beds (
    bed_no      INT     PRIMARY KEY,
    is_occupied BOOLEAN DEFAULT FALSE
);

-- ── Pre-insert 20 beds (run only once) ───────────────────────
INSERT IGNORE INTO beds (bed_no, is_occupied) VALUES
(1, FALSE),(2, FALSE),(3, FALSE),(4, FALSE),(5, FALSE),
(6, FALSE),(7, FALSE),(8, FALSE),(9, FALSE),(10, FALSE),
(11, FALSE),(12, FALSE),(13, FALSE),(14, FALSE),(15, FALSE),
(16, FALSE),(17, FALSE),(18, FALSE),(19, FALSE),(20, FALSE);

-- ── Verify setup ─────────────────────────────────────────────
SELECT 'patients' AS table_name, COUNT(*) AS `rows` FROM patients
UNION ALL
SELECT 'medicines', COUNT(*) FROM medicines
UNION ALL
SELECT 'beds', COUNT(*) FROM beds;


-- Expected output:
--   patients  | 0
--   medicines | 0
--   beds      | 20
