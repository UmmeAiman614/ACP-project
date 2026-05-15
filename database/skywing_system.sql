-- =============================================================
-- SkyWing Airline Reservation & Management System
-- Database: skywing_system
-- Compatible with: MySQL 5.7+ / MariaDB (XAMPP)
-- Import via phpMyAdmin or: mysql -u root < skywing_system.sql
-- =============================================================

CREATE DATABASE IF NOT EXISTS skywing_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE skywing_system;

-- =============================================================
-- TABLE: staff  (Module 1)
-- =============================================================
CREATE TABLE IF NOT EXISTS staff (
    staff_id    INT AUTO_INCREMENT PRIMARY KEY,
    staff_code  VARCHAR(20)  NOT NULL UNIQUE,
    first_name  VARCHAR(60)  NOT NULL,
    last_name   VARCHAR(60)  NOT NULL,
    cnic        VARCHAR(13)  NOT NULL UNIQUE,
    phone       VARCHAR(11)  NOT NULL,
    email       VARCHAR(120),
    role        VARCHAR(30)  NOT NULL DEFAULT 'GROUND_CREW',
    department  VARCHAR(80)  NOT NULL,
    salary      DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    password    VARCHAR(100) NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- TABLE: flights  (Module 1)
-- =============================================================
CREATE TABLE IF NOT EXISTS flights (
    flight_id        INT AUTO_INCREMENT PRIMARY KEY,
    flight_number    VARCHAR(20)  NOT NULL UNIQUE,
    origin           VARCHAR(80)  NOT NULL,
    destination      VARCHAR(80)  NOT NULL,
    departure_date   DATE         NOT NULL,
    departure_time   TIME         NOT NULL,
    arrival_time     TIME         NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    total_seats      INT          NOT NULL DEFAULT 150,
    available_seats  INT          NOT NULL DEFAULT 150,
    ticket_price     DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    aircraft_type    VARCHAR(60)  NOT NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- TABLE: passengers  (Module 2)
-- =============================================================
CREATE TABLE IF NOT EXISTS passengers (
    passenger_id    INT AUTO_INCREMENT PRIMARY KEY,
    passenger_code  VARCHAR(20)  NOT NULL UNIQUE,
    first_name      VARCHAR(60)  NOT NULL,
    last_name       VARCHAR(60)  NOT NULL,
    cnic            VARCHAR(13)  NOT NULL UNIQUE,
    phone           VARCHAR(11)  NOT NULL,
    email           VARCHAR(120),
    nationality     VARCHAR(60)  NOT NULL DEFAULT 'Pakistani',
    passport_number VARCHAR(20),
    date_of_birth   VARCHAR(15),
    gender          VARCHAR(10)  NOT NULL DEFAULT 'MALE',
    address         TEXT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- TABLE: bookings  (Module 2 — references flights + passengers)
-- =============================================================
CREATE TABLE IF NOT EXISTS bookings (
    booking_id        INT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(30)  NOT NULL UNIQUE,
    passenger_id      INT          NOT NULL,
    flight_id         INT          NOT NULL,
    seat_number       VARCHAR(5)   NOT NULL,
    seat_class        VARCHAR(15)  NOT NULL DEFAULT 'ECONOMY',
    booking_status    VARCHAR(20)  NOT NULL DEFAULT 'CONFIRMED',
    booking_date      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    base_fare         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    tax_amount        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    special_requests  TEXT,
    CONSTRAINT fk_booking_passenger FOREIGN KEY (passenger_id)
        REFERENCES passengers(passenger_id) ON DELETE CASCADE,
    CONSTRAINT fk_booking_flight    FOREIGN KEY (flight_id)
        REFERENCES flights(flight_id) ON DELETE CASCADE,
    CONSTRAINT uq_seat UNIQUE (flight_id, seat_number, booking_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- TABLE: baggage  (Module 3 — references bookings)
-- =============================================================
CREATE TABLE IF NOT EXISTS baggage (
    baggage_id    INT AUTO_INCREMENT PRIMARY KEY,
    baggage_tag   VARCHAR(20)  NOT NULL UNIQUE,
    booking_id    INT          NOT NULL,
    weight_kg     DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    baggage_type  VARCHAR(20)  NOT NULL DEFAULT 'CHECKED',
    status        VARCHAR(20)  NOT NULL DEFAULT 'CHECKED_IN',
    extra_charge  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    description   TEXT,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_baggage_booking FOREIGN KEY (booking_id)
        REFERENCES bookings(booking_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- TABLE: payments  (Module 3 — references bookings)
-- =============================================================
CREATE TABLE IF NOT EXISTS payments (
    payment_id      INT AUTO_INCREMENT PRIMARY KEY,
    transaction_id  VARCHAR(40)  NOT NULL UNIQUE,
    booking_id      INT          NOT NULL,
    amount          DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    payment_method  VARCHAR(20)  NOT NULL DEFAULT 'CASH',
    payment_status  VARCHAR(20)  NOT NULL DEFAULT 'PAID',
    payment_date    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    card_last_four  VARCHAR(4),
    notes           TEXT,
    CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id)
        REFERENCES bookings(booking_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- SAMPLE DATA — STAFF (includes default admin)
-- =============================================================
INSERT INTO staff (staff_code, first_name, last_name, cnic, phone, email,
                   role, department, salary, status, password) VALUES
('ADM001', 'Admin',   'SkyWing',  '1234567890123', '03001234567', 'admin@skywing.pk',
 'ADMIN',           'Administration', 120000.00, 'ACTIVE', 'admin123'),
('PLT001', 'Ahmed',   'Razzaq',   '3520112345671', '03211234567', 'ahmed.r@skywing.pk',
 'PILOT',           'Flight Operations', 350000.00, 'ACTIVE', 'pilot123'),
('PLT002', 'Sara',    'Khan',     '3520198765432', '03331234567', 'sara.k@skywing.pk',
 'CO_PILOT',        'Flight Operations', 220000.00, 'ACTIVE', 'copilot123'),
('ATD001', 'Fatima',  'Malik',    '3520154321098', '03451234567', 'fatima.m@skywing.pk',
 'FLIGHT_ATTENDANT','Cabin Crew',        85000.00,  'ACTIVE', 'staff123'),
('GND001', 'Bilal',   'Hassan',   '3520178901234', '03561234567', 'bilal.h@skywing.pk',
 'GROUND_CREW',     'Ground Operations', 65000.00, 'ACTIVE', 'staff123'),
('ATD002', 'Amna',    'Razzaq',   '3520134567890', '03001111111', 'amna.r@skywing.pk',
 'FLIGHT_ATTENDANT','Cabin Crew',        87000.00, 'ACTIVE', 'staff123'),
('ATD003', 'Umme',    'Aiman',    '3520123456789', '03002222222', 'umme.a@skywing.pk',
 'FLIGHT_ATTENDANT','Cabin Crew',        87000.00, 'ACTIVE', 'staff123');

-- =============================================================
-- SAMPLE DATA — FLIGHTS
-- =============================================================
INSERT INTO flights (flight_number, origin, destination, departure_date,
                     departure_time, arrival_time, status,
                     total_seats, available_seats, ticket_price, aircraft_type) VALUES
('SW-101', 'Karachi',   'Lahore',     '2026-06-10', '08:00:00', '09:30:00',
 'SCHEDULED', 150, 148, 12500.00, 'Airbus A320'),
('SW-102', 'Lahore',    'Islamabad',  '2026-06-10', '11:00:00', '12:00:00',
 'SCHEDULED', 120, 119, 8500.00,  'ATR 72'),
('SW-103', 'Islamabad', 'Dubai',      '2026-06-11', '14:00:00', '16:30:00',
 'SCHEDULED', 200, 197, 45000.00, 'Boeing 737-800'),
('SW-104', 'Karachi',   'Peshawar',   '2026-06-12', '07:30:00', '09:45:00',
 'SCHEDULED', 150, 150, 14000.00, 'Airbus A320'),
('SW-105', 'Lahore',    'London',     '2026-06-13', '22:00:00', '05:30:00',
 'SCHEDULED', 280, 275, 120000.00,'Boeing 777-300ER'),
('SW-106', 'Islamabad', 'Quetta',     '2026-06-14', '10:00:00', '11:30:00',
 'DELAYED',   100, 100, 9500.00,  'ATR 72'),
('SW-107', 'Karachi',   'Multan',     '2026-05-01', '09:00:00', '10:15:00',
 'COMPLETED', 150, 0,   11000.00, 'Airbus A320'),
('SW-108', 'Peshawar',  'Karachi',    '2026-06-15', '15:00:00', '17:30:00',
 'SCHEDULED', 150, 150, 13500.00, 'Airbus A320');

-- =============================================================
-- SAMPLE DATA — PASSENGERS
-- =============================================================
INSERT INTO passengers (passenger_code, first_name, last_name, cnic, phone, email,
                        nationality, passport_number, date_of_birth, gender, address) VALUES
('PSG001', 'Ali',      'Ahmad',   '4220112345001', '03011234567', 'ali.a@gmail.com',
 'Pakistani', 'AA1234567', '1990-05-15', 'MALE',   '23-B, DHA Phase 5, Karachi'),
('PSG002', 'Zara',     'Sheikh',  '3520198765001', '03121234567', 'zara.s@gmail.com',
 'Pakistani', 'ZS9876543', '1995-08-22', 'FEMALE', '14-C, Gulberg III, Lahore'),
('PSG003', 'Hassan',   'Mirza',   '3740112345001', '03231234567', 'hassan.m@gmail.com',
 'Pakistani', 'HM5678901', '1988-03-10', 'MALE',   'House 5, F-7/2, Islamabad'),
('PSG004', 'Nida',     'Rashid',  '4230112345001', '03341234567', 'nida.r@gmail.com',
 'Pakistani', 'NR2345678', '1998-11-30', 'FEMALE', '7-A, Cantt, Peshawar'),
('PSG005', 'Omar',     'Butt',    '3520276543001', '03451234567', 'omar.b@gmail.com',
 'Pakistani', 'OB3456789', '1985-07-07', 'MALE',   'Plot 12, Model Town, Lahore');

-- =============================================================
-- SAMPLE DATA — BOOKINGS
-- =============================================================
INSERT INTO bookings (booking_reference, passenger_id, flight_id, seat_number,
                      seat_class, booking_status, booking_date,
                      base_fare, tax_amount, total_amount, special_requests) VALUES
('SW-BK001001', 1, 1, '12A', 'ECONOMY', 'CONFIRMED', NOW(), 12500.00, 2125.00, 14625.00, 'Window seat preferred'),
('SW-BK002002', 2, 3, '5B',  'BUSINESS','CONFIRMED', NOW(), 90000.00, 15300.00, 105300.00, 'Vegetarian meal'),
('SW-BK003003', 3, 2, '8C',  'ECONOMY', 'CONFIRMED', NOW(), 8500.00,  1445.00,  9945.00,  NULL),
('SW-BK004004', 4, 1, '23F', 'ECONOMY', 'PENDING',   NOW(), 12500.00, 2125.00, 14625.00, 'Wheelchair assistance');

-- =============================================================
-- SAMPLE DATA — BAGGAGE
-- =============================================================
INSERT INTO baggage (baggage_tag, booking_id, weight_kg, baggage_type,
                     status, extra_charge, description) VALUES
('BG-AA0001', 1, 22.0, 'CHECKED',  'LOADED',    0.00,   'Standard suitcase'),
('BG-ZS0002', 2, 30.0, 'CHECKED',  'LOADED',    3500.00,'Heavy luggage - excess 7kg'),
('BG-ZS0003', 2, 6.5,  'CARRY_ON', 'CHECKED_IN',0.00,   'Laptop bag'),
('BG-HM0004', 3, 20.0, 'CHECKED',  'ARRIVED',   0.00,   'Standard bag');

-- =============================================================
-- SAMPLE DATA — PAYMENTS
-- =============================================================
INSERT INTO payments (transaction_id, booking_id, amount, payment_method,
                      payment_status, payment_date, card_last_four, notes) VALUES
('TXN-SW001-2026', 1, 14625.00, 'CREDIT_CARD', 'PAID', NOW(), '4521', 'Visa card'),
('TXN-SW002-2026', 2, 105300.00,'BANK_TRANSFER','PAID', NOW(), NULL,   'Wire transfer from HBL'),
('TXN-SW003-2026', 3, 9945.00,  'CASH',         'PAID', NOW(), NULL,   'Cash payment at counter'),
('TXN-SW004-2026', 4, 14625.00, 'ONLINE',       'PENDING', NOW(), NULL,'Awaiting online confirmation');

-- =============================================================
-- Verify row counts
-- =============================================================
SELECT 'staff'     AS tbl, COUNT(*) AS rows FROM staff
UNION ALL
SELECT 'flights',   COUNT(*) FROM flights
UNION ALL
SELECT 'passengers',COUNT(*) FROM passengers
UNION ALL
SELECT 'bookings',  COUNT(*) FROM bookings
UNION ALL
SELECT 'baggage',   COUNT(*) FROM baggage
UNION ALL
SELECT 'payments',  COUNT(*) FROM payments;
