-- ============================================
-- HOTEL RESERVATION SYSTEM - DATABASE SCHEMA
-- ============================================

CREATE DATABASE IF NOT EXISTS hotel_reservation;
USE hotel_reservation;

-- Rooms Table
CREATE TABLE IF NOT EXISTS rooms (
    room_id       INT AUTO_INCREMENT PRIMARY KEY,
    room_number   VARCHAR(10) NOT NULL UNIQUE,
    room_type     ENUM('STANDARD', 'DELUXE', 'SUITE', 'PENTHOUSE') NOT NULL,
    price_per_night DECIMAL(10,2) NOT NULL,
    capacity      INT NOT NULL DEFAULT 2,
    amenities     VARCHAR(500),
    is_available  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Guests Table
CREATE TABLE IF NOT EXISTS guests (
    guest_id      INT AUTO_INCREMENT PRIMARY KEY,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    phone         VARCHAR(20),
    id_proof_type ENUM('PASSPORT', 'AADHAR', 'DRIVING_LICENSE', 'PAN') NOT NULL,
    id_proof_number VARCHAR(50) NOT NULL,
    address       TEXT,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Reservations Table
CREATE TABLE IF NOT EXISTS reservations (
    reservation_id   INT AUTO_INCREMENT PRIMARY KEY,
    guest_id         INT NOT NULL,
    room_id          INT NOT NULL,
    check_in_date    DATE NOT NULL,
    check_out_date   DATE NOT NULL,
    num_guests       INT NOT NULL DEFAULT 1,
    total_amount     DECIMAL(10,2) NOT NULL,
    status           ENUM('PENDING','CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED') DEFAULT 'PENDING',
    special_requests TEXT,
    booked_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (guest_id) REFERENCES guests(guest_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id)  REFERENCES rooms(room_id)   ON DELETE CASCADE
);

-- Payments Table
CREATE TABLE IF NOT EXISTS payments (
    payment_id      INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id  INT NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    payment_method  ENUM('CASH','CARD','UPI','ONLINE') NOT NULL,
    payment_status  ENUM('PENDING','COMPLETED','REFUNDED','FAILED') DEFAULT 'PENDING',
    transaction_ref VARCHAR(100),
    paid_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE
);

-- ============================================
-- SAMPLE DATA
-- ============================================

INSERT INTO rooms (room_number, room_type, price_per_night, capacity, amenities) VALUES
('101', 'STANDARD',   2500.00, 2, 'WiFi, TV, AC, Attached Bathroom'),
('102', 'STANDARD',   2500.00, 2, 'WiFi, TV, AC, Attached Bathroom'),
('201', 'DELUXE',     4500.00, 2, 'WiFi, Smart TV, AC, Mini Bar, Balcony'),
('202', 'DELUXE',     4500.00, 3, 'WiFi, Smart TV, AC, Mini Bar, Balcony'),
('301', 'SUITE',      8500.00, 4, 'WiFi, Smart TV, AC, Mini Bar, Jacuzzi, Living Room'),
('302', 'SUITE',      8500.00, 4, 'WiFi, Smart TV, AC, Mini Bar, Jacuzzi, Living Room'),
('401', 'PENTHOUSE', 18000.00, 6, 'WiFi, Home Theatre, AC, Full Bar, Private Pool, 360° View');

INSERT INTO guests (first_name, last_name, email, phone, id_proof_type, id_proof_number, address) VALUES
('Arjun',  'Sharma',    'arjun.sharma@email.com',  '9876543210', 'AADHAR', '1234-5678-9012', 'Chennai, Tamil Nadu'),
('Priya',  'Nair',      'priya.nair@email.com',    '9876543211', 'PASSPORT','P1234567',      'Kochi, Kerala'),
('Vikram', 'Patel',     'vikram.patel@email.com',  '9876543212', 'PAN',    'ABCDE1234F',    'Mumbai, Maharashtra');
